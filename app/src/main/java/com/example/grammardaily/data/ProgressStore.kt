package com.example.grammardaily.data

import android.content.Context
import java.time.LocalDate

data class ProgressState(
    val placementDone: Boolean,
    val level: Level,
    val masteredTopicIds: Set<String>,
    val activeBoxTopicIds: Set<String>,
    val todayLessonTopicId: String?,
    val todayLessonDone: Boolean,
    val lessonDoneTopicId: String?,
    val dueReviewTopics: List<Topic>,
    val streakDays: Int,
    val allMasteredFinished: Boolean,
    val weakTopicIds: List<String>,
    val streakFreezes: Int,
    val quickRecallDone: Boolean,
    val lastStudyDate: LocalDate?,
    /** Current mastery box per topic (0 = untouched, MASTERY_BOX = mastered). */
    val boxOf: Map<String, Int> = emptyMap()
)

object ProgressStore {

    private const val PREFS = "grammar_daily"
    private const val KEY_PLACED = "placement_done"
    private const val KEY_LEVEL = "level_index"
    private const val KEY_BOXES = "topic_boxes"
    private const val KEY_DUE = "topic_due"
    private const val KEY_LESSON_DATE = "lesson_date"
    private const val KEY_LESSON_TOPIC = "lesson_topic_id"
    private const val KEY_STREAK = "streak_days"
    private const val KEY_LAST_STUDY = "last_study_date"
    private const val KEY_WRONG = "topic_wrong"
    private const val KEY_QUICK_DATE = "quick_recall_date"
    private const val KEY_FREEZE = "streak_freezes"
    private const val KEY_FREEZE_EARN = "freeze_earned"
    private const val KEY_LOG = "activity_log"
    private const val KEY_MISTAKES = "mistake_log"
    private const val KEY_LASTQ = "last_correct_question"
    private const val KEY_GROWTH = "level_growth"
    private const val KEY_LAST_PLACEMENT = "last_placement_date"
    private const val KEY_STUDY_HOURS = "study_hours"
    private const val KEY_LAST_REMIND = "last_remind_date"
    private const val KEY_ACH_SHOWN = "achievements_shown"
    private const val KEY_THEME = "theme_mode"

    const val MASTERY_BOX = 4
    private val REVIEW_INTERVALS = mapOf(1 to 1L, 2 to 3L, 3 to 7L, 4 to 14L)

    fun readState(context: Context): ProgressState {
        val prefs = prefs(context)
        val placed = prefs.getBoolean(KEY_PLACED, false)
        val level = Level.fromIndex(prefs.getInt(KEY_LEVEL, 0))
        val boxes = readBoxes(prefs)
        val due = readDue(prefs)
        val mastered = boxes.filterValues { it >= MASTERY_BOX }.keys
        val today = LocalDate.now()
        val lessonDate = prefs.getString(KEY_LESSON_DATE, null)
        val lessonTopic = prefs.getString(KEY_LESSON_TOPIC, null)
        val todayDone = lessonDate == today.toString() && lessonTopic != null
        val dueTopicIds = due.filter { (_, date) -> date <= today }.keys
        val wrong = readWrong(prefs)
        val orderedDueIds = dueTopicIds.sortedWith(
            compareByDescending<String> { wrong[it] ?: 0 }.thenBy { boxes[it] ?: 0 }
        )
        val dueTopics = orderedDueIds.mapNotNull { id -> findTopic(id) }
        val pool = GrammarCurriculum.topicsByLevel[level].orEmpty()
        val lessonTopicNext = pool.firstOrNull {
            it.id !in mastered && (boxes[it.id] ?: 0) == 0
        }
        return ProgressState(
            placementDone = placed,
            level = level,
            masteredTopicIds = mastered,
            activeBoxTopicIds = boxes.filterValues { it in 1 until MASTERY_BOX }.keys,
            todayLessonTopicId = if (!placed) null else lessonTopicNext?.id,
            todayLessonDone = todayDone,
            lessonDoneTopicId = if (todayDone) lessonTopic else null,
            dueReviewTopics = dueTopics,
            streakDays = prefs.getInt(KEY_STREAK, 0),
            allMasteredFinished = level == Level.C1 &&
                GrammarCurriculum.levelIsMastered(level, masteredList(prefs)),
            weakTopicIds = wrong.filterValues { it > 0 }
                .entries.sortedByDescending { it.value }.take(3).map { it.key },
            streakFreezes = prefs.getInt(KEY_FREEZE, 0),
            quickRecallDone = prefs.getString(KEY_QUICK_DATE, null) == today.toString(),
            lastStudyDate = prefs.getString(KEY_LAST_STUDY, null)?.let {
                runCatching { LocalDate.parse(it) }.getOrNull()
            },
            boxOf = boxes
        )
    }

