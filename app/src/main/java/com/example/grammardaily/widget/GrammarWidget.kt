package com.example.grammardaily.widget

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.SizeMode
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
import com.example.grammardaily.data.Level
import com.example.grammardaily.data.MistakeBank
import com.example.grammardaily.data.ProgressStore

class GrammarWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Single

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val state = ProgressStore.readState(context)
        val showPlacement = !state.placementDone
        val allTopics = GrammarCurriculum.topicsByLevel.values.flatten()
        val topic = state.todayLessonTopicId?.let { topicId -> allTopics.firstOrNull { it.id == topicId } }
        val doneTopic = state.lessonDoneTopicId?.let { doneId -> allTopics.firstOrNull { it.id == doneId } }
        val allDone = state.allMasteredFinished

        // One real learner mistake per day, picked to fit the learner's level.
        // LocalDate-based so the card flips at local midnight, like the rest of the app.
        val dayIndex = java.time.LocalDate.now().toEpochDay().toInt()
        val mistakePool = MistakeBank.cards.filter { c ->
            (Level.entries.firstOrNull { it.code == c.topicId.substringBefore(":") }?.ordinal ?: 99) <=
                state.level.ordinal
        }.ifEmpty { MistakeBank.cards }
        val mistake = mistakePool[dayIndex % mistakePool.size]

        provideContent {
            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(GlanceTheme.colors.background)
                        .clickable(actionStartActivity(Intent(context, MainActivity::class.java)))
                        .padding(10.dp),
                    horizontalAlignment = Alignment.Horizontal.Start
                ) {
                    Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
                        Text(
                            text = if (showPlacement) "Grammar Daily" else "English ${state.level.code} \u00b7 ${state.level.title}",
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
                    }
                    Spacer(modifier = GlanceModifier.height(4.dp))

                    if (showPlacement) {
                        Text(
                            text = "Tap to take the grammar test and find your level",
                            style = TextStyle(color = GlanceTheme.colors.onBackground, fontSize = 12.sp),
                            maxLines = 2
                        )
                    } else {
                        // ---- Today's grammar + how to use it ----
                        val focus = if (state.todayLessonDone) doneTopic else topic
                        if (state.todayLessonDone) {
                            Text(
                                text = "\u2705 Done today: " + (focus?.title ?: "lesson"),
                                style = TextStyle(
                                    color = GlanceTheme.colors.onBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1
                            )
                        } else if (focus != null) {
                            Text(
                                text = (if (focus.icon.isNotBlank()) focus.icon + " " else "") + focus.title,
                                style = TextStyle(
                                    color = GlanceTheme.colors.onBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                maxLines = 2
                            )
                        } else if (allDone) {
                            Text(
                                text = "All lessons mastered \u2014 keep reading real English!",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                maxLines = 2
                            )
                        } else if (state.dueReviewTopics.isNotEmpty()) {
                            Text(
                                text = "\uD83D\uDD01 Reviews are due \u2014 tap to keep them yours",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onBackground,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                maxLines = 2
                            )
                        }
                        focus?.let { t ->
                            Spacer(modifier = GlanceModifier.height(2.dp))
                            Text(
                                text = "Use it when: " + t.tip,
                                style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 11.sp),
                                maxLines = 2
                            )
                            t.examples.firstOrNull()?.let { ex ->
                                Text(
                                    text = ex,
                                    style = TextStyle(color = GlanceTheme.colors.secondary, fontSize = 11.sp),
                                    maxLines = 2
                                )
                            }
                        }
                        Spacer(modifier = GlanceModifier.height(5.dp))
                        // ---- Mistake of the day: fix it ----
                        Text(
                            text = "\ud83d\udeab Fix this mistake today",
                            style = TextStyle(
                                color = GlanceTheme.colors.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "\u274c " + mistake.wrong,
                            style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 11.sp),
                            maxLines = 2
                        )
                        Text(
                            text = "\u2705 " + mistake.right,
                            style = TextStyle(
                                color = GlanceTheme.colors.onBackground,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            ),
                            maxLines = 2
                        )
                        Text(
                            text = mistake.why,
                            style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 10.sp),
                            maxLines = 2
                        )
                    }
                    Spacer(modifier = GlanceModifier.height(5.dp))
                    val levelTopics = GrammarCurriculum.topicsByLevel[state.level].orEmpty()
                    val masteredCount = levelTopics.count { it.id in state.masteredTopicIds }
                    LinearProgressIndicator(
                        progress = if (levelTopics.isEmpty()) 0f else masteredCount.toFloat() / levelTopics.size,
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
