package com.example.grammardaily.data

import android.content.Context
import android.content.SharedPreferences

/**
 * The IELTS loop: test -> band -> misses become a study queue -> lessons plus
 * scheduled reviews close the queue -> the app calls the learner back to retake
 * -> band history proves the move -> an exam-day estimate tracks the trend.
 */
object IeltsStore {

    private const val PREFS = "ielts_loop"
    private const val KEY_RESULTS = "results" // set of "testId|pct|millis|topicId,topicId,..."

    data class Result(
        val testId: String,
        val pct: Int,
        val millis: Long,
        val missedTopicIds: List<String>
    )

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun recordResult(context: Context, testId: String, pct: Int, missedTopicIds: List<String>) {
        val p = prefs(context)
        val entry = "$testId|$pct|${System.currentTimeMillis()}|" + missedTopicIds.joinToString(",")
        p.edit().putStringSet(KEY_RESULTS, (p.getStringSet(KEY_RESULTS, emptySet()) ?: emptySet()) + entry).apply()
    }

    fun history(context: Context): List<Result> =
        (prefs(context).getStringSet(KEY_RESULTS, emptySet()) ?: emptySet())
            .mapNotNull { line ->
                val parts = line.split("|")
                val testId = parts.getOrNull(0) ?: return@mapNotNull null
                val pct = parts.getOrNull(1)?.toIntOrNull() ?: return@mapNotNull null
                val millis = parts.getOrNull(2)?.toLongOrNull() ?: 0L
                val missed = (parts.getOrNull(3) ?: "").split(',').filter { it.isNotBlank() }
                Result(testId, pct, millis, missed)
            }
            .sortedBy { it.millis }

    fun resultsFor(context: Context, testId: String): List<Result> =
        history(context).filter { it.testId == testId }

    fun attempts(context: Context, testId: String): Int = resultsFor(context, testId).size

    fun bestPct(context: Context, testId: String): Int? =
        resultsFor(context, testId).maxOfOrNull { it.pct }

    fun lastResult(context: Context, testId: String): Result? =
        resultsFor(context, testId).maxByOrNull { it.millis }

    /**
     * Missed rules from the most recent attempt of this test that the learner has
     * NOT yet pushed to mastery box 2 or higher (box 2 = the rule survived a review).
     */
    fun openMisses(context: Context, testId: String, boxOf: Map<String, Int>): List<String> {
        val last = lastResult(context, testId) ?: return emptyList()
        return last.missedTopicIds.filter { (boxOf[it] ?: 0) < 2 }.distinct()
    }

    /** Exam-day estimate: average of the best pct per taken test, on a half-band scale. */
    fun examEstimate(context: Context): Pair<String, Int>? {
        val bests = IeltsBank.tests.mapNotNull { bestPct(context, it.id) }
        if (bests.isEmpty()) return null
        val avg = bests.sum() / bests.size
        val band = when {
            avg >= 85 -> "Band 8+"
            avg >= 80 -> "Band 7.5"
            avg >= 75 -> "Band 7"
            avg >= 70 -> "Band 6.5"
            avg >= 65 -> "Band 6"
            avg >= 60 -> "Band 5.5"
            avg >= 50 -> "Band 5"
            else -> "Below Band 5"
        }
        return band to avg
    }
}