    private fun masteredList(prefs: android.content.SharedPreferences): Set<String> =
        readBoxes(prefs).filterValues { it >= MASTERY_BOX }.keys

    fun markPlacement(level: Level, context: Context) {
        val p = prefs(context)
        val wasPlaced = p.getBoolean(KEY_PLACED, false)
        val oldOrdinal = p.getInt(KEY_LEVEL, level.ordinal)
        val editor = p.edit()
            .putBoolean(KEY_PLACED, true)
            .putInt(KEY_LEVEL, level.ordinal)
            .remove(KEY_LESSON_DATE)
            .remove(KEY_LESSON_TOPIC)
            .remove(KEY_LASTQ)
            .putString(KEY_LAST_PLACEMENT, LocalDate.now().toString())
            .putString(KEY_GROWTH, if (wasPlaced && level.ordinal > oldOrdinal) "$oldOrdinal:${level.ordinal}" else "")
        if (!wasPlaced) {
            // First placement only: a clean start at the measured level.
            // A re-test must NEVER wipe the learner's boxes, reviews or mastery.
            editor.remove(KEY_BOXES).remove(KEY_DUE)
        }
        editor.apply()
    }

    /** A retest that found real growth (old level, new level) \u2014 read once, then cleared. */
    fun takeGrowth(context: Context): Pair<Level, Level>? {
        val raw = prefs(context).getString(KEY_GROWTH, null)
        if (raw.isNullOrBlank()) return null
        prefs(context).edit().putString(KEY_GROWTH, "").apply()
        val parts = raw.split(":")
        val old = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val new = parts.getOrNull(1)?.toIntOrNull() ?: return null
        return Level.fromIndex(old) to Level.fromIndex(new)
    }

    /** Days since the last placement test; null when never taken. */
    fun daysSincePlacement(context: Context): Int? {
        val raw = prefs(context).getString(KEY_LAST_PLACEMENT, null) ?: return null
        val last = runCatching { LocalDate.parse(raw) }.getOrNull() ?: return null
        return (LocalDate.now().toEpochDay() - last.toEpochDay()).toInt()
    }

    fun recordLesson(context: Context, topicId: String) {
        val p = prefs(context)
        val today = LocalDate.now()
        val boxes = readBoxes(p).toMutableMap()
        boxes[topicId] = maxOf(boxes[topicId] ?: 0, 1)
        val due = readDue(p).toMutableMap()
        due[topicId] = today.plusDays(1)
        applyStreak(p, today)
        p.edit()
            .putStringSet(KEY_BOXES, boxes.map { "${it.key}:${it.value}" }.toSet())
            .putStringSet(KEY_DUE, due.map { "${it.key}:${it.value}" }.toSet())
            .putString(KEY_LESSON_DATE, today.toString())
            .putString(KEY_LESSON_TOPIC, topicId)
            .apply()
    }

