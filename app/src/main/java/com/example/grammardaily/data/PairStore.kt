package com.example.grammardaily.data

import android.content.Context
import android.content.SharedPreferences

/** Per-pair completion record for the 7-step word-pair routine. */
object PairStore {

    private const val PREFS = "word_pairs"
    private const val KEY_DONE = "done" // set of "pairId|misses|millis"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun recordDone(context: Context, pairId: String, misses: Int) {
        val p = prefs(context)
        val others = (p.getStringSet(KEY_DONE, emptySet()) ?: emptySet())
            .filter { it.split("|").getOrNull(0) != pairId }
        p.edit().putStringSet(KEY_DONE, others.toSet() + "$pairId|$misses|${System.currentTimeMillis()}").apply()
    }

    /** Pair misses from the most recent full run, or null if never finished. */
    fun lastMisses(context: Context, pairId: String): Int? {
        val line = (prefs(context).getStringSet(KEY_DONE, emptySet()) ?: emptySet())
            .filter { it.startsWith("$pairId|") }
            .maxByOrNull { it.split("|").getOrNull(2)?.toLongOrNull() ?: 0L }
            ?: return null
        return line.split("|").getOrNull(1)?.toIntOrNull()
    }
}
