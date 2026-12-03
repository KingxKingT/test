package com.example.grammardaily.data

import android.annotation.SuppressLint
import com.example.grammardaily.ai.AiJudgeService
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.ResultReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume

data class JudgeResult(
    val correct: Boolean,
    val note: String,
    val byAi: Boolean
)

/** The AI coach output: which lessons to focus on, and the plan in plain words. */
data class CoachPlan(
    val focus: List<String>,
    val text: String,
    val source: String
)

object AiJudge {

    private const val DIR = "ai_teacher"
    private const val FILE = "teacher.task"
    private const val PREFS = "ai_teacher_state"
    private const val KEY_TIMEOUT_COUNT = "timeout_count"
    private const val KEY_DISABLED = "disabled"
    private const val KEY_LAST_TIMEOUT = "last_timeout_at"
    private const val KEY_DISABLED_AT = "disabled_at"
    private const val MAX_TIMEOUTS = 3
    private const val ANSWER_TIMEOUT_MS = 90_000L
    private const val DAY_MS = 86_400_000L

    const val KEY_PROMPT = "judge_prompt"
    const val KEY_RECEIVER = "judge_receiver"
    const val KEY_RESPONSE = "judge_response"
    const val KEY_ERROR = "judge_error"

    fun modelFile(context: Context): File {
        val dir = File(context.filesDir, DIR)
        if (!dir.exists()) dir.mkdirs()
        return File(dir, FILE)
    }

    fun isModelReady(context: Context): Boolean = modelFile(context).length() > 1_000_000

    data class DownloadState(
        val running: Boolean = false,
        val downloaded: Long = 0L,
        val total: Long = 0L,
        val name: String = "",
        val done: Boolean = false,
        val failed: Boolean = false
    )

    private val downloadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _downloadState = MutableStateFlow(DownloadState())
    val downloadState: StateFlow<DownloadState> = _downloadState.asStateFlow()
    private var downloadJob: Job? = null

    fun startDownload(context: Context, only: DownloadableModel? = null) {
        if (_downloadState.value.running) return
        val appCtx = context.applicationContext
        _downloadState.value = DownloadState(running = true)
        val models = only?.let { listOf(it) } ?: downloadableModels
        downloadJob = downloadScope.launch {
            var ok = false
            for (model in models) {
                _downloadState.value = _downloadState.value.copy(name = model.name)
                ok = downloadBlocking(appCtx, model.url) { d, t ->
                    _downloadState.value = _downloadState.value.copy(downloaded = d, total = t)
                }
                if (ok) break
            }
            _downloadState.value = _downloadState.value.copy(
                running = false,
                done = ok,
                failed = !ok
            )
        }
    }

    private fun aiPrefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isDisabled(context: Context): Boolean {
        val p = aiPrefs(context)
        if (!p.getBoolean(KEY_DISABLED, false)) return false
        val at = p.getLong(KEY_DISABLED_AT, 0L)
        if (at > 0L && System.currentTimeMillis() - at > DAY_MS) {
            resetFailures(context)
            return false
        }
        return true
    }

    private fun markTimeout(context: Context) {
        val p = aiPrefs(context)
        val now = System.currentTimeMillis()
        val last = p.getLong(KEY_LAST_TIMEOUT, 0L)
        val count = if (last > 0L && now - last > DAY_MS) 1 else p.getInt(KEY_TIMEOUT_COUNT, 0) + 1
        p.edit()
            .putInt(KEY_TIMEOUT_COUNT, count)
            .putBoolean(KEY_DISABLED, count >= MAX_TIMEOUTS)
            .putLong(KEY_LAST_TIMEOUT, now)
            .putLong(KEY_DISABLED_AT, if (count >= MAX_TIMEOUTS) now else p.getLong(KEY_DISABLED_AT, 0L))
            .apply()
    }

    private fun markSuccess(context: Context) {
        aiPrefs(context).edit()
            .putInt(KEY_TIMEOUT_COUNT, 0)
            .putBoolean(KEY_DISABLED, false)
            .apply()
    }

    private fun resetFailures(context: Context) {
        aiPrefs(context).edit()
            .putInt(KEY_TIMEOUT_COUNT, 0)
            .putBoolean(KEY_DISABLED, false)
            .putLong(KEY_DISABLED_AT, 0L)
            .apply()
    }