    /** Last correctly-answered question per topic ("topicId:hash") \u2014 variety-gates mastery. */
    private fun readLastQ(prefs: android.content.SharedPreferences): Map<String, String> {
        val map = linkedMapOf<String, String>()
        prefs.getStringSet(KEY_LASTQ, emptySet()).orEmpty().forEach { entry ->
            val idx = entry.indexOf(':')
            if (idx > 0) map[entry.substring(0, idx)] = entry.substring(idx + 1)
        }
        return map
    }

    /**
     * A passed review moves the topic one box forward \u2014 but only if the question was
     * DIFFERENT from the last one answered correctly on this topic. Repeating the
     * same sentence proves memory of one item, not knowledge of the rule, so it
     * keeps the review schedule moving without granting a box.
     */
    /** Returns (box after this review, whether the box advanced). */
    fun markReviewCorrect(context: Context, topicId: String, questionKey: String? = null): Pair<Int, Boolean> {
        val p = prefs(context)
        // Mastery is derived from the box count everywhere \u2014 no second list to drift.
        val boxes = readBoxes(p).toMutableMap()
        val lastQ = readLastQ(p).toMutableMap()
        val oldBox = boxes[topicId] ?: 0
        var newBox = oldBox + 1
        if (questionKey != null) {
            val hash = Integer.toHexString(questionKey.hashCode())
            if (lastQ[topicId] == hash) {
                newBox = boxes[topicId] ?: 1
            } else {
                lastQ[topicId] = hash
            }
        }
        boxes[topicId] = newBox
        val due = readDue(p).toMutableMap()
        due[topicId] = LocalDate.now().plusDays(REVIEW_INTERVALS[newBox] ?: 14L)
        val today = LocalDate.now()
        applyStreak(p, today)
        p.edit()
            .putStringSet(KEY_BOXES, boxes.map { "${it.key}:${it.value}" }.toSet())
            .putStringSet(KEY_DUE, due.map { "${it.key}:${it.value}" }.toSet())
            .putStringSet(KEY_LASTQ, lastQ.map { "${it.key}:${it.value}" }.toSet())
            .apply()
        return newBox to (newBox > oldBox)
    }

    fun recordStreakOnly(context: Context) {
        noteStudyHour(context)
        applyStreak(prefs(context), LocalDate.now())
    }

    /** Remember the hours this learner actually studies, so reminders land in that window. */
    fun noteStudyHour(context: Context) {
        val p = prefs(context)
        val prev = p.getString(KEY_STUDY_HOURS, "").orEmpty()
            .split(",").filter { it.isNotBlank() }
        val next = (prev + java.time.LocalTime.now().hour.toString()).takeLast(5)
        p.edit().putString(KEY_STUDY_HOURS, next.joinToString(",")).apply()
    }

    /** True only once a day, inside 2h of the learner\u2019s usual study hour (9\u201320 by default). */
    fun reminderDueNow(context: Context): Boolean {
        val p = prefs(context)
        val today = LocalDate.now().toString()
        if (p.getString(KEY_LAST_REMIND, "") == today) return false
        val nowHour = java.time.LocalTime.now().hour
        val hours = p.getString(KEY_STUDY_HOURS, "").orEmpty()
            .split(",").filter { it.isNotBlank() }.mapNotNull { it.toIntOrNull() }
        val due = if (hours.isEmpty()) {
            nowHour in 9..20
        } else {
            hours.any { h ->
                val diff = kotlin.math.abs(nowHour - h)
                minOf(diff, 24 - diff) <= 2
            }
        }
        if (due) p.edit().putString(KEY_LAST_REMIND, today).apply()
        return due
    }

    fun totalAnswers(context: Context): Int =
        prefs(context).getStringSet(KEY_LOG, emptySet()).orEmpty().size

