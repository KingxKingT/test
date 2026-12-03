@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.grammardaily.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import android.content.Context
import androidx.activity.compose.BackHandler
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.rememberCoroutineScope
import com.example.grammardaily.data.AiJudge
import com.example.grammardaily.data.coachChatReplyBlocking
import com.example.grammardaily.data.ExKind
import com.example.grammardaily.data.Feedback
import com.example.grammardaily.data.Exercise
import com.example.grammardaily.data.ExerciseEngine
import com.example.grammardaily.data.ExerciseResult
import com.example.grammardaily.data.Placement
import com.example.grammardaily.data.PlacementResult
import com.example.grammardaily.data.ProgressStore
import com.example.grammardaily.data.Rules
import com.example.grammardaily.data.Topic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object Audio {
    @Volatile
    private var tts: TextToSpeech? = null

    val ready = mutableStateOf(false)

    fun init(context: Context) {
        if (tts == null) {
            synchronized(this) {
                if (tts == null) {
                    tts = TextToSpeech(context.applicationContext) { status ->
                        ready.value = status == TextToSpeech.SUCCESS
                    }
                }
            }
        }
    }

    fun speak(text: String) {
        if (ready.value) {
            tts?.setSpeechRate(0.85f)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "grammar-daily")
        }
    }
}

private data class ExOption(val originalIndex: Int, val text: String, val isCorrect: Boolean)

@Composable
private fun feedbackColors(selected: Int?, option: ExOption, checked: Boolean): CardColors = when {
    !checked -> CardDefaults.cardColors()
    option.isCorrect -> CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.primaryContainer
    )
    selected == option.originalIndex -> CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.errorContainer
    )
    else -> CardDefaults.cardColors()
}

