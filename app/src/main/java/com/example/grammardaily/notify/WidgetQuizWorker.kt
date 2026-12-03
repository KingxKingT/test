package com.example.grammardaily.notify

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.grammardaily.data.WidgetQuizStore
import com.example.grammardaily.widget.GrammarWidget
import java.util.concurrent.TimeUnit

/**
 * Silent widget refresh: no notification, no sound. A few times a day it swaps
 * the widget's question for a fresh one (weighted toward reviews due today),
 * so the home screen itself becomes the reminder - the learner sees a new
 * grammar test sitting there and can answer it with one tap.
 */
class WidgetQuizWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext
        WidgetQuizStore.next(context)
        GrammarWidget().updateAll(context)
        return Result.success()
    }

    companion object {
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<WidgetQuizWorker>(2, TimeUnit.HOURS)
                .setInitialDelay(1, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "widget_quiz_rotation",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
