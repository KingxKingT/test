package com.example.grammardaily

import android.Manifest
import android.os.Build
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.grammardaily.data.AiJudge
import com.example.grammardaily.data.Placement
import com.example.grammardaily.data.ProgressStore
import com.example.grammardaily.data.TextScale
import com.example.grammardaily.data.ExerciseEngine
import com.example.grammardaily.data.QuestionBank
import com.example.grammardaily.notify.ReminderWorker
import com.example.grammardaily.notify.WidgetQuizWorker
import com.example.grammardaily.notify.VerbRotationWorker
import com.example.grammardaily.ui.AppScreen
import com.example.grammardaily.ui.CoachScreen
import com.example.grammardaily.ui.GrammarDailyTheme
import com.example.grammardaily.ui.HomeScreen
import com.example.grammardaily.ui.IeltsScreen
import com.example.grammardaily.ui.WordPairScreen
import com.example.grammardaily.ui.ExerciseRunner
import com.example.grammardaily.ui.LessonScreen
import com.example.grammardaily.ui.PlacementScreen
import com.example.grammardaily.ui.QuizScreen
import com.example.grammardaily.ui.ReviewScreen
import com.example.grammardaily.ui.VerbExerciseScreen
import com.example.grammardaily.ui.VerbSettingsScreen
import com.example.grammardaily.ui.EssayScreen
import com.example.grammardaily.widget.GrammarWidget
import androidx.glance.appwidget.updateAll

class MainActivity : ComponentActivity() {