@Composable
fun ExerciseItem(
    exercise: Exercise,
    showHint: Boolean,
    onAnswered: (correct: Boolean, given: String?) -> Unit,
    onNext: (() -> Unit)?,
    nextLabel: String,
    onAppealed: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var typed by remember(exercise) { mutableStateOf("") }
    var checked by remember(exercise) { mutableStateOf(false) }
    var wasCorrect by remember(exercise) { mutableStateOf(false) }
    var judgedNote by remember(exercise) { mutableStateOf<String?>(null) }
    var retrying by remember(exercise) { mutableStateOf(false) }
    var judging by remember(exercise) { mutableStateOf(false) }
    var appealed by remember(exercise) { mutableStateOf(false) }
    var attempts by remember(exercise) { mutableIntStateOf(0) }
    var selected by remember(exercise) { mutableIntStateOf(-1) }
    var placedIdx by remember(exercise) { mutableStateOf(listOf<Int>()) }
    var showAudioText by remember(exercise) { mutableStateOf(false) }
    var hintOpen by remember(exercise) { mutableStateOf(false) }

    // --- Inline chat with the AI about THIS missed question ---
    // Opens under the exercise whenever the learner wants to talk about the
    // subject: full conversation, grounded in the topic's teaching material.
    var chatOpen by remember(exercise) { mutableStateOf(false) }
    var chatSeeded by remember(exercise) { mutableStateOf(false) }
    var chatBusy by remember(exercise) { mutableStateOf(false) }
    var chatInput by remember(exercise) { mutableStateOf("") }
    var chatMsgs by remember(exercise) { mutableStateOf(listOf<Pair<Boolean, String>>()) } // first = from learner

    val target = exercise.accepted.firstOrNull() ?: exercise.answer

    val chatQuestion: String = exercise.prompt +
        (if (exercise.sentence.isNotBlank()) " \u2014 " + exercise.sentence else "")
    val chatRight: String = when (exercise.kind) {
        ExKind.MCQ -> exercise.options.getOrNull(exercise.correctIndex) ?: target
        else -> target
    }
    val chatGiven: () -> String = {
        when (exercise.kind) {
            ExKind.MCQ -> exercise.options.getOrNull(selected) ?: ""
            ExKind.REORDER -> placedIdx.mapNotNull { exercise.words.getOrNull(it) }.joinToString(" ")
            else -> typed
        }
    }
    val openChat: () -> Unit = {
        chatOpen = true
        if (!chatSeeded && !chatBusy) {
            chatSeeded = true
            chatBusy = true
            scope.launch(Dispatchers.IO) {
                val reply = coachChatReplyBlocking(
                    context, exercise.topicId, chatQuestion, chatGiven(), chatRight, emptyList()
                )
                withContext(Dispatchers.Main) {
                    chatBusy = false
                    chatMsgs = chatMsgs + (false to reply)
                }
            }
        }
    }
    val sendChat: () -> Unit = {
        val text = chatInput.trim()
        if (text.isNotBlank() && !chatBusy) {
            chatInput = ""
            chatMsgs = chatMsgs + (true to text)
            chatBusy = true
            val history = chatMsgs.map { (fromUser, t) -> (if (fromUser) "you" else "ai") to t }
            scope.launch(Dispatchers.IO) {
                val reply = coachChatReplyBlocking(
                    context, exercise.topicId, chatQuestion, chatGiven(), chatRight, history
                )
                withContext(Dispatchers.Main) {
                    chatBusy = false
                    chatMsgs = chatMsgs + (false to reply.ifBlank {
                        "I could not answer just now \u2014 check the internet or your cloud AI, then ask again."
                    })
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (exercise.kind == ExKind.MCQ) {
            Text(text = exercise.prompt, style = MaterialTheme.typography.titleLarge)
        } else if (exercise.kind == ExKind.REORDER) {
            Text(text = exercise.prompt, style = MaterialTheme.typography.titleLarge)
        } else if (exercise.kind == ExKind.TYPE) {
            Text(text = exercise.prompt, style = MaterialTheme.typography.titleLarge)
            Text(
                text = exercise.sentence,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "\u270d There is ONE right answer for the blank \u2014 type exactly that word (or words), not just anything that fits.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else if (exercise.kind == ExKind.FIX) {
            Text(
                text = "\u2718 " + exercise.sentence,
                color = Color(0xFFB3261E),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(text = exercise.prompt, style = MaterialTheme.typography.titleLarge)
        } else if (exercise.kind == ExKind.WRITE) {
            Text(text = exercise.prompt, style = MaterialTheme.typography.titleLarge)
            Text(
                text = exercise.sentence,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        } else if (exercise.kind == ExKind.TRANSLATE) {
            Text(text = exercise.prompt, style = MaterialTheme.typography.titleLarge)
        } else {
            Text(text = exercise.prompt, style = MaterialTheme.typography.titleLarge)
            LaunchedEffect(exercise) { Audio.init(context) }
            Button(
                onClick = { Audio.speak(exercise.sentence) },
                enabled = Audio.ready.value
            ) {
                Text(if (Audio.ready.value) "\uD83D\uDD0A Play the sentence" else "\uD83D\uDD0A Audio loading\u2026")
            }
            if (showAudioText) {
                Text(
                    text = exercise.sentence,
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                TextButton(onClick = { showAudioText = true }) {
                    Text("No sound? Show the sentence and type it anyway")
                }
            }
        }

        when (exercise.kind) {
            ExKind.MCQ -> {
                val options = exercise.options.mapIndexed { i, t ->
                    ExOption(i, t, i == exercise.correctIndex)
                }
                val shown = remember(exercise) { options.shuffled() }
                shown.forEach { option ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = feedbackColors(selected, option, checked),
                        onClick = {
                            if (!checked) {
                                selected = option.originalIndex
                                checked = true
                                wasCorrect = option.isCorrect
                                onAnswered(option.isCorrect, null)
                            }
                        }
                    ) {
                        Text(
                            text = option.text,
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            ExKind.REORDER -> {
                val remaining = exercise.words.mapIndexed { i, w -> i to w }
                    .filter { (i, _) -> i !in placedIdx }
                Text(
                    text = exercise.words.indices.map { i ->
                        if (i < placedIdx.size) exercise.words[placedIdx[i]] else "\u2026"
                    }.joinToString(" "),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                if (!checked) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        remaining.forEach { (i, w) ->
                            OutlinedButton(onClick = { placedIdx = placedIdx + i }) { Text(w) }
                        }
                    }
                    if (placedIdx.isNotEmpty()) {
                        TextButton(onClick = { placedIdx = placedIdx.dropLast(1) }) {
                            Text("\u2190 Undo last word")
                        }
                    }
                    Button(
                        onClick = {
                            val built = placedIdx.joinToString(" ") { exercise.words[it] }
                            val ok = ExerciseEngine.closeEnough(built, exercise.answer) ||
                                exercise.alts.any { ExerciseEngine.closeEnough(built, it) }
                            if (ok || attempts > 0) {
                                checked = true
                                wasCorrect = ok
                                onAnswered(ok, built)
                            } else {
                                attempts = 1
                            }
                        },
                        enabled = placedIdx.size == exercise.words.size,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Check") }
                    if (attempts > 0) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "\u274C Not right \u2014 try again.",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Feedback.diagnose(
                                    exercise,
                                    placedIdx.joinToString(" ") { exercise.words[it] }
                                )?.let { dg ->
                                    Text(
                                        text = "\uD83D\uDD0D " + dg,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                TextButton(onClick = {
                                    checked = true
                                    wasCorrect = false
                                    onAnswered(false, placedIdx.joinToString(" ") { exercise.words[it] })
                                }) { Text("Show me the answer") }
                            }
                        }
                    }
                }
            }

            ExKind.TYPE, ExKind.FIX, ExKind.LISTEN, ExKind.WRITE, ExKind.TRANSLATE -> {
                if (!checked) {
                    OutlinedTextField(
                        value = typed,
                        onValueChange = { typed = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(if (exercise.kind == ExKind.TYPE) "Type the missing word(s)" else "Type here") },
                        singleLine = exercise.kind == ExKind.TYPE
                    )
                    Button(
                        onClick = {
                            judging = true
                            scope.launch {
                                val verdict = AiJudge.judge(context, exercise, typed)
                                judging = false
                                if (verdict.correct) {
                                    checked = true
                                    wasCorrect = true
                                    judgedNote = verdict.note.takeIf { verdict.byAi }
                                    onAnswered(true, typed)
                                } else if (attempts == 0) {
                                    attempts = 1
                                    retrying = false
                                } else {
                                    checked = true
                                    wasCorrect = false
                                    judgedNote = verdict.note
                                    onAnswered(false, typed)
                                }
                            }
                        },
                        enabled = typed.isNotBlank() && !judging,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (judging) "Judging\u2026" else "Check") }
                    if (judging) {
                        Text(
                            text = "Laya is reading your answer\u2026",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    }
                    if (attempts > 0 && !judging && !retrying) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "\u274C Not right \u2014 try again.",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Feedback.diagnose(exercise, typed)?.let { dg ->
                                    Text(
                                        text = "\uD83D\uDD0D " + dg,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                if (exercise.hint.isNotBlank()) {
                                    Text(
                                        text = "\uD83D\uDCA1 ${exercise.hint}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                                Button(
                                    onClick = { retrying = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Try again") }
                                // Open-ended kinds only: a different wording can genuinely be right,
                                // and the AI sometimes false-rejects. But honesty first: moving on
                                // this way is recorded as a MISS so the rule comes back in a review
                                // \u2014 the app never quietly flips a wrong answer into a pass.
                                if (exercise.kind == ExKind.WRITE || exercise.kind == ExKind.TRANSLATE) {
                                    TextButton(onClick = {
                                        appealed = true
                                        checked = true
                                        wasCorrect = false
                                        judgedNote = "You moved on \u2014 counted as a miss so this rule comes back in a review."
                                        onAnswered(false, typed)
                                        onAppealed()
                                    }) { Text("\uD83D\uDE4F My answer makes sense too \u2014 move on (counted as a miss)") }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showHint && !checked && exercise.hint.isNotBlank()) {
            if (!hintOpen) {
                TextButton(onClick = { hintOpen = true }) { Text("\uD83D\uDCA1 Show hint") }
            } else {
                Text(
                    text = "\uD83D\uDCA1 ${exercise.hint}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        if (checked) {
            val shownCorrect = when (exercise.kind) {
                ExKind.MCQ -> exercise.options.getOrNull(exercise.correctIndex) ?: target
                ExKind.REORDER -> exercise.answer
                else -> target
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (wasCorrect) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (wasCorrect) {
                        Text(
                            text = when {
                                judgedNote != null -> "\u2705 Right! Laya checked it."
                                else -> "\u2705 Correct!"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                        if (judgedNote != null) {
                            Text(
                                text = judgedNote!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        if (appealed || exercise.kind == ExKind.WRITE || exercise.kind == ExKind.TRANSLATE) {
                            Text(
                                text = "Model answer: $shownCorrect",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        if (exercise.explanation.isNotBlank()) {
                            Text(
                                text = exercise.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    } else {
                        Text(
                            text = "\u274C Not right \u2014 the correct answer:",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                        Text(
                            text = shownCorrect,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        val givenText = when (exercise.kind) {
                            ExKind.MCQ -> exercise.options.getOrNull(selected) ?: ""
                            ExKind.REORDER -> placedIdx.mapNotNull { exercise.words.getOrNull(it) }.joinToString(" ")
                            else -> typed
                        }
                        Feedback.diagnose(exercise, givenText)?.let { dg ->
                            Text(
                                text = "\uD83D\uDD0D " + dg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        if (exercise.kind == ExKind.MCQ) {
                            exercise.optionNotes.getOrNull(selected)?.takeIf { it.isNotBlank() }?.let { note ->
                                Text(
                                    text = "\uD83D\uDD17 Why not that: " + note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                        if (exercise.explanation.isNotBlank()) {
                            Text(
                                text = exercise.explanation,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        // Teach, don't just correct: show the actual rule behind the miss.
                        Rules.forTopic(exercise.topicId)?.let { rule ->
                            if (rule.pattern.isNotBlank()) {
                                Text(
                                    text = "\uD83D\uDCD6 The rule: " + rule.pattern,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                if (rule.wrong.isNotBlank() && rule.right.isNotBlank()) {
                                    Text(
                                        text = "\u2718 " + rule.wrong + "  \u2192  \u2714 " + rule.right,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer
                                    )
                                }
                            }
                        }
                        if (judgedNote != null) {
                            Text(
                                text = judgedNote!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // --- Ask the AI about this missed question: a real chat, right here ---
            if ((checked && !wasCorrect) || (attempts > 0 && !checked)) {
                TextButton(onClick = { openChat() }) {
                    Text(
                        text = if (chatBusy && chatMsgs.isEmpty()) "\uD83E\uDDE0 The AI is typing\u2026"
                        else "\uD83D\uDCAC Ask the AI about this",
                        fontWeight = FontWeight.Bold,
                        color = if (checked && !wasCorrect) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.primary
                    )
                }
                if (chatOpen) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "\uD83E\uDD16 Chat \u2014 " + (
                                    ProgressStore.findTopicById(exercise.topicId)?.title
                                        ?: exercise.topicId.substringAfter(':').replace('-', ' ')
                                    ),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            chatMsgs.forEach { (fromUser, text) ->
                                Text(
                                    text = (if (fromUser) "\uD83D\uDDE4 " else "\uD83E\uDD16 ") + text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (fromUser) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (chatBusy) {
                                Text(
                                    text = "\uD83E\uDDE0 The AI is typing\u2026",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedTextField(
                                    value = chatInput,
                                    onValueChange = { chatInput = it },
                                    modifier = Modifier.weight(1f),
                                    label = { Text("Ask anything about this topic") }
                                )
                                Button(
                                    onClick = { sendChat() },
                                    enabled = !chatBusy && chatInput.isNotBlank()
                                ) { Text("\u27a4") }
                            }
                        }
                    }
                }
            }
            if (onNext != null) {
                Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) { Text(nextLabel) }
            }
        }
    }
}

@Composable
fun ExerciseRunner(
    title: String,
    subtitle: String,
    exercises: List<Exercise>,
    passFraction: Double,
    showHints: Boolean,
    passMessage: String,
    failMessage: String,
    onDone: (results: List<ExerciseResult>, correct: Int, total: Int) -> Unit,
    onExit: (() -> Unit)?,
    stopWhen: ((List<ExerciseResult>) -> Boolean)? = null,
    onOpenLessonTopic: ((Topic) -> Unit)? = null,
    onCoachMisses: (() -> Unit)? = null,
    nextUpNote: String? = null
) {
    var queue by remember(exercises) { mutableStateOf(exercises) }
    var index by remember(exercises) { mutableIntStateOf(0) }
    val results = remember(exercises) { mutableStateOf(listOf<ExerciseResult>()) }
    val followUps = remember(exercises) { mutableStateListOf<Int>() }

    if (exercises.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
            Text(text = "Nothing to practice yet.")
            if (onExit != null) {
                TextButton(onClick = onExit) { Text("\u2190 Back") }
            }
        }
        return
    }

    if (index >= queue.size) {
        val correct = results.value.count { it.correct }
        val answered = maxOf(results.value.size, 1)
        val passed = correct.toDouble() / answered >= passFraction
        val resultEmoji = when {
            results.value.isNotEmpty() && correct == answered -> "\uD83C\uDF89"
            passed -> "\u2705"
            else -> "\uD83D\uDCAA"
        }
        if (onExit != null) {
            BackHandler { onExit.invoke() }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(initialScale = 0.4f, animationSpec = tween(350)) + fadeIn()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = resultEmoji,
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text(text = "$correct / ${results.value.size}", style = MaterialTheme.typography.displaySmall)
                }
            }
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(
                text = if (passed) passMessage else failMessage,
                style = MaterialTheme.typography.bodyMedium
            )
            if (nextUpNote != null) {
                Text(
                    text = nextUpNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (results.value.isNotEmpty() && correct == answered) {
                Text(
                    text = "Perfect round \u2014 every single answer right!",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            val wrongPairs = queue.zip(results.value).filter { !it.second.correct }
            val worstTopicId = wrongPairs.groupBy { it.first.topicId }
                .maxByOrNull { it.value.size }?.key
            if (onOpenLessonTopic != null && worstTopicId != null) {
                ProgressStore.findTopicById(worstTopicId)?.let { worst ->
                    TextButton(onClick = { onOpenLessonTopic(worst) }) {
                        Text(
                            text = "\uD83D\uDCD6 Teach me \u201c" + worst.title + "\u201d again",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (onCoachMisses != null && wrongPairs.isNotEmpty()) {
                Button(
                    onClick = { onCoachMisses() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                ) {
                    Text("\uD83E\uDD16 AI Coach \u2014 teach me my mistakes from this round")
                }
            }
            if (wrongPairs.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Look at these again",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        wrongPairs.take(5).forEach { (ex, res) ->
                            Text(
                                text = "\u2022 " + ex.prompt.take(80) + "  \u2192  " +
                                    (ex.accepted.firstOrNull() ?: ex.answer).take(80),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
            val topics = results.value.map { it.topicId }.distinct()
                .mapNotNull { ProgressStore.findTopicById(it) }
            if (topics.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "What this practice taught",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        topics.take(3).forEach { t ->
                            val rule = Rules.forTopic(t.id)
                            Text(
                                text = "\u2022 " + t.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            if (rule != null) {
                                Text(
                                    text = "\uD83D\uDCCC Remember: " + rule.short,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = rule.pattern,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.75f)
                                )
                                rule.examples.firstOrNull()?.let { ex ->
                                    Text(
                                        text = "Example: " + ex.replace("**", ""),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }
            Button(
                onClick = { onDone(results.value, correct, results.value.size) },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Continue") }
            if (onExit != null) {
                TextButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) {
                    Text("\u2190 Back home")
                }
            }
        }
        return
    }

    val exercise = queue[index]
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (onExit != null) {
                TextButton(onClick = onExit) { Text("Exit") }
            }
        }
        LinearProgressIndicator(
            progress = { (index + 1).toFloat() / queue.size },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Question ${index + 1} of ${queue.size} \u00b7 $subtitle",
            style = MaterialTheme.typography.bodySmall
        )
        if (index in followUps) {
            Text(
                text = "\uD83C\uDFAF Same rule, different question \u2014 this is the one that proves you learned it.",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        ExerciseItem(
            exercise = exercise,
            showHint = showHints,
            onAnswered = { correct, given ->
                results.value = results.value + ExerciseResult(
                    exercise.topicId,
                    exercise.kind,
                    correct,
                    given,
                    exercise.prompt,
                    exercise.accepted.firstOrNull()
                        ?: exercise.answer.ifBlank { exercise.options.getOrNull(exercise.correctIndex).orEmpty() }
                )
            },
            onNext = {
                if (stopWhen != null && stopWhen.invoke(results.value)) {
                    index = queue.size
                } else {
                    var next = index + 1
                    // Teach-by-transfer: after a wrong answer (and only in teaching
                    // sessions \u2014 never in the adaptive placement test), insert a
                    // different question on the same rule before moving on.
                    val res = results.value.getOrNull(index)
                    if (res != null && !res.correct && index !in followUps) {
                        val exclude = buildSet {
                            queue.forEach { e ->
                                add(e.prompt)
                                if (e.sentence.isNotBlank()) add(e.sentence)
                                if (e.answer.isNotBlank()) add(e.answer)
                            }
                        }
                        val followUp = ExerciseEngine.followUpExercise(res.topicId, exclude)
                        if (followUp != null) {
                            queue = queue.toMutableList().also { it.add(next, followUp) }
                            followUps.add(next)
                            next += 1
                        }
                    }
                    index = next
                }
            },
            nextLabel = if (index + 1 >= queue.size) "See my result" else "Next question",
            onAppealed = {
                // Honesty: an appeal never rewrites a recorded miss into a pass.
                // The result stays what it was; ExerciseItem shows the model answer.
            }
        )
    }
}

@Composable
fun PlacementScreen(
    onFinished: (PlacementResult) -> Unit,
    onExit: () -> Unit
) {
    val exercises = remember { Placement.mixedTest() }
    var result by remember { mutableStateOf<PlacementResult?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var aiReport by remember { mutableStateOf<String?>(null) }
    var reportBusy by remember { mutableStateOf(false) }

    if (result != null) {
        val res = result!!
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextButton(onClick = onExit) { Text("\u2190 Back") }
            Text(
                text = "Your level: ${res.level.code} \u00b7 ${res.level.title}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "What the test met:",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "One question per topic \u2014 these are hints, not verdicts.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            res.scores.forEach { (topic, c, t) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "${topic.title} (${res.levelCodeOf(topic)})", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "$c/$t",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            t >= 2 && c == t -> Color(0xFF2E7D32)
                            t >= 2 && c == 0 -> Color(0xFFB3261E)
                            else -> Color.Unspecified
                        }
                    )
                }
            }
            if (res.studyNext.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Worth revisiting first:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                res.studyNext.forEach { topic ->
                    Text(text = "\u2022 ${topic.title}", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            if (aiReport == null) {
                Button(
                    onClick = {
                        reportBusy = true
                        scope.launch {
                            val report = withContext(Dispatchers.Default) {
                                AiJudge.levelReportBlocking(
                                    context, res.level, res.scores, res.results
                                )
                            }
                            aiReport = report
                            reportBusy = false
                        }
                    },
                    enabled = !reportBusy,
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (reportBusy) "Reading your written answers\u2026" else "\uD83E\uDDE0 Let the AI check my grammar") }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "\uD83E\uDDE0 AI report",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = aiReport!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { onFinished(res) }, modifier = Modifier.fillMaxWidth()) {
                Text("Start learning at ${res.level.code}")
            }
        }
        return
    }

    ExerciseRunner(
        title = "Full grammar test",
        subtitle = "starts easy, gets harder \u2014 it stops when a level beats you",
        exercises = exercises,
        passFraction = 1.0,
        showHints = false,
        passMessage = "Strong level reached \u2014 details below.",
        failMessage = "Details below.",
        onDone = { results, _, _ ->
            result = Placement.evaluate(exercises, results)
        },
        onExit = onExit,
        stopWhen = { rs ->
            rs.size % 3 == 0 && rs.takeLast(3).count { it.correct } < 2
        }
    )
}

private fun PlacementResult.levelCodeOf(topic: Topic): String = topic.id.substringBefore(":")
