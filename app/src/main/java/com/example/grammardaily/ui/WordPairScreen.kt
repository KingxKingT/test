package com.example.grammardaily.ui

import androidx.compose.foundation.background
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.grammardaily.data.PairStore
import com.example.grammardaily.data.Topic
import com.example.grammardaily.data.WordPairBank

/**
 * The teacher's 7-step routine for a confusable word pair, one step at a time:
 * each step is a real ExerciseRunner pass (with feedback, hints and the inline
 * AI chat), then the next step opens. Misses flow into the AI coach automatically.
 */
@Composable
fun WordPairScreen(pairId: String, onExit: () -> Unit, onOpenLesson: (Topic) -> Unit) {
    val context = LocalContext.current
    val routine = remember(pairId) { WordPairBank.byId(pairId) }
    var step by remember(pairId) { mutableIntStateOf(0) }
    var misses by remember(pairId) { mutableIntStateOf(0) }
    var done by remember(pairId) { mutableStateOf(false) }

    if (routine == null) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
            TextButton(onClick = onExit) { Text("\u2190 Back") }
            Text("This word-pair routine is not available yet.")
        }
        return
    }

    if (done) {
        val total = routine.steps.sumOf { it.exercises.size }
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "\uD83C\uDFC5 All 7 steps done",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                "${routine.title} \u2014 $total exercises, $misses miss(es).",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                if (misses == 0) "Clean run \u2014 this pair is yours now. Revisit it before any exam."
                else "Your misses went to the AI coach and sit in your practice data \u2014 teach them back to yourself, then run the routine again.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                "\uD83C\uDDF8\uD83C\uDDE6 " + routine.introArabic,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 8.dp)
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = { step = 0; misses = 0; done = false }, modifier = Modifier.fillMaxWidth()) {
                Text("Run the 7 steps again")
            }
            TextButton(onClick = onExit, modifier = Modifier.fillMaxWidth()) { Text("\u2190 Back to practice") }
        }
        return
    }

    val s = routine.steps[step]
    Column(Modifier.fillMaxSize()) {
        // Header: pair title + progress dots + intro
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    routine.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onExit) { Text("\u2190 Exit") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                routine.steps.forEachIndexed { i, _ ->
                    Spacer(
                        Modifier
                            .weight(1f)
                            .height(6.dp)
                            .background(
                                if (i <= step) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.shapes.small
                            )
                    )
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp)) {
                    Text(routine.intro, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "\uD83C\uDDF8\uD83C\uDDE6 " + routine.introArabic,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
        ExerciseRunner(
            title = "Step ${step + 1} of 7 \u2014 ${s.title}",
            subtitle = s.tip + "  \uD83C\uDDF8\uD83C\uDDE6 " + s.tipArabic,
            exercises = s.exercises,
            passFraction = 0.0,
            showHints = true,
            passMessage = "Step done \u2014 on to the next.",
            failMessage = "Misses are recorded \u2014 keep going, the routine closes every gap.",
            onDone = { results, _, _ ->
                misses += results.count { !it.correct }
                if (step == routine.steps.size - 1) {
                    PairStore.recordDone(context, routine.id, misses)
                    done = true
                } else {
                    step += 1
                }
            },
            onExit = onExit,
            onOpenLessonTopic = onOpenLesson
        )
    }
}