    fun reEnable(context: Context) {
        resetFailures(context)
        warmUp(context)
    }

    fun deleteModel(context: Context) {
        resetFailures(context)
        val f = modelFile(context)
        if (f.exists()) f.delete()
    }

    fun importModel(context: Context, uri: Uri): Boolean {
        return try {
            val target = modelFile(context)
            val tmp = File(target.absolutePath + ".tmp")
            context.contentResolver.openInputStream(uri)?.use { input ->
                tmp.outputStream().use { output -> input.copyTo(output) }
            } ?: return false
            if (tmp.length() < 1_000_000) {
                tmp.delete()
                return false
            }
            if (target.exists()) target.delete()
            tmp.renameTo(target)
            resetFailures(context)
            warmUp(context)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun askAiBlocking(context: Context, prompt: String): String? {
        if (CloudAi.usableNow(context)) {
            val cloud = CloudAi.chatBlocking(context, prompt, timeoutMs = 20_000)
            if (cloud != null) return cloud
        }
        if (!isModelReady(context)) return null
        return serviceAskBlocking(context, prompt)
    }

    fun warmUp(context: Context) {
        if (isDisabled(context) || !isModelReady(context)) return
        try {
            context.applicationContext.startService(
                Intent(context.applicationContext, AiJudgeService::class.java)
            )
        } catch (t: Throwable) {
        }
    }

    @SuppressLint("UnsafeOptInUsageError")
    private fun serviceAskBlocking(context: Context, prompt: String): String? {
        return runBlocking {
            withTimeoutOrNull(ANSWER_TIMEOUT_MS) {
                suspendCancellableCoroutine { cont ->
                    val receiver = object : ResultReceiver(Handler(Looper.getMainLooper())) {
                        override fun onReceiveResult(resultCode: Int, resultData: Bundle?) {
                            val resp = resultData?.getString(KEY_RESPONSE)
                            if (cont.isActive) cont.resume(resp)
                        }
                    }
                    try {
                        val intent = Intent(context.applicationContext, AiJudgeService::class.java)
                            .putExtra(KEY_PROMPT, prompt)
                            .putExtra(KEY_RECEIVER, receiver)
                        context.applicationContext.startService(intent)
                    } catch (t: Throwable) {
                        if (cont.isActive) cont.resume(null)
                    }
                }
            }
        }
    }

    data class DownloadableModel(val name: String, val sizeMb: Int, val url: String)

    val downloadableModels = listOf(
        DownloadableModel(
            "Gemma 3 1B \u2014 small and fast (529 MB)",
            529,
            "https://huggingface.co/ekyra15/vaya-gemma3-1b-it-int4/resolve/main/gemma3-1b-it-int4.task"
        ),
        DownloadableModel(
            "Gemma 3 1B mirror (529 MB)",
            529,
            "https://huggingface.co/meldgaard/ilt-gemma3-1b-it-litert/resolve/main/gemma3-1b-it.task"
        ),
        DownloadableModel(
            "Gemma 3 4B \u2014 bigger and smarter (2.4 GB)",
            2440,
            "https://huggingface.co/warped-community/Gemma3-4B-litert-lm/resolve/main/gemma3-4b-it-int4-web.task"
        )
    )

    /** Total device RAM in GB (roughly as the phone reports it). */
    fun totalRamGb(context: Context): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            ?: return 0
        val mi = ActivityManager.MemoryInfo()
        am.getMemoryInfo(mi)
        return (mi.totalMem / (1024L * 1024L * 1024L)).toInt()
    }

    /** A phone with 6 GB+ of RAM can hold the 4B model in memory. */
    fun canRunBigModel(context: Context): Boolean = totalRamGb(context) >= 6

    fun bestModelFor(context: Context): DownloadableModel =
        if (canRunBigModel(context)) downloadableModels.last() else downloadableModels.first()

    fun downloadBlocking(context: Context, url: String, onProgress: (downloaded: Long, total: Long) -> Unit): Boolean {
        val target = modelFile(context)
        val tmp = File(target.absolutePath + ".downloading")
        // The tmp file must only ever be resumed with bytes from the SAME model.
        // A partial download of model A resumed with model B produces a full-size
        // but corrupt .task, so the URL is tracked in a sidecar marker file.
        val marker = File(target.absolutePath + ".downloading.url")
        var existing = if (tmp.exists()) tmp.length() else 0L
        if (existing > 0L) {
            val markerUrl = if (marker.exists()) runCatching { marker.readText().trim() }.getOrDefault("") else ""
            if (markerUrl != url) {
                tmp.delete()
                marker.delete()
                existing = 0L
            }
        }
        try {
            val conn = URL(url).openConnection() as HttpURLConnection
            conn.instanceFollowRedirects = true
            conn.connectTimeout = 30000
            conn.readTimeout = 60000
            if (existing > 0L) conn.setRequestProperty("Range", "bytes=$existing-")
            runCatching { marker.writeText(url) }
            conn.connect()
            val code = conn.responseCode
            if (code !in 200..299) {
                conn.disconnect()
                if (existing < 1_000_000) { tmp.delete(); marker.delete() }
                return false
            }
            val resuming = code == 206 && existing > 0L
            val total = if (resuming) existing + conn.contentLengthLong else conn.contentLengthLong
            var read = if (resuming) existing else 0L
            if (total > 0L && read > 0L) onProgress(read, total)
            FileOutputStream(tmp, resuming).use { output ->
                conn.inputStream.use { input ->
                    val buf = ByteArray(1 shl 16)
                    var n = input.read(buf)
                    while (n >= 0) {
                        output.write(buf, 0, n)
                        read += n
                        if (total > 0) onProgress(read, total)
                        n = input.read(buf)
                    }
                }
            }
            conn.disconnect()
            if (tmp.length() < 200_000_000 || (total > 0L && tmp.length() < total)) {
                return false
            }
            if (target.exists()) target.delete()
            marker.delete()
            if (!tmp.renameTo(target)) {
                tmp.delete()
                return false
            }
            resetFailures(context)
            warmUp(context)
            return true
        } catch (e: Exception) {
            if (tmp.exists() && tmp.length() < 1_000_000) { tmp.delete(); marker.delete() }
            return false
        }
    }

    private fun tokens(text: String): List<String> =
        ExerciseEngine.tokensOf(text)

    private fun multiset(words: List<String>): Map<String, Int> =
        words.groupingBy { it }.eachCount()

    private fun fuzzyIn(given: String, pool: List<String>): Boolean =
        pool.any { ExerciseEngine.closeEnough(given, it) }

    private fun coverage(targetParts: List<String>, givenTokens: List<String>): Double {
        if (targetParts.isEmpty()) return 0.0
        val hit = targetParts.count { part ->
            fuzzyIn(ExerciseEngine.normalize(part), givenTokens)
        }
        return hit.toDouble() / targetParts.size
    }

    private fun heuristic(context: Context, exercise: Exercise, given: String): JudgeResult? {
        if (exercise.kind == ExKind.WRITE || exercise.kind == ExKind.TRANSLATE) return null
        val input = ExerciseEngine.normalize(given)
        if (input.isBlank()) return null

        val allTargets = listOf(exercise.answer) + exercise.alts

        if (allTargets.any { it.isNotBlank() && ExerciseEngine.closeEnough(given, it) }) {
            return JudgeResult(true, "Exact match.", false)
        }

        val givenTokens = tokens(given)
        val answerTokens = tokens(exercise.answer)

        if (allTargets.any { t ->
                val tTok = tokens(t)
                tTok.isNotEmpty() && multiset(givenTokens) == multiset(tTok)
            } && givenTokens.isNotEmpty()) {
            return JudgeResult(true, "Same words, different order \u2014 the grammar pieces are all there.", false)
        }

        val mustInclude: List<String> = when (exercise.kind) {
            ExKind.FIX -> {
                val wrongTokens = tokens(exercise.sentence).toSet()
                answerTokens.filter { it !in wrongTokens && it.length >= 2 }
            }
            else -> answerTokens.filter { it.length >= 2 }
        }

        val targetParts = when (exercise.kind) {
            ExKind.FIX -> mustInclude
            ExKind.TYPE -> {
                val accepted = exercise.accepted.firstOrNull()
                if (accepted.isNullOrBlank()) mustInclude else listOf(accepted.trim())
            }
            else -> mustInclude
        }

        if (targetParts.isNotEmpty() && givenTokens.isNotEmpty()) {
            val cov = coverage(targetParts, givenTokens)
            val answerOverlap = answerTokens.count { it in givenTokens }.toDouble() /
                answerTokens.size.coerceAtLeast(1)
            if (cov >= 0.6 && answerOverlap >= 0.4) {
                return JudgeResult(
                    true,
                    "Accepted \u2014 different wording, but the target grammar is in your sentence.",
                    false
                )
            }
        }

        return null
    }

    private val fallbackNote = "The right answer is shown below \u2014 compare it with yours."

    private fun writtenSummary(results: List<ExerciseResult>): String {
        val typed = results.filter { it.given != null && it.given!!.isNotBlank() }
        if (typed.isEmpty()) return "(no written answers)"
        return typed.take(10).joinToString("\n") { r ->
            "- wrote: \"" + r.given!!.trim().take(120) + "\" -> " + if (r.correct) "accepted" else "rejected"
        }
    }

    fun essayJudgeBlocking(context: Context, essayText: String): String {
        if (essayText.isBlank()) {
            return "Write something first, then the AI will grade it."
        }
        val prompt = "You are a strict but fair English exam judge. The learner wrote this essay:\n\n" +
            essayText.trim() +
            "\n\nGrade it like a C1 examiner: grammar range, accuracy, vocabulary, and how ideas connect. Reply in exactly this shape:\n" +
            "SCORE: X/10\n" +
            "STRONG: one thing done well\n" +
            "FIX: the biggest problem, in one sentence\n" +
            "NEXT: one structure or habit to practise\n" +
            "Keep every line under 15 words. Never rewrite the whole essay."
        val ai = askAiBlocking(context, prompt)
        if (!ai.isNullOrBlank()) return ai.trim()
        if (isDisabled(context)) {
            return "The AI is switched off after slow answers, so nobody graded this. Open the Laya card on the Home screen and tap \u201cTurn the AI back on\u201d \u2014 no download needed."
        }
        val words = essayText.trim().split(Regex("\\s+")).count { it.isNotBlank() }
        val connectors = listOf(
            "however", "although", "which", "because", "despite",
            "whereas", "therefore", "moreover", "even though"
        ).count { essayText.lowercase().contains(it) }
        return "No AI model installed, so nobody graded this. Download one from the Laya card on the Home screen.\n" +
            "Meanwhile, two honest numbers: $words words (a C1 essay usually needs 150+), and $connectors connecting words like however or although (strong essays use 3 or more)."
    }

    fun levelReportBlocking(
        context: Context,
        level: Level,
        scores: List<Triple<Topic, Int, Int>>,
        results: List<ExerciseResult>
    ): String {
        val canDevice = !isDisabled(context) && isModelReady(context)
        if (CloudAi.usableNow(context) || canDevice) {
            val scoreLines = scores.joinToString("\n") { (topic, c, t) ->
                "${topic.id} ${topic.title}: $c of $t correct"
            }
            val prompt = buildString {
                append("You are an English grammar teacher. A student took a test.\n")
                append("Results per topic:\n").append(scoreLines).append("\n")
                append("The student's written answers were read and checked like this:\n")
                append(writtenSummary(results)).append("\n\n")
                append("Decide the student's grammar level (A1, A2, B1, B2 or C1) and what to learn next.\n")
                append("Reply in exactly this format, with nothing before or after:\n")
                append("LEVEL: <one letter-number code>\n")
                append("- <one short line what to learn, max 5 lines, simple words>")
            }
            var raw: String? = null
            if (CloudAi.usableNow(context)) raw = CloudAi.chatBlocking(context, prompt)
            if (raw == null && canDevice) raw = serviceAskBlocking(context, prompt)
            if (!raw.isNullOrBlank()) {
                markSuccess(context)
                val lines = raw.trim().lines().filter { it.isNotBlank() }
                val levelLine = lines.firstOrNull { it.uppercase().contains("LEVEL") }
                    ?.let { it.substringAfter(":").trim().take(30) }
                val bullets = lines.filter { it.trim().startsWith("-") }.take(5)
                if (bullets.isNotEmpty()) {
                    return buildString {
                        if (levelLine != null) append("AI: your grammar level is " + levelLine + ".\n")
                        append("What to learn next:\n")
                        bullets.forEach { append(it.trim()).append("\n") }
                    }.trim()
                }
            } else if (canDevice) {
                markTimeout(context)
            }
        }
        val weak = scores.filter { (topic, c, t) -> t > 0 && c < t }
            .sortedBy { (topic, c, t) -> c.toDouble() / t }
            .take(3)
        return buildString {
            append("Checked your answers without the AI model. Download one from the Laya card on the Home screen to get AI-checked reports.\n")
            append("Level: " + level.code + " \u2014 " + level.title + ".\n")
            if (weak.isEmpty()) {
                append("No weak topics in this test \u2014 keep going with your daily lessons.")
            } else {
                append("What to learn next:\n")
                weak.forEach { (topic, c, t) -> append("- " + topic.title + " (" + c + "/" + t + " right)\n") }
            }
        }.trim()
    }

    fun judgeBlocking(context: Context, exercise: Exercise, given: String): JudgeResult {
        heuristic(context, exercise, given)?.let { return it }

        // Clear, provably wrong answers are settled locally \u2014 the small
        // on-device model never gets to accept them. When a cloud key is set,
        // TYPE/FIX near-misses go to the cloud instead of being rejected here.
        val cloudUsable = CloudAi.usableNow(context)
        if (Feedback.deterministicallyWrong(exercise, given) &&
            (exercise.kind == ExKind.LISTEN || !cloudUsable)
        ) {
            return JudgeResult(false, "", false)
        }

        val canDevice = isModelReady(context) && !isDisabled(context)
        if (!canDevice && !CloudAi.usableNow(context)) {
            return if (exercise.kind == ExKind.WRITE) {
                val typed = given.trim()
                val starter = exercise.prompt.substringAfter("Start with: ", "").trim()
                val typedTokens = ExerciseEngine.normalize(typed).split(" ").filter { it.isNotBlank() }
                val starterTokens = ExerciseEngine.normalize(starter).split(" ").filter { it.isNotBlank() }
                val wordCount = typedTokens.size
                val copied = typedTokens == ExerciseEngine.normalize(exercise.answer).split(" ").filter { it.isNotBlank() }
                when {
                    copied -> JudgeResult(
                        false,
                        "That is the example, word for word. Write your own \u2014 even a small one.",
                        false
                    )
                    starterTokens.isNotEmpty() && typedTokens.take(starterTokens.size) != starterTokens ->
                        JudgeResult(
                            false,
                            "Follow the starter: \u201c" + starter.trim() + "\u201d",
                            false
                        )
                    wordCount < 4 -> JudgeResult(
                        false,
                        "Too short \u2014 add a few more words and try again.",
                        false
                    )
                    else -> JudgeResult(
                        true,
                        "No AI model installed, so nobody checked it \u2014 compare yours with this:",
                        false
                    )
                }
            } else if (exercise.kind == ExKind.TRANSLATE) {
                JudgeResult(
                    true,
                    "No AI model installed, so nobody checked it \u2014 compare yours with the model answer below.",
                    false
                )
            } else {
                JudgeResult(false, fallbackNote, false)
            }
        }

        val target = exercise.accepted.firstOrNull() ?: exercise.answer
        val prompt = buildString {
            append("You are Laya, a silent judge. You never talk \u2014 you only decide. ")
            if (exercise.kind == ExKind.TRANSLATE) {
                append("The student was asked to translate a sentence into English. ")
                append("Original sentence: ")
                append(exercise.prompt.substringAfter("Translate into English: ", exercise.prompt)).append("\n")
                append("Model answer: ").append(exercise.answer).append("\n")
                append("Student translation: ").append(given.trim()).append("\n")
                append("Is the student's translation correct English with the same meaning, even if worded differently? ")
                append("Accept any wording that keeps the same meaning. Ignore small style or punctuation differences. ")
                append("Reply with exactly one word: YES or NO.")
            } else if (exercise.kind == ExKind.WRITE) {
                append("The student was asked to write their own sentence. ")
                append("The task: ").append(exercise.prompt).append("\n")
                append("Example of the pattern (they must not just copy it): ").append(exercise.answer).append("\n")
                append("Student sentence: ").append(given.trim()).append("\n")
                append("Is the student's sentence correct English and does it use the same pattern, ")
                append("without copying the example word for word? ")
                append("Accept natural phrasing and small spelling mistakes. ")
                append("Reject only a wrong grammar pattern, broken English, or a copied example. ")
                append("Reply with exactly one word: YES or NO.")
            } else {
            append("The task: ").append(exercise.prompt).append("\n")
            if (exercise.sentence.contains("___")) {
                append("The student typed the missing word(s) for the blank in the sentence. ")
            }
            }
            if (exercise.sentence.isNotBlank()) {
                append("Sentence: ").append(exercise.sentence).append("\n")
            }
            append("Model answer: ").append(target).append("\n")
            append("Student answer: ").append(given.trim()).append("\n")
            append("Does the student answer complete the task with correct grammar, ")
            append("even if the wording is different? ")
            append("Accept any wording a good English teacher would accept with the same meaning. ")
            append("Answer NO only when the grammar is really wrong or the meaning changed. ")
            append("Reply with exactly one word: YES or NO.")
        }
        var raw: String? = null
        var fromCloud = false
        if (CloudAi.usableNow(context)) {
            // Snappy timeout for per-answer judging: a slow or hanging provider
            // must not freeze the exercise \u2014 fall back to the on-phone AI fast.
            raw = CloudAi.chatBlocking(context, prompt, timeoutMs = 12_000)
            fromCloud = raw != null
        }
        if (raw == null && canDevice) {
            raw = serviceAskBlocking(context, prompt)
        }
        if (raw.isNullOrBlank()) {
            if (!fromCloud && canDevice) markTimeout(context)
            return JudgeResult(false, fallbackNote, false)
        }
        if (canDevice) markSuccess(context)
        val verdict = raw.trim().uppercase()
        val yesIdx = Regex("\\b(YES|YEP|YEAH|CORRECT|RIGHT|GOOD)\\b").find(verdict)?.range?.first
        val noIdx = Regex("\\b(NO|NOPE|WRONG|INCORRECT)\\b").find(verdict)?.range?.first
        val verdictWord = when {
            yesIdx == null && noIdx == null -> null
            noIdx == null -> "YES"
            yesIdx == null -> "NO"
            yesIdx < noIdx -> "YES"
            else -> "NO"
        }
        val localMatch = exercise.kind != ExKind.WRITE &&
            (listOf(target) + exercise.alts).any { ExerciseEngine.closeEnough(given.trim(), it) }
        return when {
            verdictWord == "YES" -> JudgeResult(true, "Laya accepted your answer.", true)
            verdictWord == null && localMatch -> JudgeResult(
                true,
                "Laya replied unclearly, but your answer matches the correct one.",
                true
            )
            localMatch -> JudgeResult(true, "Your answer matches the correct one.", true)
            verdictWord == null -> {
                if (exercise.kind == ExKind.WRITE || exercise.kind == ExKind.TRANSLATE) {
                    JudgeResult(
                        true,
                        "Laya could not decide this time, so nobody checked this one \u2014 compare yours with the model answer below.",
                        false
                    )
                } else {
                    JudgeResult(false, fallbackNote, false)
                }
            }
            else -> JudgeResult(false, fallbackNote, true)
        }
    }

    suspend fun judge(context: Context, exercise: Exercise, given: String): JudgeResult =
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            judgeBlocking(context, exercise, given)
        }
}