    private val verbCardRequest = mutableStateOf(false)
    private val widgetPracticeRequest = mutableStateOf(false)
    private val themeModeState = mutableIntStateOf(-1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        verbCardRequest.value = intent?.getBooleanExtra("verb_card", false) == true
        widgetPracticeRequest.value = intent?.getBooleanExtra("widget_practice", false) == true
        setContent {
            val mode = themeModeState.intValue.let {
                if (it < 0) ProgressStore.themeMode(applicationContext) else it
            }
            GrammarDailyTheme(
                darkTheme = when (mode) {
                    1 -> false
                    2 -> true
                    else -> isSystemInDarkTheme()
                }
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppRoot(
                        verbCardRequest,
                        widgetPracticeRequest,
                        themeMode = mode,
                        onThemeMode = {
                            ProgressStore.setThemeMode(applicationContext, it)
                            themeModeState.intValue = it
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        verbCardRequest.value = intent.getBooleanExtra("verb_card", false)
        widgetPracticeRequest.value = intent.getBooleanExtra("widget_practice", false)
    }
}

@Composable
fun AppRoot(
    verbCardRequest: MutableState<Boolean>,
    widgetPracticeRequest: MutableState<Boolean>,
    themeMode: Int = 0,
    onThemeMode: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    var textScale by remember { mutableFloatStateOf(TextScale.get(context)) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        ReminderWorker.schedule(context.applicationContext)
        WidgetQuizWorker.schedule(context.applicationContext)
        VerbRotationWorker.schedule(context.applicationContext)
        AiJudge.warmUp(context.applicationContext)
    }

    var screen by remember { mutableStateOf<AppScreen>(AppScreen.Home) }
    var homeRefresh by remember { mutableIntStateOf(0) }

    LaunchedEffect(screen) {
        GrammarWidget().updateAll(context.applicationContext)
    }

    fun goHome() {
        screen = AppScreen.Home
        homeRefresh++
    }

    LaunchedEffect(verbCardRequest.value) {
        if (verbCardRequest.value) {
            screen = AppScreen.VerbExercise
            verbCardRequest.value = false
        }
    }

    // Tapping "Open practice" on the home-screen widget launches a full exercise
    // session chosen for the learner right now (review, lesson, weak spot, mixed).
    LaunchedEffect(widgetPracticeRequest.value) {
        if (widgetPracticeRequest.value) {
            val s = ProgressStore.readState(context)
            screen = AppScreen.Workout(
                ExerciseEngine.dailyWorkout(
                    dueTopicIds = s.dueReviewTopics.map { it.id },
                    todayTopicId = s.todayLessonTopicId,
                    weakTopicIds = s.weakTopicIds,
                    learnedTopicIds = s.activeBoxTopicIds.toList(),
                    masteredTopicIds = s.masteredTopicIds.toList()
                )
            )
            widgetPracticeRequest.value = false
        }
    }

    Scaffold { padding ->
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, density.fontScale * textScale)
        ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val current = screen) {
                is AppScreen.Home -> HomeScreen(
                    refresh = homeRefresh,
                    onStartPlacement = { screen = AppScreen.Placement },
                    onSkipTest = {
                        ProgressStore.markPlacement(com.example.grammardaily.data.Level.B1, context)
                        goHome()
                    },
                    onBeginner = {
                        ProgressStore.markPlacement(com.example.grammardaily.data.Level.A1, context)
                        goHome()
                    },
                    onOpenLesson = { topic -> screen = AppScreen.Lesson(topic) },
                    onStartLevelUp = { questions -> screen = AppScreen.LevelUpTest(questions) },
                    onExtraPractice = { topic ->
                        screen = AppScreen.TopicPractice(
                            topic = topic,
                            daily = false,
                            exercises = ExerciseEngine.practiceSet(topic.id, ProgressStore.translateLang(context)).shuffled()
                        )
                    },
                    onStartReview = { topics -> screen = AppScreen.Review(topics) },
                    onOpenVerbSettings = { screen = AppScreen.VerbSettings },
                    onOpenEssay = { screen = AppScreen.Essay },
                    onQuickRecall = {
                        val s = ProgressStore.readState(context)
                        screen = AppScreen.QuickRecall(
                            ExerciseEngine.quickRecallSet(
                                (s.activeBoxTopicIds + s.masteredTopicIds).toList(),
                                s.weakTopicIds
                            )
                        )
                    },
                    onMixedQuiz = {
                        screen = AppScreen.MixedQuiz(ExerciseEngine.mixedQuizSet())
                    },
                    onCoach = { screen = AppScreen.Coach },
                    onStartWorkout = { exs -> screen = AppScreen.Workout(exs) },
                    onStartParagraph = { screen = AppScreen.Paragraph(ExerciseEngine.paragraphDrill()) },
                    onStartIelts = { id -> screen = AppScreen.Ielts(id) },
                    onStartPair = { id -> screen = AppScreen.PairRoutine(id) },
                    textScale = textScale,
                    themeMode = themeMode,
                    onThemeMode = onThemeMode,
                    onTextScale = { v ->
                        textScale = v
                        TextScale.set(context, v)
                    }
                )

                is AppScreen.Placement -> PlacementScreen(
                    onFinished = { res ->
                        ProgressStore.markPlacement(res.level, context)
                        goHome()
                    },
                    onExit = { goHome() }
                )

                is AppScreen.Lesson -> LessonScreen(
                    topic = current.topic,
                    onExit = { goHome() },
                    onStartPractice = { topic ->
                        screen = AppScreen.TopicPractice(
                            topic = topic,
                            daily = true,
                            exercises = ExerciseEngine.practiceSet(topic.id, ProgressStore.translateLang(context))
                        )
                    }
                )

                is AppScreen.TopicPractice -> ExerciseRunner(
                    title = current.topic.title,
                    subtitle = if (current.daily)
                        "Practice on the rule you just learned \u2014 Laya grades your writing fairly, and mistakes just mean more teaching."
                    else
                        "Extra practice \u2014 hints help you learn; nothing is at stake.",
                    exercises = current.exercises,
                    passFraction = 0.0,
                    showHints = true,
                    passMessage = "Good work \u2014 spaced reviews are scheduled so this rule stays in your memory.",
                    failMessage = "Good work \u2014 every mistake you made is now a scheduled review, and the rule will be taught again.",
                    onDone = { results, _, _ ->
                        ProgressStore.recordAnswers(context, results)
                        if (current.daily) {
                            ProgressStore.recordLesson(context, current.topic.id)
                        } else {
                            ProgressStore.recordStreakOnly(context)
                        }
                        goHome()
                    },
                    onExit = { goHome() },
                    onOpenLessonTopic = { topic -> screen = AppScreen.Lesson(topic) },
                    onCoachMisses = { screen = AppScreen.Coach },
                    nextUpNote = if (current.daily)
                        "\uD83D\uDCE6 After today, this lesson comes back tomorrow for its first review \u2014 pass it and it stays yours."
                    else null
                )

                is AppScreen.LevelUpTest -> QuizScreen(
                    title = "Level-up test",
                    questions = current.questions,
                    subtitle = "Hard questions \u2014 you need 6 of 8 to move up.",
                    passFraction = LEVEL_UP_PASS_FRACTION,
                    showHints = false,
                    onDone = { _, _, answers ->
                        if (answers.count { it } >= LEVEL_UP_MIN_CORRECT) {
                            ProgressStore.levelUp(context)
                        }
                        goHome()
                    },
                    onExit = { goHome() }
                )

                is AppScreen.Review -> ReviewScreen(
                    topics = current.topics,
                    onFinished = { goHome() }
                )

                is AppScreen.QuickRecall -> ExerciseRunner(
                    title = "Quick recall",
                    subtitle = "Five small questions from lessons you already learned \u2014 one minute is enough.",
                    exercises = current.exercises,
                    passFraction = 0.0,
                    showHints = true,
                    passMessage = "Memory locks in with little and often. Same time tomorrow?",
                    failMessage = "Every miss is now scheduled to come back \u2014 misses are how memory grows.",
                    onDone = { results, _, _ ->
                        ProgressStore.recordQuickRecall(context, results)
                        goHome()
                    },
                    onExit = { goHome() },
                    onOpenLessonTopic = { topic -> screen = AppScreen.Lesson(topic) },
                    onCoachMisses = { screen = AppScreen.Coach }
                )

                is AppScreen.MixedQuiz -> ExerciseRunner(
                    title = "Mixed quiz",
                    subtitle = "Ten questions from the whole course \u2014 how much sticks today?",
                    exercises = current.exercises,
                    passFraction = 0.0,
                    showHints = true,
                    passMessage = "Strong general grammar \u2014 keep the daily lessons going.",
                    failMessage = "Every miss was noted \u2014 your reviews and weak spots will teach it again.",
                    onDone = { results, _, _ ->
                        ProgressStore.recordAnswers(context, results)
                        ProgressStore.recordStreakOnly(context)
                        goHome()
                    },
                    onExit = { goHome() },
                    onOpenLessonTopic = { topic -> screen = AppScreen.Lesson(topic) },
                    onCoachMisses = { screen = AppScreen.Coach }
                )

                AppScreen.Coach -> CoachScreen(
                    onExit = { goHome() },
                    onStartPlan = { exs -> screen = AppScreen.CoachPractice(exs) }
                )

                is AppScreen.CoachPractice -> ExerciseRunner(
                    title = "Your AI plan",
                    subtitle = "Exercises the AI picked from your own mistakes.",
                    exercises = current.exercises,
                    passFraction = 0.0,
                    showHints = true,
                    passMessage = "Plan done \u2014 the AI will build you a fresh one next time.",
                    failMessage = "Every miss was recorded \u2014 your next AI plan will teach it again.",
                    onDone = { results, _, _ ->
                        ProgressStore.recordAnswers(context, results)
                        ProgressStore.recordStreakOnly(context)
                        goHome()
                    },
                    onExit = { goHome() },
                    onOpenLessonTopic = { topic -> screen = AppScreen.Lesson(topic) },
                    onCoachMisses = { screen = AppScreen.Coach }
                )

                is AppScreen.Workout -> ExerciseRunner(
                    title = "Today's workout",
                    subtitle = "Chosen for you \u2014 review, today's lesson, weak spot, mixed.",
                    exercises = current.exercises,
                    passFraction = 0.0,
                    showHints = true,
                    passMessage = "Workout done \u2014 the whole habit in five minutes. Same time tomorrow?",
                    failMessage = "Every miss is scheduled to come back \u2014 misses are how memory grows.",
                    onDone = { results, _, _ ->
                        ProgressStore.recordAnswers(context, results)
                        ProgressStore.recordStreakOnly(context)
                        goHome()
                    },
                    onExit = { goHome() },
                    onOpenLessonTopic = { topic -> screen = AppScreen.Lesson(topic) },
                    onCoachMisses = { screen = AppScreen.Coach }
                )

                is AppScreen.Paragraph -> ExerciseRunner(
                    title = "Paragraph check",
                    subtitle = "One short text, one mistake per sentence \u2014 fix them all.",
                    exercises = current.exercises,
                    passFraction = 0.0,
                    showHints = true,
                    passMessage = "Clean paragraph \u2014 that is real proof the rules are yours.",
                    failMessage = "Every fix you missed is scheduled to come back \u2014 that is how the gaps close.",
                    onDone = { results, _, _ ->
                        ProgressStore.recordAnswers(context, results)
                        ProgressStore.recordStreakOnly(context)
                        goHome()
                    },
                    onExit = { goHome() },
                    onOpenLessonTopic = { topic -> screen = AppScreen.Lesson(topic) },
                    onCoachMisses = { screen = AppScreen.Coach }
                )

                is AppScreen.Ielts -> IeltsScreen(
                    testId = current.testId,
                    onExit = { goHome() },
                    onOpenLesson = { topic -> screen = AppScreen.Lesson(topic) }
                )

                is AppScreen.PairRoutine -> WordPairScreen(
                    pairId = current.pairId,
                    onExit = { goHome() },
                    onOpenLesson = { topic -> screen = AppScreen.Lesson(topic) }
                )

                AppScreen.VerbSettings -> VerbSettingsScreen(
                    onExit = { goHome() }
                )

                AppScreen.Essay -> EssayScreen(
                    onExit = { screen = AppScreen.Home }
                )
                AppScreen.VerbExercise -> VerbExerciseScreen(
                    onDone = { goHome() },
                    onExit = { goHome() }
                )
            }
        }
        }
    }
}

private const val LEVEL_UP_MIN_CORRECT = 6
private const val LEVEL_UP_PASS_FRACTION = 6.0 / 8
