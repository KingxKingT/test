package com.example.grammardaily.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.grammardaily.data.Exercise
import com.example.grammardaily.data.CloudAi
import com.example.grammardaily.data.ChunkBank
import com.example.grammardaily.data.ExerciseEngine
import com.example.grammardaily.data.ExerciseResult
import com.example.grammardaily.data.ExKind
import com.example.grammardaily.data.GrammarCurriculum
import com.example.grammardaily.data.Level
import com.example.grammardaily.data.MistakeBank
import com.example.grammardaily.data.Placement
import com.example.grammardaily.data.AiJudge
import com.example.grammardaily.data.CoachPlan
import com.example.grammardaily.data.coachPlanBlocking
import com.example.grammardaily.data.ProgressStore
import com.example.grammardaily.data.ProgressState
import com.example.grammardaily.data.QuestionBank
import com.example.grammardaily.data.QuizQuestion
import com.example.grammardaily.data.ArabicRules
import com.example.grammardaily.data.ReadingBank
import com.example.grammardaily.data.IeltsBank
import com.example.grammardaily.data.IeltsStore
import com.example.grammardaily.data.PairStore
import com.example.grammardaily.data.WordPairBank
import com.example.grammardaily.data.Rules
import com.example.grammardaily.data.Topic
import com.example.grammardaily.data.TranslateBank
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data object Placement : AppScreen
    data class Lesson(val topic: Topic) : AppScreen
    data class TopicPractice(val topic: Topic, val daily: Boolean, val exercises: List<Exercise>) : AppScreen
    data class LevelUpTest(val questions: List<QuizQuestion>) : AppScreen
    data class Review(val topics: List<Topic>) : AppScreen
    data object VerbSettings : AppScreen
    data object VerbExercise : AppScreen
    data object Essay : AppScreen
    data class QuickRecall(val exercises: List<Exercise>) : AppScreen
    data class MixedQuiz(val exercises: List<Exercise>) : AppScreen
    data object Coach : AppScreen
    data class CoachPractice(val exercises: List<Exercise>) : AppScreen
    data class Workout(val exercises: List<Exercise>) : AppScreen
    data class Paragraph(val exercises: List<Exercise>) : AppScreen
    data class Ielts(val testId: String) : AppScreen
    data class PairRoutine(val pairId: String) : AppScreen
}

private data class ShownOption(val originalIndex: Int, val text: String, val isCorrect: Boolean)

@Composable
private fun shuffledOptions(question: QuizQuestion): List<ShownOption> {
    val indexed = question.options.mapIndexed { index, text ->
        ShownOption(index, text, index == question.correctIndex)
    }
    return remember(question) { indexed.shuffled() }
}