suspend fun coachPlanBlocking(context: Context): CoachPlan {
    val state = ProgressStore.readState(context)
    val allTopics = GrammarCurriculum.topicsByLevel.values.flatten()
    fun titleOf(id: String) = allTopics.firstOrNull { it.id == id }?.title ?: id
    fun levelOf(id: String) = Level.entries.firstOrNull { it.code == id.substringBefore(":") }?.ordinal ?: 99
    val weak = state.weakTopicIds.toList()
    val mistakes = ProgressStore.recentMistakes(context).take(12)

    val fallbackFocus = run {
        if (weak.isNotEmpty()) weak.take(3)
        else {
            val candidates = allTopics.filter {
                levelOf(it.id) <= state.level.ordinal && it.id !in state.masteredTopicIds
            }
            if (candidates.isNotEmpty()) candidates.take(3).map { it.id }
            else allTopics.take(3).map { it.id }
        }
    }

    if (mistakes.isEmpty() && weak.isEmpty()) {
        return CoachPlan(
            fallbackFocus,
            "I have no mistakes from you yet \u2014 good sign! Finish a lesson or a quiz, then come back: " +
                "I will read your real mistakes and build a plan around them. For now, practice the lessons below.",
            "offline"
        )
    }

    val prompt = buildString {
        append("You are the AI coach inside an English grammar learning app. The learner is level ")
        append(state.level.code).append(".\n")
        append("Weak topics (most mistakes recently): ")
        append(if (weak.isEmpty()) "(none recorded)" else weak.joinToString(", ") { titleOf(it) + " (" + it + ")" })
        append("\n")
        if (mistakes.isNotEmpty()) {
            append("The learner's last mistakes, in the form topic | exercise | learner wrote | correct answer:\n")
            mistakes.forEach { m ->
                val p = m.split("|")
                append("- ").append(p.getOrElse(0) { "" }).append(" | ").append(p.getOrElse(2) { "" })
                append(" | wrote: ").append(p.getOrElse(3) { "" })
                append(" | correct: ").append(p.getOrElse(4) { "" }).append("\n")
            }
        }
        // RAG: give the AI the real teaching material for the learner's own
        // mistake topics, so it explains THEIR errors instead of talking in generalities.
        val focusIds = (mistakes.mapNotNull { it.split("|").getOrNull(0) }.distinct() + weak)
            .distinct()
            .take(4)
        append("Teaching material for those topics \u2014 use it to explain the learner's own errors:\n")
        focusIds.forEach { id ->
            val rule = Rules.forTopic(id)
            if (rule != null) {
                append("- ").append(titleOf(id)).append(": pattern: ").append(rule.pattern)
                if (rule.wrong.isNotBlank()) append(" | wrong: ").append(rule.wrong)
                if (rule.right.isNotBlank()) append(" | right: ").append(rule.right)
                if (rule.why.isNotBlank()) append(" | why: ").append(rule.why)
                append("\n")
            }
            ChunkBank.byTopic[id]?.firstOrNull()?.let {
                append("- memory hook: ").append(it).append("\n")
            }
        }
        append("Lessons the learner can study (id - title):\n")
        allTopics.filter { levelOf(it.id) <= state.level.ordinal }.forEach { t ->
            append(t.id).append(" - ").append(t.title).append("\n")
        }
        append("Reply in EXACTLY this format, nothing else:\n")
        append("FOCUS: <lesson-id>, <lesson-id>, <lesson-id>\n")
        append("PLAN:\n")
        append("<Teach, do not just assign. For each main mistake above: explain the rule in very simple " +
            "words, show the learner's wrong sentence corrected, and give ONE example sentence to copy. " +
            "3-6 short sentences total. Use only lesson ids from the list.>\n")
    }

    val raw = AiJudge.askAiBlocking(context, prompt)
    if (!raw.isNullOrBlank()) {
        val ids = Regex("[ABC][12]:[a-z0-9\\-]+").findAll(raw)
            .map { it.value }
            .filter { id -> allTopics.any { it.id == id } }
            .distinct()
            .take(3)
            .toList()
        val planText = raw.substringAfter("PLAN:", "").trim().ifBlank { raw.trim() }
        if (planText.isNotBlank()) {
            val source = if (CloudAi.usableNow(context)) "cloud" else "device"
            return CoachPlan(ids.ifEmpty { fallbackFocus }, planText, source)
        }
    }

    val mistakeTopics = mistakes.mapNotNull { it.split("|").getOrNull(0) }.distinct()
    val focus = (mistakeTopics.take(2) + weak.take(2)).distinct().ifEmpty { fallbackFocus }.take(3)
    val names = focus.map { titleOf(it) }
    val topMistake = mistakes.firstOrNull()
    val teachLine = if (topMistake != null) {
        val parts = topMistake.split("|")
        val rule = Rules.forTopic(parts.getOrElse(0) { "" })
        val wrote = parts.getOrElse(3) { "" }
        val right = parts.getOrElse(4) { "" }
        if (wrote.isNotBlank() && right.isNotBlank()) {
            " Last one: you wrote \u201c$wrote\u201d \u2014 the right form is \u201c$right\u201d. " +
                (rule?.short?.takeIf { it.isNotBlank() } ?: "Practice the lesson and the pattern will stick.")
        } else ""
    } else ""
    return CoachPlan(
        focus,
        "Your recent mistakes point to these lessons: " + names.joinToString(", ") +
            ". Practice them below. Read the why on every answer you get wrong \u2014 the reason is the lesson." +
            teachLine +
            " Come back tomorrow and I will build you a fresh plan.",
        "offline"
    )
}

