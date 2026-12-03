package com.example.grammardaily.data

import android.content.Context
import android.content.SharedPreferences
import androidx.glance.action.ActionParameters

/**
 * The question currently shown on the home-screen widget.
 *
 * The widget is a real test, not a notification: it shows one grammar question,
 * the learner taps an answer right on the home screen, and the widget reacts.
 * This store keeps the current question, the chosen option and the result so
 * the widget can survive restarts and re-renders.
 *
 * A silent rotation worker swaps in a fresh question a few times a day, so the
 * widget quietly pulls the learner back into practice without any notification.
 */
object WidgetQuizStore {

    data class WidgetQ(
        val topicId: String,
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val chosenIndex: Int,          // -1 = not answered yet
        val wasCorrect: Boolean?,      // null until answered
        val explanation: String,
        val optionNotes: List<String>,
        val fromReview: Boolean        // true when the topic had a review due
    )

    /** Key used by the widget option taps to carry which option was chosen. */
    val KEY_OPT: ActionParameters.Key<Int> = ActionParameters.Key("widget_option")

    /**
     * Key on the "Open practice" widget button: its name becomes the intent extra
     * "widget_practice", which MainActivity reads to open a full exercise session.
     */
    val KEY_OPEN_PRACTICE: ActionParameters.Key<Boolean> =
        ActionParameters.Key("widget_practice")

    private const val FILE = "widget_quiz"
    private const val KEY_TOPIC = "topic"
    private const val KEY_QUESTION = "question"
    private const val KEY_OPTIONS = "options"
    private const val KEY_CI = "correct_index"
    private const val KEY_CHOSEN = "chosen"
    private const val KEY_WAS_CORRECT = "was_correct"
    private const val KEY_EXPL = "explanation"
    private const val KEY_NOTES = "notes"
    private const val KEY_REVIEW = "from_review"

    private const val SEP = "\u0001"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** The question on the widget right now (picks one if none is stored yet). */
    fun current(context: Context): WidgetQ = read(context) ?: refresh(context)

    /**
     * Pick a fresh question for the widget. Priority: a topic with a review due
     * (that is the gentle reminder \u2014 the material is scheduled to come back),
     * then today's lesson topic, then weak spots, then anything already learned,
     * and finally any topic with questions at all.
     */
    fun refresh(context: Context): WidgetQ {
        val state = ProgressStore.readState(context)
        val dueIds = state.dueReviewTopics.map { it.id }.toSet()
        val candidates = (
            dueIds +
                listOfNotNull(state.todayLessonTopicId) +
                state.weakTopicIds +
                state.activeBoxTopicIds +
                state.masteredTopicIds
            )
            .distinct()
            .filter { id -> QuestionBank.byTopic(id).isNotEmpty() }
        val pool = candidates.ifEmpty { QuestionBank.all.map { it.topicId }.distinct() }
        val topicId = pool.random()
        val q = QuestionBank.byTopic(topicId).random()
        val wq = WidgetQ(
            topicId = topicId,
            question = q.question,
            options = q.options,
            correctIndex = q.correctIndex,
            chosenIndex = -1,
            wasCorrect = null,
            explanation = q.explanation,
            optionNotes = q.optionNotes,
            fromReview = topicId in dueIds
        )
        save(context, wq)
        return wq
    }

    /**
     * Record the learner's tap on the widget itself. Grades the answer, logs it
     * exactly like an in-app answer (mistake tracking, streak) and flips the
     * widget into feedback mode.
     */
    fun answer(context: Context, chosen: Int): WidgetQ {
        val q = read(context) ?: refresh(context)
        if (chosen < 0 || chosen >= q.options.size || q.chosenIndex != -1) return q
        val correct = chosen == q.correctIndex
        ProgressStore.recordAnswers(
            context,
            listOf(
                ExerciseResult(
                    topicId = q.topicId,
                    kind = ExKind.MCQ,
                    correct = correct,
                    given = q.options[chosen],
                    prompt = q.question,
                    rightAnswer = q.options[q.correctIndex]
                )
            )
        )
        ProgressStore.recordStreakOnly(context)
        val updated = q.copy(chosenIndex = chosen, wasCorrect = correct)
        save(context, updated)
        return updated
    }

    /** Skip to the next question (used by the \u21bb action and the rotation worker). */
    fun next(context: Context): WidgetQ = refresh(context)

    private fun read(context: Context): WidgetQ? {
        val p = prefs(context)
        val question = p.getString(KEY_QUESTION, null) ?: return null
        val options = p.getString(KEY_OPTIONS, null)
            ?.split(SEP)
            .orEmpty()
            .filter { it.isNotBlank() }
        if (options.size < 2) return null
        return WidgetQ(
            topicId = p.getString(KEY_TOPIC, null) ?: return null,
            question = question,
            options = options,
            correctIndex = p.getInt(KEY_CI, 0).coerceIn(0, options.size - 1),
            chosenIndex = p.getInt(KEY_CHOSEN, -1),
            wasCorrect = if (p.getInt(KEY_WAS_CORRECT, -1) == -1) null
            else p.getInt(KEY_WAS_CORRECT, -1) == 1,
            explanation = p.getString(KEY_EXPL, null).orEmpty(),
            optionNotes = p.getString(KEY_NOTES, null)
                ?.split(SEP)
                .orEmpty(),
            fromReview = p.getBoolean(KEY_REVIEW, false)
        )
    }

    private fun save(context: Context, q: WidgetQ) {
        prefs(context).edit()
            .putString(KEY_TOPIC, q.topicId)
            .putString(KEY_QUESTION, q.question)
            .putString(KEY_OPTIONS, q.options.joinToString(SEP))
            .putInt(KEY_CI, q.correctIndex)
            .putInt(KEY_CHOSEN, q.chosenIndex)
            .putInt(KEY_WAS_CORRECT, when (q.wasCorrect) {
                true -> 1
                false -> 0
                null -> -1
            })
            .putString(KEY_EXPL, q.explanation)
            .putString(KEY_NOTES, q.optionNotes.joinToString(SEP))
            .putBoolean(KEY_REVIEW, q.fromReview)
            .apply()
    }
}