@Composable
fun HomeScreen(
    refresh: Int,
    onStartPlacement: () -> Unit,
    onSkipTest: () -> Unit,
    onOpenLesson: (Topic) -> Unit,
    onStartLevelUp: (List<QuizQuestion>) -> Unit,
    onExtraPractice: (Topic) -> Unit,
    onStartReview: (List<Topic>) -> Unit,
    onOpenVerbSettings: () -> Unit,
    onOpenEssay: () -> Unit,
    onQuickRecall: () -> Unit,
    onMixedQuiz: () -> Unit,
    onStartWorkout: (List<Exercise>) -> Unit,
    onStartParagraph: () -> Unit,
    onStartIelts: (String) -> Unit,
    onStartPair: (String) -> Unit,
    onBeginner: () -> Unit,
    onCoach: () -> Unit,
    textScale: Float,
    onTextScale: (Float) -> Unit,
    themeMode: Int = 0,
    onThemeMode: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    var state by remember { mutableStateOf<ProgressState?>(null) }
    LaunchedEffect(refresh) {
        state = ProgressStore.readState(context)
    }

    val current = state ?: return

    if (!current.placementDone) {
        var showConnectAi by remember { mutableStateOf(false) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Grammar Daily",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Learn English grammar, a few minutes a day",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Start learning right away \u2014 no test needed. Want to know your exact level first? There is a short 15-question check.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = onSkipTest, modifier = Modifier.fillMaxWidth()) {
                        Text("Start learning \u2014 from B1")
                    }
                    OutlinedButton(onClick = onStartPlacement, modifier = Modifier.fillMaxWidth()) {
                        Text("Check my level first (15 questions)")
                    }
                    TextButton(onClick = onBeginner, modifier = Modifier.fillMaxWidth()) {
                        Text("I\u2019m a complete beginner \u2014 start from A1")
                    }
                    if (CloudAi.configured(context) && CloudAi.isEnabled(context)) {
                        Text(
                            text = "\u2705 AI connected \u2014 " + CloudAi.currentProvider(context).label +
                                " \u00b7 " + CloudAi.currentProvider(context).model +
                                ". It will grade your answers, explain your mistakes and build your plan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    } else {
                        TextButton(onClick = { showConnectAi = true }, modifier = Modifier.fillMaxWidth()) {
                            Text("\uD83D\uDD17 Connect AI (optional \u2014 paste a free key)")
                        }
                        Text(
                            text = "The app teaches fully without AI too. Connecting just makes every explanation smarter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
            if (showConnectAi) {
                ConnectAiDialog(onDismiss = { showConnectAi = false })
            }
        }
        return
    }

    val levelTopics = GrammarCurriculum.topicsByLevel[current.level].orEmpty()
    val masteredCount = levelTopics.count { it.id in current.masteredTopicIds }
    val levelMastered = GrammarCurriculum.levelIsMastered(current.level, current.masteredTopicIds)
    val todayTopic = current.todayLessonTopicId?.let { id ->
        levelTopics.firstOrNull { it.id == id }
    }
    val doneTopic = current.lessonDoneTopicId?.let { ProgressStore.findTopicById(it) }
    val weakTopics = current.weakTopicIds.mapNotNull { ProgressStore.findTopicById(it) }
    val learnedIds = current.activeBoxTopicIds + current.masteredTopicIds
    val daysAway = current.lastStudyDate
        ?.let { java.time.LocalDate.now().toEpochDay() - it.toEpochDay() } ?: 0L
    val comebackExercise = remember(current.masteredTopicIds, current.activeBoxTopicIds) {
        (current.masteredTopicIds + current.activeBoxTopicIds)
            .firstOrNull()
            ?.let { id -> ExerciseEngine.mcqPool(id).firstOrNull() }
            ?.let { ExerciseEngine.mcqExercise(it) }
    }
    val workoutExercises = remember(refresh, current.todayLessonTopicId) {
        ExerciseEngine.dailyWorkout(
            dueTopicIds = current.dueReviewTopics.map { it.id },
            todayTopicId = current.todayLessonTopicId,
            weakTopicIds = current.weakTopicIds.toList(),
            learnedTopicIds = current.activeBoxTopicIds.toList(),
            masteredTopicIds = current.masteredTopicIds.toList()
        )
    }

    var tab by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Text("\uD83C\uDFE0") },
                    label = { Text("Learn") }
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Text("\uD83D\uDCD6") },
                    label = { Text("Path") }
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Text("\uD83C\uDFCB\uFE0F") },
                    label = { Text("Practice") }
                )
                NavigationBarItem(
                    selected = tab == 3,
                    onClick = { tab = 3 },
                    icon = { Text("\u2699\uFE0F") },
                    label = { Text("More") }
                )
            }
        }
    ) { inner ->
        AnimatedContent(
            targetState = tab,
            transitionSpec = {
                val dir = if (targetState > initialState) 1 else -1
                (slideInHorizontally { w -> dir * w } + fadeIn()) togetherWith
                    (slideOutHorizontally { w -> -dir * w } + fadeOut())
            },
            label = "tabs"
        ) { currentTab ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (currentTab) {
                // ---------------- LEARN ----------------
                0 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Grammar Daily",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Level " + current.level.code,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier
                                .background(
                                    MaterialTheme.colorScheme.secondaryContainer,
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            icon = "\uD83D\uDD25",
                            value = current.streakDays.toString(),
                            label = "day streak"
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            icon = "\u2B50",
                            value = "$masteredCount",
                            label = "mastered"
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            icon = "\uD83D\uDD01",
                            value = current.dueReviewTopics.size.toString(),
                            label = "to review"
                        )
                    }
                    Text(
                        text = if (current.streakFreezes > 0)
                            "\uD83E\uDDCA ${current.streakFreezes} streak freeze${if (current.streakFreezes == 1) "" else "s"} \u2014 a missed day will not break the streak. You earn one every 5 study days."
                        else
                            "Study 5 days to earn a \uD83E\uDDCA streak freeze \u2014 it protects your streak for one missed day.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val headline = when {
                        current.allMasteredFinished -> "You walked the whole path \uD83C\uDF89"
                        todayTopic != null && !current.todayLessonDone -> "Today's lesson"
                        levelMastered -> "Level ${current.level.code} is done!"
                        current.dueReviewTopics.isNotEmpty() -> "Reviews are due"
                        current.todayLessonDone -> "Today's lesson is done \u2705"
                        else -> "Keep the streak alive"
                    }
                    val subline = when {
                        current.allMasteredFinished -> "Every lesson is mastered. Keep reading real English every day."
                        todayTopic != null && !current.todayLessonDone -> todayTopic.title
                        levelMastered -> "All ${levelTopics.size} lessons mastered. Prove it and move up."
                        current.dueReviewTopics.isNotEmpty() -> "${current.dueReviewTopics.size} past lessons came back \u2014 pass them and they stay yours."
                        current.todayLessonDone -> "Same time tomorrow \u2014 the review is already scheduled."
                        else -> "One lesson today is enough. Little and often wins."
                    }

                    val newAch = remember(refresh) { ProgressStore.newAchievements(context, current) }
                    if (newAch.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "\uD83C\uDFC6 Achievement unlocked",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                newAch.forEach { label ->
                                    Text(
                                        text = "\u2022 $label",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }
                    val growth = remember(refresh) { ProgressStore.takeGrowth(context) }
                    var growthShown by remember(refresh) { mutableStateOf(growth != null) }
                    if (growth != null && growthShown) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "\uD83D\uDCC8 You moved up \u2014 from ${growth.first.code} to ${growth.second.code}!",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "You re-took the level test and passed higher. Two weeks of lessons really moved you up.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                TextButton(onClick = { growthShown = false }) {
                                    Text("Nice \u2014 keep going", color = MaterialTheme.colorScheme.onSecondaryContainer)
                                }
                            }
                        }
                    }
                    if (daysAway >= 5 && comebackExercise != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "\uD83D\uDC4B Welcome back \u2014 $daysAway days away",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "No guilt \u2014 your reviews waited for you and nothing was lost. One easy question to warm up?",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Button(
                                    onClick = { onStartWorkout(listOf(comebackExercise)) },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Warm me up \u2014 one easy question") }
                            }
                        }
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = subline,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Button(
                                onClick = {
                                    when {
                                        current.allMasteredFinished ->
                                            GrammarCurriculum.topicsByLevel[Level.A1]?.firstOrNull()?.let(onExtraPractice)
                                        todayTopic != null && !current.todayLessonDone -> onOpenLesson(todayTopic)
                                        levelMastered -> current.level.next?.let {
                                            onStartLevelUp(QuestionBank.levelUpQuestions(it))
                                        }
                                        current.dueReviewTopics.isNotEmpty() -> onStartReview(current.dueReviewTopics)
                                        current.todayLessonDone -> (doneTopic ?: todayTopic)?.let(onExtraPractice)
                                        else -> levelTopics.firstOrNull {
                                            it.id !in current.masteredTopicIds
                                        }?.let(onExtraPractice)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    when {
                                        current.allMasteredFinished -> "Keep practicing"
                                        todayTopic != null && !current.todayLessonDone -> "Start today's lesson"
                                        levelMastered -> "Take the level-up test"
                                        current.dueReviewTopics.isNotEmpty() -> "Do the reviews"
                                        current.todayLessonDone -> "Practice it once more"
                                        else -> "Practice something from your level"
                                    }
                                )
                            }
                            if (learnedIds.isNotEmpty()) {
                                TextButton(
                                    onClick = onQuickRecall,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (current.quickRecallDone)
                                            "\u2713 Quick recall done \u2014 memory locked for today"
                                        else
                                            "\u26A1 Quick recall \u2014 1 minute, keeps the streak",
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = {
                                    if (levelTopics.isEmpty()) 0f else masteredCount.toFloat() / levelTopics.size
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = "$masteredCount of ${levelTopics.size} lessons mastered \u00b7 Level ${current.level.code}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    if (workoutExercises.isNotEmpty()) {
                        Card(
                            onClick = { onStartWorkout(workoutExercises) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "\u26A1 Today's workout \u2014 about 5 minutes",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Text(
                                    text = "The app picks for you: a review, today's lesson, your weak spot, one mixed. No choices to make \u2014 just press start.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                    Text(
                        text = "Everything else lives in the tabs below \u2014 the full lesson path, the practice hub, and your settings.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // ---------------- PATH ----------------
                1 -> {
                    var search by remember { mutableStateOf("") }
                    val allTopics = remember {
                        Level.entries.flatMap { GrammarCurriculum.topicsByLevel[it].orEmpty() }
                    }
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("\uD83D\uDD0E Search all lessons") }
                    )
                    if (search.isNotBlank()) {
                        val hits = allTopics.filter {
                            it.title.contains(search, ignoreCase = true)
                        }
                        if (hits.isEmpty()) {
                            Text(
                                text = "No lesson matches \u201C$search\u201D \u2014 try tenses, articles, conditional...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else {
                            hits.take(8).forEach { t ->
                                Card(
                                    onClick = { onOpenLesson(t) },
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (t.icon.isNotBlank()) t.icon + "  " + t.title else t.title,
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = t.id.substringBefore(":"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Text(
                            text = "Your journey, one level at a time \u2014 your level is open, tap a level name to peek inside it. Tap any lesson to open it.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Level.entries.forEach { level ->
                            val topics = GrammarCurriculum.topicsByLevel[level].orEmpty()
                            val masteredIn = topics.count { it.id in current.masteredTopicIds }
                            var expanded by rememberSaveable {
                                mutableStateOf(level.ordinal == current.level.ordinal)
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expanded = !expanded }
                                    .padding(top = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = level.code + " \u00b7 " + level.title +
                                        " \u2014 $masteredIn of ${topics.size} mastered",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (expanded) "\u25BE" else "\u25B8",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LinearProgressIndicator(
                                progress = {
                                    if (topics.isEmpty()) 0f else masteredIn.toFloat() / topics.size
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (expanded) {
                            topics.forEach { t ->
                                val done = t.id in current.masteredTopicIds
                                val isToday = t.id == todayTopic?.id
                                Card(
                                    onClick = { onOpenLesson(t) },
                                    colors = CardDefaults.cardColors(
                                        containerColor = when {
                                            isToday -> MaterialTheme.colorScheme.primaryContainer
                                            done -> MaterialTheme.colorScheme.surfaceVariant
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = if (done) "\u2713" else if (isToday) "\u2192" else "\u25CB",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer
                                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (t.icon.isNotBlank()) t.icon + "  " + t.title else t.title,
                                            modifier = Modifier.weight(1f),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (done || isToday) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isToday) MaterialTheme.colorScheme.onPrimaryContainer
                                                    else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (isToday) {
                                            Text(
                                                text = "Start",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        } else if (!done) {
                                            current.boxOf[t.id].takeIf { it in 1 until ProgressStore.MASTERY_BOX }?.let { box ->
                                                Text(
                                                    text = "\uD83D\uDCE6 $box/${ProgressStore.MASTERY_BOX}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            val levelDone = GrammarCurriculum.levelIsMastered(level, current.masteredTopicIds)
                            when {
                                level.ordinal < current.level.ordinal -> {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(text = "\uD83C\uDFC5", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                text = "Level ${level.code} passed",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                                level.ordinal == current.level.ordinal && levelDone -> {
                                    Card(
                                        onClick = {
                                            current.level.next?.let {
                                                onStartLevelUp(QuestionBank.levelUpQuestions(it))
                                            }
                                        },
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(text = "\uD83C\uDF93", style = MaterialTheme.typography.titleMedium)
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Level ${level.code} is complete!",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                                )
                                                Text(
                                                    text = "Take the short test and move up" +
                                                        (current.level.next?.let { " to ${it.code}" } ?: ""),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                                )
                                            }
                                            Text(
                                                text = "\u203A",
                                                style = MaterialTheme.typography.headlineSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                        }
                                    }
                                }
                                level.ordinal > current.level.ordinal -> {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Text(text = "\uD83C\uDFAF", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                text = "Level ${level.code} ahead",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                            }
                        }
                    }
                }

                // ---------------- PRACTICE ----------------
                2 -> {
                    Text(
                        text = "Practice hub",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Keep what you learned. One small round a day is enough.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val digest = remember(refresh) { ProgressStore.weekDigest(context) }
                    if (digest.answered > 0) {
                        val acc = digest.correct * 100 / digest.answered
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "\uD83D\uDCC5 This week",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = "${digest.answered} answers \u00b7 ${digest.correct} right \u00b7 " +
                                        "$acc% accuracy \u00b7 active ${digest.daysActive} of 7 days \u00b7 " +
                                        "${digest.topicsTouched} lessons touched",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = if (acc >= 80) "Strong week \u2014 the spaced reviews are doing their job."
                                    else if (digest.daysActive >= 4) "Little and often \u2014 exactly how grammar sticks."
                                    else "One more small day this week would make it seven of seven.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                    if (current.dueReviewTopics.isNotEmpty()) {
                        ActionCard(
                            icon = "\uD83D\uDD01",
                            title = "Reviews \u2014 ${current.dueReviewTopics.size} due",
                            subtitle = "Past lessons came back. Pass them and they stay yours.",
                            highlight = true,
                            onClick = { onStartReview(current.dueReviewTopics) }
                        )
                    }
                    if (learnedIds.isNotEmpty()) {
                        ActionCard(
                            icon = "\u26A1",
                            title = if (current.quickRecallDone)
                                "Quick recall \u2014 done today \u2713"
                            else
                                "Quick recall \u2014 1 minute",
                            subtitle = "Five mixed questions from what you learned. Keeps the streak.",
                            highlight = false,
                            onClick = { onQuickRecall() }
                        )
                    }
                    ActionCard(
                        icon = "\uD83C\uDFB2",
                        title = "Mixed quiz",
                        subtitle = "Ten random questions from the whole course \u2014 how much sticks today?",
                        highlight = false,
                        onClick = { onMixedQuiz() }
                    )
                    Text(
                        "\uD83C\uDFAF IELTS grammar \u2014 exam-condition tests",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    val ieltsEstimate = remember(refresh) { IeltsStore.examEstimate(context) }
                    if (ieltsEstimate != null) {
                        Text(
                            "Exam-day estimate: ${ieltsEstimate.first} (best scores average ${ieltsEstimate.second}%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    val ieltsLoop = remember(refresh) {
                        val last = IeltsStore.history(context).lastOrNull()
                        if (last == null) null else last.testId to last.missedTopicIds.distinct()
                    }
                    if (ieltsLoop != null) {
                        val openMisses = ieltsLoop.second.filter { (current.boxOf[it] ?: 0) < 2 }
                        val loopTestTitle = IeltsBank.byId(ieltsLoop.first)?.title ?: "your test"
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Text("\uD83D\uDD01 The IELTS loop", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                if (openMisses.isNotEmpty()) {
                                    Text(
                                        "You missed ${openMisses.size} rule(s) in $loopTestTitle. Study each lesson \u2014 the reviews are already scheduled \u2014 then retake and watch the band move. Studied: ${ieltsLoop.second.size - openMisses.size} of ${ieltsLoop.second.size}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                    ProgressStore.findTopicById(openMisses.first())?.let { t ->
                                        TextButton(onClick = { onOpenLesson(t) }) {
                                            Text("\uD83D\uDCD6 Study the next rule: " + t.title)
                                        }
                                    }
                                } else {
                                    Text(
                                        "Loop closed \u2014 every rule from your last test survived a review. Retake now; the band should move.",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                    Button(onClick = { onStartIelts(ieltsLoop.first) }) {
                                        Text("Close the loop \u2014 retake")
                                    }
                                }
                            }
                        }
                    }
                    IeltsBank.tests.forEach { t ->
                        val attempts = remember(refresh, t.id) { IeltsStore.attempts(context, t.id) }
                        val best = remember(refresh, t.id) { IeltsStore.bestPct(context, t.id) }
                        val subtitle = if (attempts == 0) t.description
                            else "Best $best% over $attempts attempt(s) \u2014 " + t.description
                        ActionCard(
                            icon = "\uD83C\uDFAF",
                            title = t.title,
                            subtitle = subtitle,
                            highlight = false,
                            onClick = { onStartIelts(t.id) }
                        )
                    }
                    Text(
                        "\uD83D\uDD24 Word pairs \u2014 the 7-step routine",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    WordPairBank.routines.forEach { r ->
                        val pairMisses = remember(refresh, r.id) { PairStore.lastMisses(context, r.id) }
                        val pairSubtitle = when (pairMisses) {
                            null -> r.tagline
                            0 -> "Mastered \u00b7 clean 7-step run \u2014 " + r.tagline
                            else -> "Done with $pairMisses miss(es) \u2014 run it again to lock it in."
                        }
                        ActionCard(
                            icon = "\uD83D\uDD24",
                            title = r.title,
                            subtitle = pairSubtitle,
                            highlight = false,
                            onClick = { onStartPair(r.id) }
                        )
                    }
                    if (current.placementDone) {
                        val daysSince = remember(refresh) { ProgressStore.daysSincePlacement(context) }
                        if (daysSince == null || daysSince >= 14) {
                            ActionCard(
                                icon = "\uD83D\uDCC8",
                                title = "Level check \u2014 see how far you've come",
                                subtitle = if (daysSince == null)
                                    "Your placement is aging \u2014 a fresh adaptive test measures what moved."
                                else
                                    "It has been $daysSince days since your last test. Two weeks of lessons deserve a measure.",
                                highlight = false,
                                onClick = { onStartPlacement() }
                            )
                        }
                    }
                    ActionCard(
                        icon = "\uD83D\uDCC4",
                        title = "Paragraph check \u2014 find the mistakes",
                        subtitle = "One short text with planted slips \u2014 you fix each sentence, the way real writing feels.",
                        highlight = false,
                        onClick = { onStartParagraph() }
                    )
                    ActionCard(
                        icon = "\uD83E\uDD16",
                        title = "AI Coach \u2014 teach me from my mistakes",
                        subtitle = "The AI reads your real mistakes, pulls the rule behind each one, and teaches it back to you \u2014 then builds what to practice next.",
                        highlight = true,
                        onClick = { onCoach() }
                    )
                    val mistakePatterns = remember(refresh) {
                        ProgressStore.recentMistakes(context)
                            .mapNotNull { line -> line.split("|").getOrNull(0) }
                            .groupingBy { it }
                            .eachCount()
                            .entries
                            .sortedByDescending { it.value }
                            .take(3)
                    }
                    if (mistakePatterns.isNotEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "\uD83D\uDD01 Your recurring mistakes",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "The app noticed these lessons keep catching you. Open the lesson once and close the gap for good.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                mistakePatterns.forEach { (id, count) ->
                                    ProgressStore.findTopicById(id)?.let { t ->
                                        TextButton(onClick = { onOpenLesson(t) }) {
                                            Text(
                                                text = "\u2022 " + t.title + " \u2014 " + count +
                                                    if (count == 1) " miss" else " misses",
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (weakTopics.isNotEmpty()) {
                        var showWeak by remember { mutableStateOf(false) }
                        Card(
                            onClick = { showWeak = !showWeak },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "\u26A0\uFE0F Weak spots \u2014 ${weakTopics.size}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = "Topics you slipped on. Practice one until it feels easy.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                if (showWeak) {
                                    weakTopics.forEach { weak ->
                                        TextButton(onClick = { onExtraPractice(weak) }) {
                                            Text(
                                                text = "\u2022 ${weak.title}",
                                                color = MaterialTheme.colorScheme.onErrorContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    var showMistakes by remember { mutableStateOf(false) }
                    Card(
                        onClick = { showMistakes = !showMistakes },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "\uD83D\uDEAB Mistake clinic \u2014 ${MistakeBank.cards.size} classics",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = "The mistakes almost everyone makes. Read them once a week.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            if (showMistakes) {
                                MistakeBank.cards.forEach { card ->
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "\u2718 " + card.wrong,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Text(
                                            text = "\u2714 " + card.right,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        Text(
                                            text = card.why,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        ProgressStore.findTopicById(card.topicId)?.let { t ->
                                            TextButton(onClick = { onExtraPractice(t) }) {
                                                Text(
                                                    text = "Practice: " + t.title,
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // ---------------- MORE ----------------
                else -> {
                    Text(
                        text = "Your progress",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    val stats = remember(refresh) { ProgressStore.studyStats(context) }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Your last 30 days",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (stats.answered == 0) {
                                Text(
                                    text = "Answer questions and your mistake patterns appear here \u2014 which grammar families slip and how often.",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            } else {
                                val pct = stats.correct * 100 / stats.answered.coerceAtLeast(1)
                                Text(
                                    text = "${stats.answered} answers checked \u00b7 $pct% right on first try",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (stats.topFamilies.isNotEmpty()) {
                                    Text(
                                        text = "Where you slip most:",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    stats.topFamilies.forEach { (family, n) ->
                                        Text(
                                            text = "\u2022 $family \u2014 $n slips",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Text(
                                        text = "Topics you slip on now come back tomorrow, not in a week \u2014 until they stick.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = "No repeated slips in the last 30 days \u2014 weak topics stay in the review rotation anyway.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                    ActionCard(
                        icon = "\uD83D\uDCDD",
                        title = "Essay coach",
                        subtitle = "Write a short essay \u2014 the AI gives honest feedback.",
                        highlight = false,
                        onClick = { onOpenEssay() }
                    )
                    ActionCard(
                        icon = "\uD83D\uDCD8",
                        title = "Verb of the day",
                        subtitle = "The verb that rotates on your home-screen widget.",
                        highlight = false,
                        onClick = { onOpenVerbSettings() }
                    )
                    AiTeacherCard(refresh = refresh)

                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    var showLangPicker by remember { mutableStateOf(false) }
                    var backupMsg by remember { mutableStateOf("") }
                    val backupScope = rememberCoroutineScope()
                    val backupLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.CreateDocument("application/json")
                    ) { uri ->
                        if (uri != null) {
                            backupScope.launch(Dispatchers.IO) {
                                val ok = runCatching {
                                    context.contentResolver.openOutputStream(uri)?.use {
                                        it.write(ProgressStore.exportJson(context).toByteArray(Charsets.UTF_8))
                                    } != null
                                }.getOrDefault(false)
                                kotlinx.coroutines.withContext(Dispatchers.Main) {
                                    backupMsg = if (ok)
                                        "Saved. Keep that file somewhere safe \u2014 restoring it brings back your whole journey."
                                    else "Could not save the file."
                                }
                            }
                        }
                    }
                    val restoreLauncher = rememberLauncherForActivityResult(
                        ActivityResultContracts.OpenDocument()
                    ) { uri ->
                        if (uri != null) {
                            backupScope.launch(Dispatchers.IO) {
                                val ok = runCatching {
                                    val text = context.contentResolver.openInputStream(uri)
                                        ?.bufferedReader()?.use { it.readText() }
                                    if (text != null) ProgressStore.importJson(context, text) else false
                                }.getOrDefault(false)
                                kotlinx.coroutines.withContext(Dispatchers.Main) {
                                    backupMsg = if (ok) {
                                        state = ProgressStore.readState(context)
                                        "Restored \u2014 your streak, level, and lessons are back."
                                    } else "That file could not be read as a Grammar Daily backup."
                                }
                            }
                        }
                    }
                    val translateLang = remember { mutableStateOf(ProgressStore.translateLang(context)) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Translate exercises",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = { showLangPicker = true }) {
                            Text(
                                text = translateLang.value?.let { TranslateBank.languageName(it) } ?: "Off",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    if (showLangPicker) {
                        AlertDialog(
                            onDismissRequest = { showLangPicker = false },
                            confirmButton = {},
                            title = { Text("Translate from your language") },
                            text = {
                                Column {
                                    TextButton(onClick = {
                                        ProgressStore.setTranslateLang(context, null)
                                        translateLang.value = null
                                        showLangPicker = false
                                    }) { Text(if (translateLang.value == null) "Off \u2713" else "Off") }
                                    TranslateBank.languages.forEach { (code, name) ->
                                        TextButton(onClick = {
                                            ProgressStore.setTranslateLang(context, code)
                                            translateLang.value = code
                                            showLangPicker = false
                                        }) {
                                            Text(if (translateLang.value == code) "$name \u2713" else name)
                                        }
                                    }
                                }
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Text size",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                            listOf(1f to "A", 1.25f to "A+", 1.5f to "A++").forEach { (value, label) ->
                                TextButton(onClick = { onTextScale(value) }) {
                                    Text(
                                        text = if (textScale == value) label + " \u2713" else label,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Theme",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                            listOf(0 to "Auto", 1 to "Light", 2 to "Dark").forEach { (value, label) ->
                                TextButton(onClick = { onThemeMode(value) }) {
                                    Text(
                                        text = if (themeMode == value) label + " \u2713" else label,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    TextButton(onClick = onStartPlacement, modifier = Modifier.fillMaxWidth()) {
                        Text("Retake the level test")
                    }
                    Text(
                        text = "Backup \u2014 never lose your streak again",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Save one small file with your streak, level, and lessons. After reinstalling the app, restore it and everything is back.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = { backupLauncher.launch("grammar-daily-backup.json") },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("\u2b06 Save my progress to a file") }
                    OutlinedButton(
                        onClick = {
                            restoreLauncher.launch(
                                arrayOf("application/json", "text/plain", "application/octet-stream")
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("\u2b07 Restore from a file") }
                    if (backupMsg.isNotBlank()) {
                        Text(
                            text = backupMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, icon: String, value: String, label: String) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = icon, style = MaterialTheme.typography.titleMedium)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun CoachScreen(
    onExit: () -> Unit,
    onStartPlan: (List<Exercise>) -> Unit
) {
    val context = LocalContext.current
    var plan by remember { mutableStateOf<CoachPlan?>(null) }
    var loading by remember { mutableStateOf(true) }
    val mistakes = remember { ProgressStore.recentMistakes(context).take(3) }

    LaunchedEffect(Unit) {
        plan = withContext(Dispatchers.IO) { coachPlanBlocking(context) }
        loading = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onExit) { Text("\u2190 Back") }
        Text(
            text = "\uD83E\uDD16 AI Coach",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "The AI reads the mistakes you made in tests and practice, then builds your personal plan.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (mistakes.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Your last mistakes",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    mistakes.forEach { m ->
                        val p = m.split("|")
                        Text(
                            text = "\u2022 " + p.getOrElse(2) { "" },
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "You wrote: " + p.getOrElse(3) { "" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = "Right: " + p.getOrElse(4) { "" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        } else {
            Text(
                text = "No mistakes recorded yet \u2014 finish a lesson or a quiz and come back.",
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Your plan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                if (loading) {
                    Text(
                        text = "\uD83E\uDDE0 The AI is reading your mistakes\u2026",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                } else {
                    val p = plan
                    if (p != null) {
                        Text(
                            text = p.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "Made by: " + when (p.source) {
                                "cloud" -> "your cloud AI"
                                "device" -> "the on-device AI"
                                else -> "offline plan (no AI available)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        val p = plan
        if (!loading && p != null) {
            val focusTitles = p.focus.mapNotNull { id -> ProgressStore.findTopicById(id)?.title }
            if (focusTitles.isNotEmpty()) {
                Text(
                    text = "Focus lessons:",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                focusTitles.forEach { t ->
                    Text(text = "\u2022 " + t, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Button(
                onClick = {
                    val exs = p.focus.flatMap { id -> ExerciseEngine.practiceSet(id).take(3) }
                    if (exs.isNotEmpty()) onStartPlan(exs)
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Practice my plan") }
        }
    }
}

@Composable
private fun ActionCard(
    icon: String,
    title: String,
    subtitle: String,
    highlight: Boolean,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = icon, style = MaterialTheme.typography.headlineSmall)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = "\u203A",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (highlight) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun LessonScreen(
    topic: Topic,
    onExit: () -> Unit,
    onStartPractice: (Topic) -> Unit
) {
    val discovery = topic.discovery
    val quickTry = remember(topic.id) { ExerciseEngine.typePool(topic.id).firstOrNull() }
    var discoveryAnswered by remember(topic.id) { mutableStateOf(false) }
    var discoveryCorrect by remember(topic.id) { mutableStateOf(false) }
    var picked by remember(topic.id) { mutableStateOf(-1) }
    val discoveryOptions = remember(topic.id) { discovery?.options?.shuffled().orEmpty() }
    val discoveryCorrectIdx = remember(topic.id) {
        discovery?.let { d -> discoveryOptions.indexOf(d.options[d.correctIndex]) } ?: -1
    }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onExit) { Text("\u2190 Back") }
        Text(
            text = if (topic.icon.isNotBlank()) topic.icon + "  " + topic.title else topic.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        if (discovery != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Step 1 \u2014 Notice",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    discovery.examples.forEach { example ->
                        Text(text = "\u2022 $example", style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = discovery.question,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold
                    )
                    discoveryOptions.forEachIndexed { index, option ->
                        OutlinedButton(
                            onClick = {
                                picked = index
                                discoveryAnswered = true
                                discoveryCorrect = index == discoveryCorrectIdx
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(option)
                        }
                    }
                    if (discoveryAnswered) {
                        Text(
                            text = if (discoveryCorrect) {
                                "\u2705 Exactly! " + discovery.explanation
                            } else {
                                "\u274C Not quite. " + discovery.explanation + " Try again."
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        val rule = remember(topic.id) { Rules.forTopic(topic.id) }
        val ruleUnlocked = discovery == null || discoveryCorrect
        if (ruleUnlocked) {
            if (discovery != null) {
                Text(
                    text = "Now the rule",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            if (rule != null) {
                if (rule.timeline.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = rule.timeline,
                            modifier = Modifier.padding(14.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Pattern",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = rule.pattern,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (rule.short.isNotBlank()) {
                            Text(text = rule.short, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
                // The rule in the learner's own language \u2014 the English examples
                // and exercises then do the real teaching.
                ArabicRules.byTopic[topic.id]?.let { ar ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "\uD83C\uDDF8\uD83C\uDDE6 \u0627\u0644\u0642\u0627\u0639\u062f\u0629 \u0628\u0627\u0644\u0639\u0631\u0628\u064a",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = ar,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                TextButton(onClick = {
                    Audio.init(context)
                    Audio.speak(rule.pattern + ". " + topic.examples.joinToString(". "))
                }) { Text("\uD83D\uDD0A Hear this pattern") }
                quickTry?.let { ex ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Try it now \u2014 no pressure",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            ExerciseItem(
                                exercise = ex,
                                showHint = true,
                                onAnswered = { correct, _ ->
                                    ProgressStore.recordAnswers(
                                        context,
                                        listOf(ExerciseResult(ex.topicId, ex.kind, correct))
                                    )
                                },
                                onNext = null,
                                nextLabel = ""
                            )
                        }
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Look \u2014 the changing word is colored",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (rule.examples.isNotEmpty()) {
                            rule.examples.forEach { example ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    HighlightedText(
                                        text = "\u2022 $example",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { Audio.speak(example.replace("**", "")) }) {
                                        Text("\uD83D\uDD0A")
                                    }
                                }
                            }
                        } else {
                            topic.examples.forEach { example ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    HighlightedText(
                                        text = "\u2022 $example",
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { Audio.speak(example) }) {
                                        Text("\uD83D\uDD0A")
                                    }
                                }
                            }
                        }
                    }
                }
                if (rule.diagram.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "\uD83D\uDDC2 How the rule works",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            rule.diagram.split("\n").forEach { line ->
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
                ReadingBank.forTopic(topic.id)?.let { reading ->
                    var picked by remember(topic.id) { mutableStateOf<Int?>(null) }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "\uD83D\uDCD6 See it in the wild \u2014 ${reading.title}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            reading.story.forEach { line ->
                                Text(text = line, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(
                                text = reading.question,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            reading.options.forEachIndexed { idx, opt ->
                                val isRight = idx == reading.correctIndex
                                val isPicked = picked == idx
                                val bg = when {
                                    picked == null -> MaterialTheme.colorScheme.surface
                                    isRight -> MaterialTheme.colorScheme.secondaryContainer
                                    isPicked -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                TextButton(
                                    onClick = { if (picked == null) picked = idx },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.textButtonColors(containerColor = bg)
                                ) {
                                    Text(
                                        text = opt,
                                        color = when {
                                            isRight && picked != null -> MaterialTheme.colorScheme.onSecondaryContainer
                                            isPicked -> MaterialTheme.colorScheme.onErrorContainer
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                            if (picked != null) {
                                Text(text = reading.why, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                if (rule.wrong.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "\u2718 ${rule.wrong}",
                                color = Color(0xFFB3261E),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "\u2714 ${rule.right}",
                                color = Color(0xFF2E7D32),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = rule.why,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                ChunkBank.byTopic[topic.id]?.takeIf { it.isNotEmpty() }?.let { chunks ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "\uD83D\uDCA1 Say these as one block",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            chunks.forEach { chunk ->
                                Text(text = chunk, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            } else {
                Text(text = topic.explanation, style = MaterialTheme.typography.bodyLarge)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "Examples",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        topic.examples.forEach { example ->
                            Text(text = "\u2022 $example", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "\ud83d\udca1 Remember",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = topic.tip, style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            Text(
                text = "Look at the sentences above and answer the noticing question \u2014 the rule unlocks once you spot the pattern yourself.",
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (ruleUnlocked) {
            val tryExercise = remember(topic.id) { ExerciseEngine.tryExercise(topic.id, skipFirst = true) }
            var tryDone by remember(topic.id) { mutableStateOf(tryExercise == null) }
            if (tryExercise != null && !tryDone) {
                Text(
                    text = "Try it — one easy question",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                ExerciseItem(
                    exercise = tryExercise,
                    showHint = true,
                    onAnswered = { _, _ -> },
                    onNext = { tryDone = true },
                    nextLabel = "Next \u2192 practice"
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            if (tryDone) {
                Text(
                    text = "Time needed: about 4 minutes. After today, a one-question review waits for you tomorrow, then in 3, 7 and 14 days \u2014 pass them all and the lesson is truly yours.",
                    style = MaterialTheme.typography.bodySmall
                )
                Button(onClick = { onStartPractice(topic) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Practice this lesson \u2014 a short set of questions")
                }
            }
        }
    }
}

@Composable
fun HighlightedText(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    val parts = text.split("**")
    Text(
        modifier = modifier,
        text = buildAnnotatedString {
            parts.forEachIndexed { i, part ->
                if (i % 2 == 1) {
                    withStyle(
                        SpanStyle(
                            fontWeight = FontWeight.Bold,
                            textDecoration = TextDecoration.Underline,
                            color = MaterialTheme.colorScheme.primary
                        )
                    ) { append(part) }
                } else {
                    append(part)
                }
            }
        },
        style = style
    )
}

private data class QuizUiState(
    val index: Int = 0,
    val selected: Int? = null,
    val correctCount: Int = 0,
    val finished: Boolean = false
)

@Composable
fun QuizScreen(
    title: String,
    questions: List<QuizQuestion>,
    subtitle: String,
    passFraction: Double = 0.6,
    showHints: Boolean = false,
    onDone: (correct: Int, total: Int, answers: List<Boolean>) -> Unit,
    onExit: () -> Unit
) {
    var state by remember { mutableStateOf(QuizUiState()) }
    var hintShown by remember(state.index) { mutableStateOf(false) }
    val answers = remember(questions) { mutableStateOf(listOf<Boolean>()) }

    if (state.finished) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.3f))
            Text(
                text = "\u2705 ${state.correctCount} / ${questions.size}",
                style = MaterialTheme.typography.displaySmall
            )
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            val passed = questions.isNotEmpty() &&
                state.correctCount.toDouble() / questions.size >= passFraction
            Text(
                text = if (passed) "Passed \u2014 spaced reviews will keep it alive in your memory."
                else "Not passed yet \u2014 no problem. The wrong answers showed the rule; come back to it anytime.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = { onDone(state.correctCount, questions.size, answers.value) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Continue")
            }
            Spacer(modifier = Modifier.weight(1f))
        }
        return
    }

    val question = questions[state.index]
    val options = shuffledOptions(question)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            TextButton(onClick = onExit) { Text("Exit") }
        }
        LinearProgressIndicator(
            progress = { (state.index + 1).toFloat() / questions.size },
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Question ${state.index + 1} of ${questions.size} \u00b7 $subtitle",
            style = MaterialTheme.typography.bodySmall
        )
        Text(text = question.question, style = MaterialTheme.typography.titleLarge)

        if (showHints && question.hint.isNotBlank() && state.selected == null) {
            if (!hintShown) {
                TextButton(onClick = { hintShown = true }) { Text("\ud83d\udca1 Show hint") }
            } else {
                Text(
                    text = "\ud83d\udca1 ${question.hint}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }

        options.forEach { option ->
            val picked = state.selected != null &&
                (state.selected == option.originalIndex || option.isCorrect)
            val colors: CardColors = when {
                state.selected == null -> CardDefaults.cardColors()
                option.isCorrect -> CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
                picked -> CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
                else -> CardDefaults.cardColors()
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = colors,
                onClick = {
                    if (state.selected == null) {
                        state = state.copy(
                            selected = option.originalIndex,
                            correctCount = if (option.isCorrect) state.correctCount + 1 else state.correctCount
                        )
                        answers.value = answers.value + option.isCorrect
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

        if (state.selected != null) {
            if (state.selected != question.correctIndex) {
                question.optionNotes.getOrNull(state.selected ?: -1)?.takeIf { it.isNotBlank() }?.let { note ->
                    Text(
                        text = "\uD83D\uDD17 Why not that: " + note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Text(
                text = question.explanation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = {
                    if (state.index + 1 >= questions.size) {
                        state = state.copy(finished = true)
                    } else {
                        state = state.copy(index = state.index + 1, selected = null)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.index + 1 >= questions.size) "See my result" else "Next question")
            }
        }
    }
}

@Composable
fun ReviewScreen(
    topics: List<Topic>,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    var topicIndex by remember { mutableIntStateOf(0) }
    var attempt by remember { mutableIntStateOf(0) }
    var reTeach by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(topics.isEmpty()) }
    var boxMsg by remember(attempt) { mutableStateOf<String?>(null) }

    if (done) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.3f))
            Text("\ud83c\udf89 Reviews finished", style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Topics you missed were re-taught and will come back sooner. Passed topics move closer to mastery.",
                style = MaterialTheme.typography.bodyMedium
            )
            Button(onClick = onFinished, modifier = Modifier.fillMaxWidth()) { Text("Done") }
            Spacer(modifier = Modifier.weight(1f))
        }
        return
    }

    val topic = topics[topicIndex]
    val exercise = remember(topic.id, attempt) {
        ExerciseEngine.reviewExercise(topic.id, attempt)
    }

    if (exercise == null) {
        // No exercise can be built for this topic \u2014 skip it from an effect,
        // never by writing state during composition.
        LaunchedEffect(topicIndex, attempt) {
            val next = topicIndex + 1
            if (next >= topics.size) done = true else topicIndex = next
        }
        return
    }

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
            Text(
                "Review ${topicIndex + 1} of ${topics.size}: ${topic.title}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            TextButton(onClick = onFinished) { Text("Exit") }
        }

        if (reTeach) {
            val rule = Rules.forTopic(topic.id)
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Quick re-teach", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (rule != null) {
                        Text(text = rule.pattern, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        ArabicRules.byTopic[topic.id]?.let { ar ->
                            Text(text = ar, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(text = rule.right, color = Color(0xFF2E7D32), style = MaterialTheme.typography.bodyMedium)
                        if (rule.why.isNotBlank()) Text(text = rule.why, style = MaterialTheme.typography.bodySmall)
                    } else {
                        Text(text = topic.explanation, style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(text = topic.tip, style = MaterialTheme.typography.bodySmall)
                }
            }
            Button(
                onClick = {
                    attempt = attempt + 1
                    reTeach = false
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Got it \u2014 ask me a different one")
            }
        } else {
            ExerciseItem(
                exercise = exercise,
                showHint = true,
                onAnswered = { correct, given ->
                    ProgressStore.recordAnswers(
                        context,
                        listOf(
                            com.example.grammardaily.data.ExerciseResult(
                                topicId = topic.id,
                                kind = exercise.kind,
                                correct = correct,
                                given = given,
                                prompt = exercise.prompt,
                                rightAnswer = exercise.accepted.firstOrNull() ?: exercise.answer
                            )
                        )
                    )
                    if (!correct) {
                        ProgressStore.markReviewWrong(context, topic.id)
                        reTeach = true
                    } else {
                        // Variety-gated mastery: only a question different from the last
                        // correct one on this topic moves the box forward.
                        val (newBox, advanced) = ProgressStore.markReviewCorrect(
                            context,
                            topic.id,
                            exercise.sentence.ifBlank { exercise.answer.ifBlank { exercise.prompt } }
                        )
                        boxMsg = if (newBox >= ProgressStore.MASTERY_BOX) {
                            "\uD83C\uDFC5 Box " + ProgressStore.MASTERY_BOX + " of " + ProgressStore.MASTERY_BOX + " \u2014 this lesson is now yours"
                        } else if (advanced) {
                            "\uD83D\uDCE6 Box $newBox of ${ProgressStore.MASTERY_BOX} \u2014 next review is scheduled"
                        } else {
                            "\uD83D\uDCE6 Box $newBox of ${ProgressStore.MASTERY_BOX} \u2014 same question as last time; mastery needs a different one"
                        }
                        val next = topicIndex + 1
                        if (next >= topics.size) {
                            done = true
                        } else {
                            topicIndex = next
                        }
                    }
                },
                onNext = null,
                nextLabel = ""
            )
            boxMsg?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun ConnectAiDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var key by remember { mutableStateOf(CloudAi.apiKey(context)) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var useCustom by remember { mutableStateOf(false) }
    var customBase by remember { mutableStateOf(CloudAi.customBaseUrl(context)) }
    var customModel by remember { mutableStateOf(CloudAi.customModelName(context)) }
    val customReady = customBase.isNotBlank() && customModel.isNotBlank()
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text("Connect AI") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Paste a free API key \u2014 Kilo (kilo.ai), cheapllm.shop, Nvidia (build.nvidia.com), " +
                        "Groq or OpenRouter all give free keys. The key stays on your phone. " +
                        "You can change the provider later in the Practice tab.",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = key,
                    onValueChange = { key = it },
                    label = { Text("API key") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = { useCustom = !useCustom }) {
                    Text(
                        text = if (useCustom) "\u25BE Hide my own API (custom URL + model)"
                        else "\u25B8 Use any other AI \u2014 my own URL, model and key",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (useCustom) {
                    Text(
                        text = "Works with every OpenAI-compatible API. Paste the base URL (like https://my-api.com/v1) " +
                            "or the full endpoint link \u2014 the app finds the right address automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = customBase,
                        onValueChange = { customBase = it },
                        label = { Text("API base URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = customModel,
                        onValueChange = { customModel = it },
                        label = { Text("Model name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (status != null) {
                    Text(text = status!!, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !busy && key.isNotBlank() && (!useCustom || customReady),
                onClick = {
                    if (useCustom && customReady) {
                        CloudAi.setProvider(context, CloudAi.providers.size)
                        CloudAi.setCustomBaseUrl(context, customBase)
                        CloudAi.setCustomModelName(context, customModel)
                    }
                    CloudAi.setApiKey(context, key.trim())
                    CloudAi.setEnabled(context, true)
                    // The connection IS saved at this point \u2014 say so immediately, so a
                    // slow test can never make the dialog look stuck.
                    status = "Saved \u2014 cloud AI is ON (" + CloudAi.currentProvider(context).label +
                        "). Testing it now\u2026"
                    busy = true
                    scope.launch {
                        val reply = withTimeoutOrNull(25_000) {
                            withContext(Dispatchers.IO) {
                                CloudAi.testBlocking(context)
                            }
                        } ?: "The test timed out after 25 seconds \u2014 but your key IS saved and cloud AI is ON. " +
                            "Check the URL, the model name and the key, then press Save & test again."
                        busy = false
                        status = reply
                    }
                }
            ) { Text(if (busy) "Testing\u2026" else "Save & test") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(if (busy) "Close" else "Not now") }
        }
    )
}


@Composable
fun IeltsScreen(testId: String, onExit: () -> Unit, onOpenLesson: (Topic) -> Unit) {
    val context = LocalContext.current
    val test = remember(testId) { IeltsBank.byId(testId) }
    var retake by remember(testId) { mutableIntStateOf(0) }
    var idx by remember(testId, retake) { mutableIntStateOf(0) }
    var finished by remember(testId, retake) { mutableStateOf(false) }
    var recorded by remember(testId, retake) { mutableStateOf(false) }
    var prevBest by remember(testId, retake) { mutableStateOf<Int?>(null) }
    if (test == null) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            TextButton(onClick = onExit) { Text("\u2190 Back") }
            Text("This test is not available yet.", style = MaterialTheme.typography.bodyLarge)
        }
        return
    }
    val qs = test.questions
    var picks by remember(testId, retake) { mutableStateOf(List(qs.size) { -1 }) }
    LaunchedEffect(finished) {
        if (finished && !recorded) {
            recorded = true
            val results = qs.mapIndexed { i, q ->
                val chosen = picks.getOrNull(i) ?: -1
                ExerciseResult(
                    q.topicId, ExKind.MCQ, chosen == q.correctIndex,
                    q.options.getOrNull(chosen), q.question,
                    q.options.getOrNull(q.correctIndex).orEmpty()
                )
            }
            val missedTopics = qs.mapIndexed { i, q ->
                if (picks.getOrNull(i) != q.correctIndex) q.topicId else null
            }.filterNotNull().distinct()
            val correctNow = qs.indices.count { picks.getOrNull(it) == qs[it].correctIndex }
            val pctNow = correctNow * 100 / maxOf(qs.size, 1)
            prevBest = IeltsStore.bestPct(context, testId)
            withContext(Dispatchers.IO) {
                ProgressStore.recordAnswers(context, results)
                ProgressStore.recordStreakOnly(context)
                IeltsStore.recordResult(context, testId, pctNow, missedTopics)
            }
        }
    }
    val correctCount = qs.indices.count { picks.getOrNull(it) == qs[it].correctIndex }
    val pct = correctCount * 100 / maxOf(qs.size, 1)
    val band: String
    val bandNote: String
    when {
        pct >= 85 -> { band = "Band 8+"; bandNote = "Wide range, used flexibly and accurately. Errors are rare and minor \u2014 keep polishing style and complex noun phrases." }
        pct >= 75 -> { band = "Band 7"; bandNote = "Frequent complex structures, generally accurate. Polish precision: hedging, nominalization, clause attachment." }
        pct >= 65 -> { band = "Band 6"; bandNote = "A real mix of simple and complex. Errors exist but do not block meaning \u2014 review the lessons below." }
        pct >= 50 -> { band = "Band 5"; bandNote = "Simple sentences carry the load and errors are frequent. Work through the lessons below, then retake." }
        else -> { band = "Below Band 5"; bandNote = "Grammar foundations first. Open every lesson below, study the rule, then retake in a few days." }
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(test.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            TextButton(onClick = onExit) { Text("\u2190 Exit") }
        }
        Text(test.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        if (!finished) {
            Text(
                "Question ${idx + 1} of ${qs.size} \u2014 exam conditions: no feedback until the end.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            val q = qs[idx]
            Text(q.question, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            shuffledOptions(q).forEach { shown ->
                val selected = picks.getOrNull(idx) == shown.originalIndex
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable {
                        picks = picks.toMutableList().also { it[idx] = shown.originalIndex }
                    }
                ) {
                    Text(shown.text, modifier = Modifier.padding(14.dp), style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(Modifier.height(16.dp))
            Row {
                if (idx > 0) {
                    TextButton(onClick = { idx -= 1 }) { Text("\u2190 Previous") }
                }
                Spacer(Modifier.weight(1f))
                Button(onClick = { if (idx < qs.size - 1) idx += 1 else finished = true }) {
                    Text(if (idx < qs.size - 1) "Next \u2192" else "Finish \u2014 see my band")
                }
            }
            Text(
                "Unanswered questions count as wrong \u2014 just like the real exam.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        } else {
            Text("$correctCount / ${qs.size} \u00b7 $pct%", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("\ud83c\udfc6 $band \u2014 grammar accuracy", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(bandNote, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp))
            Text(
                "A real IELTS band also includes task achievement, coherence and vocabulary \u2014 this measures grammatical accuracy only.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                "Every miss below now sits in your review schedule \u2014 the app will bring the rule back.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
            if (prevBest != null) {
                if (pct > (prevBest ?: 0)) {
                    Text(
                        "\uD83D\uDCC8 Band up! Previous best: $prevBest% \u2192 now $pct%.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                } else {
                    Text(
                        "Previous best: $prevBest%. Close the loop, then retake \u2014 bands move with reps.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            } else {
                Text(
                    "First attempt on this test \u2014 this is your baseline.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            qs.forEachIndexed { i, q ->
                val chosen = picks.getOrNull(i) ?: -1
                val ok = chosen == q.correctIndex
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (ok) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text((if (ok) "\u2705 " else "\u274c ") + q.question, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        if (!ok) {
                            Text(
                                "You chose: " + (q.options.getOrNull(chosen) ?: "(no answer)"),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Text(
                                "Right: " + q.options.getOrNull(q.correctIndex).orEmpty(),
                                color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Text(q.explanation, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
                        ProgressStore.findTopicById(q.topicId)?.let { t ->
                            TextButton(onClick = { onOpenLesson(t) }) {
                                Text("\ud83d\udcd6 Open the lesson: " + t.title)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = { retake += 1 }, modifier = Modifier.fillMaxWidth()) {
                Text("Retake this test")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