    /** Achievements earned but never shown yet \u2014 each pops once, then is remembered. */
    fun newAchievements(context: Context, s: ProgressState): List<String> {
        val p = prefs(context)
        val shown = p.getStringSet(KEY_ACH_SHOWN, emptySet()).orEmpty()
        val answers = totalAnswers(context)
        val learned = (s.activeBoxTopicIds + s.masteredTopicIds).size
        val earned = buildList {
            if (learned >= 1) add("\uD83C\uDF31 First lesson finished")
            if (learned >= 5) add("\uD83D\uDCDA Five lessons opened")
            if (s.masteredTopicIds.size >= 1) add("\uD83C\uDFC5 First topic mastered")
            if (s.masteredTopicIds.size >= 5) add("\uD83E\uDD47 Five topics mastered")
            if (s.streakDays >= 7) add("\uD83D\uDD25 Seven-day streak")
            if (s.streakDays >= 30) add("\uD83D\uDC8E Thirty-day streak")
            if (answers >= 100) add("\uD83D\uDCAF One hundred answers answered")
            if (answers >= 500) add("\uD83D\uDE80 Five hundred answers answered")
        }
        val fresh = earned.filter { it !in shown }
        if (fresh.isNotEmpty()) {
            p.edit().putStringSet(KEY_ACH_SHOWN, (shown + fresh).toSet()).apply()
        }
        return fresh
    }

    fun themeMode(context: Context): Int = prefs(context).getInt(KEY_THEME, 0)

    fun setThemeMode(context: Context, mode: Int) {
        prefs(context).edit().putInt(KEY_THEME, mode).apply()
    }

    /** A forgotten topic drops a box and comes back tomorrow. */
    fun markReviewWrong(context: Context, topicId: String) {
        val p = prefs(context)
        val boxes = readBoxes(p).toMutableMap()
        val newBox = ((boxes[topicId] ?: 1) - 1).coerceAtLeast(1)
        boxes[topicId] = newBox
        val due = readDue(p).toMutableMap()
        due[topicId] = LocalDate.now().plusDays(1)
        // A review attempt (even a failed one) still counts as studying today.
        applyStreak(p, LocalDate.now())
        p.edit()
            .putStringSet(KEY_BOXES, boxes.map { "${it.key}:${it.value}" }.toSet())
            .putStringSet(KEY_DUE, due.map { "${it.key}:${it.value}" }.toSet())
            .apply()
    }

