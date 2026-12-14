package com.example.grammardaily.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grammardaily.data.ArabicRules
import com.example.grammardaily.data.ChunkBank
import com.example.grammardaily.data.ExerciseEngine
import com.example.grammardaily.data.ExerciseResult
import com.example.grammardaily.data.ProgressStore
import com.example.grammardaily.data.ReadingBank
import com.example.grammardaily.data.Rules
import com.example.grammardaily.data.Topic

/**
 * Build 44.0 — the teaching rebuild.
 *
 * The old lesson screen stacked up to 12 cards on one endless scroll.
 * This screen teaches the way people actually learn on a phone:
 * ONE idea per screen, big type, one clear Next button, progress on top.
 *
 * Steps: Notice -> The rule -> Arabic -> Examples -> Read -> Try -> Ready.
 * Steps with no content for the topic are skipped automatically.
 */
@Composable
fun LessonFlowScreen(
    topic: Topic,
    onExit: () -> Unit,
    onStartPractice: (Topic) -> Unit
) {
    val discovery = topic.discovery
    val context = LocalContext.current
    val rule = remember(topic.id) { Rules.forTopic(topic.id) }
    val arabic = ArabicRules.byTopic[topic.id] ?: ""
    val reading = remember(topic.id) { ReadingBank.forTopic(topic.id) }
    val chunks = remember(topic.id) { ChunkBank.byTopic[topic.id].orEmpty() }
    val tryExercise = remember(topic.id) { ExerciseEngine.tryExercise(topic.id, skipFirst = true) }

    // 0 notice, 1 rule, 2 arabic, 3 examples, 4 reading, 5 try, 6 ready
    val steps = buildList {
        add(0)
        if (rule != null) add(1)
        if (arabic.isNotBlank()) add(2)
        add(3)
        if (reading != null) add(4)
        if (tryExercise != null) add(5)
        add(6)
    }

    var step by remember(topic.id) { mutableStateOf(0) }
    var ruleUnlocked by remember(topic.id) { mutableStateOf(discovery == null) }

    // Notice-step state
    var picked by remember(topic.id) { mutableStateOf(-1) }
    val noticeOptions = remember(topic.id) { discovery?.options?.shuffled().orEmpty() }
    val noticeCorrectIdx = remember(topic.id) {
        discovery?.let { d -> noticeOptions.indexOf(d.options[d.correctIndex]) } ?: -1
    }

    // Reading-step state
    var readPicked by remember(topic.id) { mutableStateOf<Int?>(null) }

    val current = steps[step]
    val stepTitle = when (current) {
        0 -> "See it \u00b7 \u0627\u0646\u0638\u0631"
        1 -> "The rule \u00b7 \u0627\u0644\u0642\u0627\u0639\u062f\u0629"
        2 -> "In Arabic \u00b7 \u0628\u0627\u0644\u0639\u0631\u0628\u064a"
        3 -> "Examples \u00b7 \u0623\u0645\u062b\u0644\u0629"
        4 -> "Read \u00b7 \u0627\u0642\u0631\u0623"
        5 -> "Try it \u00b7 \u062c\u0631\u0628"
        else -> "Ready \u00b7 \u062c\u0627\u0647\u0632"
    }
    val nextEnabled = current != 0 || ruleUnlocked

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        // ── Top: exit, progress, step counter ──────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onExit) { Text("\u2190 Exit") }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${step + 1} / ${steps.size}  \u00b7  $stepTitle",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { (step + 1f) / steps.size },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        // ── One idea per screen ─────────────────────────────────────────
        AnimatedContent(
            targetState = step,
            transitionSpec = {
                (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                    (slideOutHorizontally { -it / 4 } + fadeOut())
            },
            label = "lessonStep"
        ) { s ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (steps[s]) {
                    0 -> {
                        if (discovery != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    discovery.examples.forEach { example ->
                                        Text(
                                            text = example,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                            Text(
                                text = discovery.question,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            noticeOptions.forEachIndexed { index, option ->
                                OutlinedButton(
                                    onClick = {
                                        picked = index
                                        ruleUnlocked = ruleUnlocked || index == noticeCorrectIdx
                                    },
                                    modifier = Modifier.fillMaxWidth().height(52.dp)
                                ) {
                                    Text(option, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                            if (picked >= 0) {
                                if (picked == noticeCorrectIdx) {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                                        )
                                    ) {
                                        Text(
                                            text = "\u2705 Exactly! " + discovery.explanation,
                                            modifier = Modifier.padding(14.dp),
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                } else {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.errorContainer
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "\u274c Not quite. " + discovery.explanation + " Look again and pick once more.",
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                            TextButton(onClick = { ruleUnlocked = true }) {
                                                Text("I can't spot it \u2014 show me the rule \u2192")
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = topic.explanation,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    1 -> {
                        if (rule != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = rule.pattern,
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (rule.short.isNotBlank()) {
                                        Text(
                                            text = rule.short,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            }
                            if (rule.timeline.isNotBlank()) {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = rule.timeline,
                                        modifier = Modifier.padding(14.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                            if (rule.diagram.isNotBlank()) {
                                Card(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "\uD83D\uDDC2 How it works",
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
                            TextButton(onClick = {
                                Audio.init(context)
                                Audio.speak(rule.pattern + ". " + topic.examples.joinToString(". "))
                            }) { Text("\uD83D\uDD0A Hear this pattern") }
                        }
                    }

                    2 -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "\uD83C\uDDF8\uD83C\uDDE6 \u0627\u0644\u0642\u0627\u0639\u062f\u0629 \u0628\u0627\u0644\u0639\u0631\u0628\u064a",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = arabic,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                        if (rule != null && rule.wrong.isNotBlank()) {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "\u2718 " + rule.wrong,
                                        color = Color(0xFFB3261E),
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = "\u2714 " + rule.right,
                                        color = Color(0xFF2E7D32),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = rule.why,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }

                    3 -> {
                        Text(
                            text = "Look \u2014 the changing word is colored",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        val examples = if (rule != null && rule.examples.isNotEmpty()) {
                            rule.examples
                        } else {
                            topic.examples
                        }
                        examples.forEach { example ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                HighlightedText(
                                    text = "\u2022 " + example,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = { Audio.speak(example.replace("**", "")) }) {
                                    Text("\uD83D\uDD0A")
                                }
                            }
                        }
                        if (chunks.isNotEmpty()) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "\uD83D\uDCA1 Say these as one block",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    chunks.forEach { chunk ->
                                        Text(text = chunk, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                        }
                    }

                    4 -> {
                        if (reading != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "\uD83D\uDCD6 " + reading.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    reading.story.forEach { line ->
                                        Text(text = line, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                            Text(
                                text = reading.question,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold
                            )
                            reading.options.forEachIndexed { idx, opt ->
                                val isRight = idx == reading.correctIndex
                                val isPicked = readPicked == idx
                                OutlinedButton(
                                    onClick = { if (readPicked == null) readPicked = idx },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = when {
                                            readPicked == null -> MaterialTheme.colorScheme.surface
                                            isRight -> MaterialTheme.colorScheme.secondaryContainer
                                            isPicked -> MaterialTheme.colorScheme.errorContainer
                                            else -> MaterialTheme.colorScheme.surface
                                        }
                                    )
                                ) {
                                    Text(opt, style = MaterialTheme.typography.bodyLarge)
                                }
                            }
                            if (readPicked != null) {
                                Text(text = reading.why, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }

                    5 -> {
                        if (tryExercise != null) {
                            Text(
                                text = "Try it \u2014 one easy question",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            ExerciseItem(
                                exercise = tryExercise,
                                showHint = true,
                                onAnswered = { correct, _ ->
                                    ProgressStore.recordAnswers(
                                        context,
                                        listOf(ExerciseResult(tryExercise.topicId, tryExercise.kind, correct))
                                    )
                                },
                                onNext = { step += 1 },
                                nextLabel = "Next \u2192"
                            )
                        }
                    }

                    else -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "\uD83C\uDF89 You know the rule now",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "\uD83D\uDCA1 " + topic.tip,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                        Text(
                            text = "Time needed: about 4 minutes. After today, a one-question review waits for you tomorrow, then in 3, 7 and 14 days \u2014 pass them all and the lesson is truly yours.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = { onStartPractice(topic) },
                            modifier = Modifier.fillMaxWidth().height(56.dp)
                        ) {
                            Text(
                                "Practice this lesson \u2014 a short set of questions",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        TextButton(onClick = { step = 0 }) {
                            Text("\u21bb Re-read the lesson")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // ── Bottom: the one big Next button ─────────────────────────────
        if (current in 0..4 && step < steps.size - 1) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { step += 1 },
                enabled = nextEnabled,
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Next \u2192", style = MaterialTheme.typography.titleMedium)
            }
            if (!nextEnabled) {
                Text(
                    text = "Answer the noticing question first \u2014 the rule unlocks when you spot the pattern (or choose \u201cshow me\u201d).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
