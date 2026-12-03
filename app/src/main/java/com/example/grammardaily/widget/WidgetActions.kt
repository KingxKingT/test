package com.example.grammardaily.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.example.grammardaily.data.WidgetQuizStore

/**
 * The learner tapped one of the answer options directly on the widget.
 * Grade it, store the result, and re-render the widget in feedback mode.
 */
class WidgetAnswerAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val chosen = parameters[WidgetQuizStore.KEY_OPT] ?: return
        WidgetQuizStore.answer(context, chosen)
        GrammarWidget().updateAll(context)
    }
}

/**
 * The learner asked for the next question (or the silent rotation worker
 * fired) \u2014 swap in a fresh question and re-render.
 */
class WidgetNextAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        WidgetQuizStore.next(context)
        GrammarWidget().updateAll(context)
    }
}