    private fun applyStreak(p: android.content.SharedPreferences, today: LocalDate) {
        val last = p.getString(KEY_LAST_STUDY, null)?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        }
        val streak = p.getInt(KEY_STREAK, 0)
        var freezes = p.getInt(KEY_FREEZE, 0)
        val newStreak = when {
            last == today -> streak
            last == today.minusDays(1) -> streak + 1
            last != null && last < today.minusDays(1) && freezes > 0 -> {
                freezes -= 1
                streak + 1
            }
            else -> 1
        }
        var earned = p.getInt(KEY_FREEZE_EARN, 0)
        if (last != today) {
            earned += 1
            if (earned >= 5) {
                earned = 0
                if (freezes < 1) freezes += 1
            }
        }
        p.edit()
            .putInt(KEY_STREAK, newStreak)
            .putInt(KEY_FREEZE, freezes)
            .putInt(KEY_FREEZE_EARN, earned)
            .putString(KEY_LAST_STUDY, today.toString())
            .apply()
    }

    fun recordQuickRecall(context: Context, results: List<ExerciseResult>) {
        if (results.isEmpty()) return
        recordAnswers(context, results)
        val due = readDue(prefs(context))
        val today = LocalDate.now()
        results.filter { it.correct }.map { it.topicId }.distinct().forEach { id ->
            if ((due[id] ?: LocalDate.MAX) <= today) {
                markReviewCorrect(context, id)
            }
        }
        val p = prefs(context)
        p.edit().putString(KEY_QUICK_DATE, today.toString()).apply()
        applyStreak(p, today)
        results.filter { !it.correct }.map { it.topicId }.distinct().forEach { id ->
            if ((due[id] ?: LocalDate.MAX) <= today) {
                markReviewWrong(context, id)
            }
        }
    }

    fun levelUp(context: Context) {
        val p = prefs(context)
        val current = Level.fromIndex(p.getInt(KEY_LEVEL, 0))
        current.next?.let { p.edit().putInt(KEY_LEVEL, it.ordinal).apply() }
    }

    fun reminderMessage(context: Context): Pair<String, String>? {
        val state = readState(context)
        val longAgo = state.lastStudyDate != null &&
            state.lastStudyDate < LocalDate.now().minusDays(1)
        return when {
            !state.placementDone ->
                "Find your English level" to "Take the 15-question mixed grammar test in Grammar Daily \u2014 it takes 5 minutes."
            longAgo && state.streakDays > 0 ->
                "Your streak is waiting \uD83D\uDD25" to "${state.streakDays} days of English \u2014 one 1-minute quick recall in Grammar Daily keeps it alive."
            longAgo ->
                "One small step today" to "A 1-minute quick recall in Grammar Daily is enough \u2014 little and often wins."
            state.dueReviewTopics.isNotEmpty() ->
                pickMemoryLine(state.dueReviewTopics, "Review due: ")
            state.todayLessonDone -> {
                val nextTopic = state.todayLessonTopicId?.let { findTopic(it) }
                if (nextTopic != null) {
                    "Well done today!" to "Today's lesson is finished. ${nextTopic.title} is waiting for tomorrow \u2014 or practice it again now if you like."
                } else {
                    "Grammar Daily" to "Streak: ${state.streakDays} days. See you tomorrow for the next lesson!"
                }
            }
            else -> {
                val topic = state.todayLessonTopicId?.let { findTopic(it) } ?: return null
                pickMemoryLine(listOf(topic), "Today: ")
            }
        }
    }

    private fun pickMemoryLine(topics: List<Topic>, titlePrefix: String): Pair<String, String> {
        val topic = topics.first()
        val lines = mutableListOf<Pair<String, String>>()
        lines += titlePrefix + topic.title to topic.tip
        Rules.forTopic(topic.id)?.let { rule ->
            if (rule.wrong.isNotBlank() && rule.right.isNotBlank()) {
                lines += "Don\u2019t say: ${rule.wrong}" to "Say: ${rule.right} \u2014 ${rule.why}"
            }
            if (rule.pattern.isNotBlank()) {
                lines += "The pattern: ${topic.title}" to rule.pattern
            }
        }
        ChunkBank.byTopic[topic.id].orEmpty().forEach { chunk ->
            lines += "Say it as one block" to chunk
        }
        if (lines.size == 1) return lines[0]
        val slot = (System.currentTimeMillis() / 7_200_000L) % lines.size
        return lines[slot.toInt()]
    }

    private fun findTopic(id: String): Topic? =
        GrammarCurriculum.topicsByLevel.values.flatten().firstOrNull { it.id == id }

    private fun readBoxes(prefs: android.content.SharedPreferences): Map<String, Int> =
        decodeIntMap(prefs.getStringSet(KEY_BOXES, emptySet()))

    private fun readWrong(prefs: android.content.SharedPreferences): Map<String, Int> =
        decodeIntMap(prefs.getStringSet(KEY_WRONG, emptySet()))

    fun readWrongCounts(context: Context): Map<String, Int> =
        readWrong(prefs(context))

    private const val KEY_TRANSLATE_LANG = "translate_lang"

    fun translateLang(context: Context): String? =
        prefs(context).getString(KEY_TRANSLATE_LANG, null)

    fun setTranslateLang(context: Context, code: String?) {
        val editor = prefs(context).edit()
        if (code == null) editor.remove(KEY_TRANSLATE_LANG) else editor.putString(KEY_TRANSLATE_LANG, code)
        editor.apply()
    }

    fun recordAnswers(context: Context, results: List<ExerciseResult>) {
        if (results.isEmpty()) return
        logAnswers(prefs(context), results)
        val wrong = readWrong(prefs(context)).toMutableMap()
        results.forEach { r ->
            if (r.correct) {
                val c = wrong[r.topicId] ?: 0
                if (c > 0) wrong[r.topicId] = c - 1 else wrong.remove(r.topicId)
            } else {
                wrong[r.topicId] = (wrong[r.topicId] ?: 0) + 1
            }
        }
        prefs(context)
            .edit()
            .putStringSet(KEY_WRONG, wrong.filterValues { it > 0 }.map { "${it.key}:${it.value}" }.toSet())
            .apply()
        results.filter { !it.correct && it.prompt.isNotBlank() }.forEach { r ->
            logMistake(context, r.topicId, r.kind.name, r.prompt, r.given.orEmpty(), r.rightAnswer)
        }
    }

    /** One real mistake, kept as topic|kind|prompt|given|right so the AI coach can read it. */
    private fun logMistake(context: Context, topicId: String, kind: String, prompt: String, given: String, right: String) {
        fun clean(s: String) = s.replace("|", " ").replace("\n", " ").take(120)
        val entry = listOf(clean(topicId), clean(kind), clean(prompt), clean(given), clean(right)).joinToString("|")
        val cur = prefs(context).getString(KEY_MISTAKES, null).orEmpty().split("\n").filter { it.isNotBlank() }
        val combined = (cur + entry).takeLast(40)
        prefs(context).edit().putString(KEY_MISTAKES, combined.joinToString("\n")).apply()
    }

    /** Most recent mistakes first. */
    fun recentMistakes(context: Context): List<String> =
        prefs(context).getString(KEY_MISTAKES, null).orEmpty()
            .split("\n")
            .filter { it.isNotBlank() }
            .reversed()
    

    fun findTopicById(id: String): Topic? = findTopic(id)

    // --- activity log & mistake patterns ---

    private fun logAnswers(p: android.content.SharedPreferences, results: List<ExerciseResult>) {
        val today = LocalDate.now().toString()
        val current = p.getStringSet(KEY_LOG, emptySet()).orEmpty()
        val additions = results.map { "$today:${it.topicId}:${if (it.correct) 1 else 0}" }
        val combined = (current + additions).sorted().takeLast(400)
        p.edit().putStringSet(KEY_LOG, combined.toSet()).apply()
    }

    data class StudyStats(
        val answered: Int,
        val correct: Int,
        val topFamilies: List<Pair<String, Int>>
    )

    /** Last 7 days at a glance \u2014 the weekly digest card. */
    data class WeekDigest(
        val daysActive: Int,
        val answered: Int,
        val correct: Int,
        val topicsTouched: Int
    )

    fun weekDigest(context: Context): WeekDigest {
        val log = prefs(context).getStringSet(KEY_LOG, emptySet()).orEmpty()
        val cutoff = LocalDate.now().minusDays(6)
        var answered = 0
        var correct = 0
        val days = mutableSetOf<LocalDate>()
        val topics = mutableSetOf<String>()
        log.forEach { entry ->
            // entry = date:topicId:0|1 \u2014 topicId contains ':' itself, so split on
            // the FIRST and LAST colon only (same parser as studyStats).
            val first = entry.indexOf(':')
            val last = entry.lastIndexOf(':')
            if (first <= 0 || last <= first) return@forEach
            val day = runCatching { LocalDate.parse(entry.substring(0, first)) }.getOrNull() ?: return@forEach
            if (day < cutoff) return@forEach
            val ok = entry.substring(last + 1).toIntOrNull() ?: return@forEach
            answered += 1
            if (ok == 1) correct += 1
            days.add(day)
            topics.add(entry.substring(first + 1, last))
        }
        return WeekDigest(days.size, answered, correct, topics.size)
    }

    fun studyStats(context: Context): StudyStats {
        val log = prefs(context).getStringSet(KEY_LOG, emptySet()).orEmpty()
        val cutoff = LocalDate.now().minusDays(30)
        var answered = 0
        var correct = 0
        val familyWrong = mutableMapOf<String, Int>()
        log.forEach { entry ->
            // entry = date:topicId:0|1 — topicId itself contains ':' (A1:be), so
            // split on the FIRST and LAST colon, not on every colon.
            val first = entry.indexOf(':')
            val last = entry.lastIndexOf(':')
            if (first <= 0 || last <= first) return@forEach
            val day = runCatching { LocalDate.parse(entry.substring(0, first)) }.getOrNull() ?: return@forEach
            val ok = entry.substring(last + 1).toIntOrNull() ?: return@forEach
            if (day < cutoff) return@forEach
            val topicId = entry.substring(first + 1, last)
            answered += 1
            if (ok == 1) correct += 1
            if (ok == 0) {
                val family = TopicFamily.familyOf(topicId)
                familyWrong[family] = (familyWrong[family] ?: 0) + 1
            }
        }
        return StudyStats(
            answered = answered,
            correct = correct,
            topFamilies = familyWrong.entries
                .sortedByDescending { it.value }
                .take(3)
                .map { it.key to it.value }
        )
    }

    // --- backup & restore (one small JSON file) ---

    fun exportJson(context: Context): String {
        val map = prefs(context).all
        val entries = map.entries.sortedBy { it.key }
        val body = entries.joinToString(",\n") { (k, v) ->
            "  " + org.json.JSONObject.quote(k) + ": " + when (v) {
                is String -> org.json.JSONObject.quote(v)
                is Boolean -> v.toString()
                is Int -> v.toString()
                is Long -> v.toString()
                is Float -> v.toString()
                is Set<*> -> org.json.JSONArray(v.filterIsInstance<String>())
                else -> org.json.JSONObject.quote(v.toString())
            }
        }
        return "{\n  \"app\": \"grammar-daily\",\n  \"backupVersion\": 1,\n  \"data\": {\n" + body + "\n  }\n}"
    }

    fun importJson(context: Context, json: String): Boolean {
        return try {
            val data = org.json.JSONObject(json).getJSONObject("data")
            val editor = prefs(context).edit()
            editor.clear()
            data.keys().forEach { k ->
                when (val v = data.get(k)) {
                    is String -> editor.putString(k, v)
                    is Boolean -> editor.putBoolean(k, v)
                    is Int -> editor.putInt(k, v)
                    is Long -> editor.putLong(k, v)
                    is Double -> editor.putFloat(k, v.toFloat())
                    is org.json.JSONArray -> {
                        val set = mutableSetOf<String>()
                        for (i in 0 until v.length()) set.add(v.getString(i))
                        editor.putStringSet(k, set)
                    }
                }
            }
            editor.apply()
            true
        } catch (t: Throwable) {
            false
        }
    }

    private fun readDue(prefs: android.content.SharedPreferences): Map<String, LocalDate> =
        decodeStringMap(prefs.getStringSet(KEY_DUE, emptySet()))
            .mapValues { runCatching { LocalDate.parse(it.value) }.getOrDefault(LocalDate.MIN) }

    private fun decodeStringMap(raw: Set<String>?): Map<String, String> =
        raw.orEmpty().mapNotNull { entry ->
            val idx = entry.lastIndexOf(':')
            if (idx <= 0) return@mapNotNull null
            entry.substring(0, idx) to entry.substring(idx + 1)
        }.toMap()

    private fun decodeIntMap(raw: Set<String>?): Map<String, Int> =
        raw.orEmpty().mapNotNull { entry ->
            val idx = entry.lastIndexOf(':')
            if (idx <= 0) return@mapNotNull null
            val v = entry.substring(idx + 1).toIntOrNull() ?: return@mapNotNull null
            entry.substring(0, idx) to v
        }.toMap()

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

object TextScale {
    fun get(context: Context): Float =
        context.getSharedPreferences("grammar_daily", Context.MODE_PRIVATE)
            .getFloat("text_scale", 1f)

    fun set(context: Context, value: Float) {
        context.getSharedPreferences("grammar_daily", Context.MODE_PRIVATE)
            .edit()
            .putFloat("text_scale", value)
            .apply()
    }
}
