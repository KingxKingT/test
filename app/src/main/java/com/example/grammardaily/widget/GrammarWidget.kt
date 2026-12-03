package com.example.grammardaily.widget

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.example.grammardaily.MainActivity
import com.example.grammardaily.data.GrammarCurriculum
import com.example.grammardaily.data.ProgressStore
import com.example.grammardaily.data.WidgetQuizStore

/**
 * The home-screen widget is a real test, not a notification:
 *  - it shows one live grammar question (weighted toward reviews due today),
 *  - the learner answers it right on the home screen and gets feedback in place,
 *  - a silent rotation worker swaps in a fresh question a few times a day,
 *    which quietly pulls the learner back - no notification needed.
 */
class GrammarWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = ProgressStore.readState(context)
        val showPlacement = !state.placementDone
        val quiz = if (showPlacement) null else WidgetQuizStore.current(context)
        val topicTitle = quiz?.let { q ->
            GrammarCurriculum.topicsByLevel.values.flatten().firstOrNull { it.id == q.topicId }?.title
                ?: q.topicId.substringAfter(":").replace("-", " ")
        }
        val levelTopics = GrammarCurriculum.topicsByLevel[state.level].orEmpty()
        val masteredCount = levelTopics.count { it.id in state.masteredTopicIds }

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.background)
                        .padding(10.dp),
                    horizontalAlignment = Alignment.Horizontal.Start
                ) {
                    // ---------- Header ----------
                    Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                        Text(
                            text = if (showPlacement) "Grammar Daily"
                            else "English ${state.level.code} \u00b7 ${state.level.title}",
                            style = TextStyle(
                                color = GlanceTheme.colors.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            maxLines = 1
                        )
                        if (state.streakDays > 0) {
                            Spacer(modifier = GlanceModifier.width(6.dp))
                            Text(
                                text = "\ud83d\udd25${state.streakDays}",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            )
                        }
                        if (state.dueReviewTopics.isNotEmpty() && !showPlacement) {
                            Spacer(modifier = GlanceModifier.width(6.dp))
                            Text(
                                text = "\ud83d\udd01${state.dueReviewTopics.size}",
                                style = TextStyle(
                                    color = GlanceTheme.colors.secondary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                    Spacer(modifier = GlanceModifier.height(4.dp))

                    if (showPlacement) {
                        // Not tested yet: one tap opens the placement test.
                        Text(
                            text = "Tap to take the grammar test and find your level",
                            style = TextStyle(
                                color = GlanceTheme.colors.onBackground,
                                fontSize = 12.sp
                            ),
                            maxLines = 2,
                            modifier = GlanceModifier.clickable(
                                actionStartActivity(Intent(context, MainActivity::class.java))
                            )
                        )
                    } else if (quiz != null) {
                        // ---------- Live question ----------
                        Text(
                            text = (if (quiz.fromReview) "\ud83d\udd01 Review test \u2014 "
                            else "\u26a1 Daily test \u2014 ") + (topicTitle ?: ""),
                            style = TextStyle(
                                color = GlanceTheme.colors.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            maxLines = 1
                        )
                        Spacer(modifier = GlanceModifier.height(3.dp))
                        Text(
                            text = quiz.question,
                            style = TextStyle(
                                color = GlanceTheme.colors.onBackground,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            ),
                            maxLines = 3
                        )
                        Spacer(modifier = GlanceModifier.height(5.dp))

                        if (quiz.chosenIndex == -1) {
                            // Unanswered: four tappable answer rows, right on the widget.
                            quiz.options.forEachIndexed { i, opt ->
                                Row(
                                    modifier = GlanceModifier
                                        .fillMaxWidth()
                                        .background(GlanceTheme.colors.secondaryContainer)
                                        .clickable(
                                            actionRunCallback<WidgetAnswerAction>(
                                                actionParametersOf(WidgetQuizStore.KEY_OPT to i)
                                            )
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.Vertical.CenterVertically
                                ) {
                                    Text(
                                        text = "${('A' + i)}) $opt",
                                        style = TextStyle(
                                            color = GlanceTheme.colors.onSecondaryContainer,
                                            fontSize = 12.sp
                                        ),
                                        maxLines = 1
                                    )
                                }
                                Spacer(modifier = GlanceModifier.height(3.dp))
                            }
                        } else {
                            // Answered: in-widget feedback.
                            val correctText = quiz.options.getOrNull(quiz.correctIndex).orEmpty()
                            if (quiz.wasCorrect == true) {
                                Text(
                                    text = "\u2705 Right! \u201c$correctText\u201d",
                                    style = TextStyle(
                                        color = GlanceTheme.colors.primary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 2
                                )
                            } else {
                                Text(
                                    text = "\u274c Not quite \u2014 the right answer: \u201c$correctText\u201d",
                                    style = TextStyle(
                                        color = GlanceTheme.colors.onBackground,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 2
                                )
                            }
                            val note = quiz.optionNotes.getOrNull(quiz.chosenIndex).orEmpty()
                            if (quiz.wasCorrect == false && note.isNotBlank()) {
                                Spacer(modifier = GlanceModifier.height(2.dp))
                                Text(
                                    text = "\ud83d\udd17 Why not that: $note",
                                    style = TextStyle(
                                        color = GlanceTheme.colors.onSurface,
                                        fontSize = 10.sp
                                    ),
                                    maxLines = 3
                                )
                            }
                            if (quiz.explanation.isNotBlank()) {
                                Spacer(modifier = GlanceModifier.height(2.dp))
                                Text(
                                    text = "\ud83d\udca1 " + quiz.explanation,
                                    style = TextStyle(
                                        color = GlanceTheme.colors.secondary,
                                        fontSize = 10.sp
                                    ),
                                    maxLines = 3
                                )
                            }
                            Spacer(modifier = GlanceModifier.height(5.dp))
                            Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                                Text(
                                    text = "Next question \u21bb",
                                    style = TextStyle(
                                        color = GlanceTheme.colors.primary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1,
                                    modifier = GlanceModifier.clickable(
                                        actionRunCallback<WidgetNextAction>()
                                    )
                                )
                                Spacer(modifier = GlanceModifier.width(12.dp))
                                Text(
                                    text = "Open practice \u2192",
                                    style = TextStyle(
                                        color = GlanceTheme.colors.secondary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    ),
                                    maxLines = 1,
                                    modifier = GlanceModifier.clickable(
                                        actionStartActivity<MainActivity>(
                                            parameters = actionParametersOf(
                                                WidgetQuizStore.KEY_OPEN_PRACTICE to true
                                            )
                                        )
                                    )
                                )
                            }
                        }
                    }
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    LinearProgressIndicator(
                        progress = if (levelTopics.isEmpty()) 0f
                        else masteredCount.toFloat() / levelTopics.size,
                        modifier = GlanceModifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

class GrammarWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GrammarWidget()
}