/**
 * One chat turn about a missed exercise, grounded in the topic's real teaching
 * material (RAG): the rule, the typical wrong/right pair and a memory hook are
 * put in the prompt so the AI explains THIS mistake instead of talking in
 * generalities. The whole conversation history is passed each turn, so the
 * learner can keep asking follow-up questions about the same topic.
 * Falls back to an offline teach line built from the same material.
 */
fun coachChatReplyBlocking(
    context: Context,
    topicId: String,
    question: String,
    given: String,
    right: String,
    history: List<Pair<String, String>>
): String {
    val topic = ProgressStore.findTopicById(topicId)
    val rule = Rules.forTopic(topicId)
    val prompt = buildString {
        append("You are the AI teacher inside an English grammar learning app. ")
        append("The learner just answered an exercise wrong and wants to talk about it.\n")
        append("Topic: ").append(topic?.title ?: topicId.substringAfter(':').replace('-', ' '))
        append(" (").append(topicId).append(")\n")
        if (rule != null) {
            if (rule.pattern.isNotBlank()) append("Pattern: ").append(rule.pattern).append("\n")
            if (rule.wrong.isNotBlank()) append("Typical wrong: ").append(rule.wrong).append("\n")
            if (rule.right.isNotBlank()) append("Correct form: ").append(rule.right).append("\n")
            if (rule.why.isNotBlank()) append("Why: ").append(rule.why).append("\n")
            if (rule.short.isNotBlank()) append("Short rule: ").append(rule.short).append("\n")
        }
        ChunkBank.byTopic[topicId]?.firstOrNull()?.let {
            append("Memory hook: ").append(it).append("\n")
        }
        append("Exercise: ").append(question).append("\n")
        append("Learner answered: ").append(given.ifBlank { "(nothing)" }).append("\n")
        append("Correct answer: ").append(right).append("\n")
        if (history.isNotEmpty()) {
            append("Conversation so far:\n")
            history.forEach { (who, text) ->
                append(if (who == "you") "Learner: " else "You: ").append(text).append("\n")
            }
        }
        append("Reply in 2-5 short sentences with simple words. First teach the rule and correct " +
            "the learner's answer with one example they can copy. Then answer whatever else they " +
            "ask about this topic \u2014 stay on the topic, be warm, never lecture.")
    }
    AiJudge.askAiBlocking(context, prompt)?.takeIf { it.isNotBlank() }?.let { return it.trim() }

    // Offline fallback: teach from the material itself.
    val t = topic?.title ?: topicId.substringAfter(':').replace('-', ' ')
    return buildString {
        append("The pattern for \u201c").append(t).append("\u201d: ")
        if (rule?.pattern?.isNotBlank() == true) append(rule.pattern)
        if (rule?.wrong?.isNotBlank() == true && rule.right.isNotBlank()) {
            append(" \u2718 ").append(rule.wrong).append(" \u2192 \u2714 ").append(rule.right)
        }
        if (given.isNotBlank() && right.isNotBlank()) {
            append(" You wrote \u201c").append(given).append("\u201d \u2014 the right form is \u201c")
                .append(right).append("\u201d.")
        }
        append(" Connect cloud AI in the More tab to chat with me fully about this.")
    }
}
