package com.example.grammardaily.data

object ExerciseEngine {

    fun normalize(raw: String): String = raw
        .lowercase()
        .replace('\u2019', '\'')
        .replace("\u00a0", " ")
        .replace(Regex("[.,!?;:\u201c\u201d\"]"), "")
        .replace(Regex("\\s+"), " ")
        .trim()

    fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) dp[i][0] = i
        for (j in 0..b.length) dp[0][j] = j
        for (i in 1..a.length) {
            for (j in 1..b.length) {
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1
                )
            }
        }
        return dp[a.length][b.length]
    }

    /** did not <-> didn't, cannot <-> can't, ... — so the same words always compare equal. */
    private val contractions = mapOf(
        "don't" to "do not", "doesn't" to "does not", "didn't" to "did not",
        "isn't" to "is not", "aren't" to "are not", "wasn't" to "was not",
        "weren't" to "were not", "won't" to "will not", "can't" to "cannot",
        "wouldn't" to "would not", "shouldn't" to "should not",
        "couldn't" to "could not", "mustn't" to "must not",
        "hasn't" to "has not", "haven't" to "have not", "hadn't" to "had not",
        "i'm" to "i am", "i've" to "i have", "i'll" to "i will", "i'd" to "i would",
        "you're" to "you are", "you've" to "you have", "you'll" to "you will", "you'd" to "you would",
        "we're" to "we are", "we've" to "we have", "we'll" to "we will", "we'd" to "we would",
        "they're" to "they are", "they've" to "they have", "they'll" to "they will", "they'd" to "they would",
        "it's" to "it is", "that's" to "that is", "there's" to "there is",
        "what's" to "what is", "who's" to "who is", "let's" to "let us"
    )

    fun expandContractions(s: String): String =
        s.split(" ").joinToString(" ") { contractions[it] ?: it }

    fun tokensOf(s: String): List<String> =
        expandContractions(normalize(s)).split(" ").filter { it.isNotBlank() }

    fun closeEnough(given: String, target: String): Boolean {
        val g = expandContractions(normalize(given))
        val t = expandContractions(normalize(target))
        if (g == t) return true
        return g.length >= 5 && levenshtein(g, t) <= 1
    }

    fun mcqPool(topicId: String): List<QuizQuestion> = QuestionBank.byTopic(topicId)

    fun mcqExercise(q: QuizQuestion) = Exercise(
        topicId = q.topicId,
        kind = ExKind.MCQ,
        prompt = q.question,
        options = q.options,
        correctIndex = q.correctIndex,
        explanation = q.explanation,
        hint = q.hint,
        optionNotes = q.optionNotes
    )

    fun typePool(topicId: String): List<Exercise> =
        QuestionBank.byTopic(topicId)
            .filter { it.question.contains("___") }
            .map { q ->
                Exercise(
                    topicId = topicId,
                    kind = ExKind.TYPE,
                    prompt = "Fill the blank \u2014 type exactly the missing word(s)",
                    sentence = q.question,
                    accepted = listOf(q.options[q.correctIndex]),
                    answer = q.options[q.correctIndex],
                    explanation = q.explanation,
                    hint = q.hint
                )
            }

    fun reorderSentence(topicId: String): String? = ExerciseBank.reorder[topicId]

    fun reorderExercise(topicId: String): Exercise? {
        val canonical = ExerciseBank.reorder[topicId]
        val options = buildList {
            canonical?.let { add(it) }
            addAll(ExerciseBank.reorderMore[topicId].orEmpty())
        }
        if (options.isEmpty()) return null
        val sentence = options.random()
        val words = sentence.split(" ")
        if (words.size < 3) return null
        var scrambled = words.shuffled()
        var guard = 0
        while (scrambled.joinToString(" ") == sentence && guard < 10) {
            scrambled = words.shuffled()
            guard++
        }
        return Exercise(
            topicId = topicId,
            kind = ExKind.REORDER,
            prompt = "Tap the words to build the sentence",
            words = scrambled,
            answer = sentence,
            alts = if (sentence == canonical) ExerciseBank.reorderAlts[topicId].orEmpty() else emptyList(),
            explanation = "",
            hint = ""
        )
    }

    fun fixExercise(topicId: String): Exercise? {
        val canonicalPair = ExerciseBank.fix[topicId]
        val pairs = buildList {
            canonicalPair?.let { add(it) }
            addAll(ExerciseBank.fixMore[topicId].orEmpty())
        }
        if (pairs.isEmpty()) return null
        val pair = pairs.random()
        return Exercise(
            topicId = topicId,
            kind = ExKind.FIX,
            prompt = "Fix the mistake \u2014 type the whole sentence again, corrected",
            sentence = pair.first,
            accepted = listOf(pair.second),
            answer = pair.second,
            alts = if (pair == canonicalPair) ExerciseBank.fixAlts[topicId].orEmpty() else emptyList(),
            explanation = "",
            hint = ""
        )
    }

    fun writeExercise(topicId: String): Exercise? {
        val variants = WriteBank.tasks[topicId].orEmpty()
        if (variants.isEmpty()) return null
        val day = java.time.LocalDate.now().toEpochDay().toInt()
        val task = variants[Math.floorMod(day, variants.size)]
        return Exercise(
            topicId = topicId,
            kind = ExKind.WRITE,
            prompt = task.starter,
            sentence = task.example,
            answer = task.example,
            accepted = listOf(task.example),
            explanation = "Nobody has one right sentence here. Laya reads yours.",
            hint = "Speak the pattern in your head first, then type it."
        )
    }

    fun listenPool(topicId: String): List<Exercise> =
        listOfNotNull(reorderSentence(topicId)).map { sentence ->
            Exercise(
                topicId = topicId,
                kind = ExKind.LISTEN,
                prompt = "Listen and type what you hear",
                sentence = sentence,
                accepted = listOf(sentence),
                answer = sentence,
                explanation = "",
                hint = "This sentence practices the lesson\u2019s pattern."
            )
        }

    /** One easy question. skipFirst=true gives a different one than the warm-up. */
    fun tryExercise(topicId: String, skipFirst: Boolean = false): Exercise? {
        val types = typePool(topicId)
        val typePick = if (skipFirst) types.getOrNull(1) else types.firstOrNull()
        return typePick
            ?: reorderExercise(topicId)
            ?: (if (skipFirst) mcqPool(topicId).getOrNull(1) else mcqPool(topicId).firstOrNull())
                ?.let { mcqExercise(it) }
    }

    fun translateExercise(lang: String): Exercise? {
        val pool = TranslateBank.sentences[lang].orEmpty()
        if (pool.isEmpty()) return null
        val day = java.time.LocalDate.now().toEpochDay().toInt()
        val task = pool[Math.floorMod(day, pool.size)]
        return Exercise(
            topicId = task.topicId,
            kind = ExKind.TRANSLATE,
            prompt = "Translate into English: " + task.native,
            answer = task.english,
            accepted = listOf(task.english),
            explanation = "Different wordings can be right \u2014 Laya reads yours.",
            hint = "Say it in English in your head first, then type."
        )
    }

    fun practiceSet(topicId: String, translateLang: String? = null): List<Exercise> {
        val mcqs = mcqPool(topicId).shuffled()
        val types = typePool(topicId).shuffled()
        val rest = buildList {
            addAll(types.take(2))
            reorderExercise(topicId)?.let { add(it) }
            fixExercise(topicId)?.let { add(it) }
            writeExercise(topicId)?.let { add(it) }
            translateLang?.let { lang -> translateExercise(lang)?.let { add(it) } }
        }
        val fillers = (types.drop(2) + listenPool(topicId)).shuffled().toMutableList()
        val result = buildList {
            mcqs.firstOrNull()?.let { add(mcqExercise(it)) }
            addAll(rest)
            while (size < 5 && fillers.isNotEmpty()) add(fillers.removeAt(0))
            if (size < 5) mcqs.drop(1).take(5 - size).forEach { add(mcqExercise(it)) }
        }.toMutableList()
        return result.shuffled()
    }

    fun reviewExercise(topicId: String, attempt: Int): Exercise? {
        val cycle = listOf(ExKind.TYPE, ExKind.REORDER, ExKind.FIX, ExKind.LISTEN, ExKind.WRITE, ExKind.MCQ)
        val kind = cycle[attempt % cycle.size]
        val primary: Exercise? = when (kind) {
            ExKind.TYPE -> typePool(topicId).randomOrNull()
            ExKind.REORDER -> reorderExercise(topicId)
            ExKind.FIX -> fixExercise(topicId)
            ExKind.LISTEN -> listenPool(topicId).randomOrNull()
            ExKind.WRITE -> writeExercise(topicId)
            ExKind.TRANSLATE -> null
            ExKind.MCQ -> mcqPool(topicId).randomOrNull()?.let { mcqExercise(it) }
        }
        if (primary != null) return primary
        return listOf(
            typePool(topicId).randomOrNull(),
            reorderExercise(topicId),
            fixExercise(topicId),
            listenPool(topicId).randomOrNull(),
            writeExercise(topicId),
            mcqPool(topicId).randomOrNull()?.let { mcqExercise(it) }
        ).filterNotNull().randomOrNull()
    }

    /** Ten mixed questions from the whole course \u2014 like a quick public quiz. */
    fun mixedQuizSet(count: Int = 10): List<Exercise> =
        QuestionBank.all.shuffled().take(count).map { mcqExercise(it) }

    fun quickRecallSet(learnedTopicIds: List<String>, weakTopicIds: List<String>): List<Exercise> {
        if (learnedTopicIds.isEmpty()) return emptyList()
        val weak = learnedTopicIds.filter { it in weakTopicIds }.shuffled()
        val rest = learnedTopicIds.filter { it !in weakTopicIds }.shuffled()
        return (weak + rest).take(5).mapIndexedNotNull { i, id ->
            reviewExercise(id, i)
        }
    }

    /**
     * Today's workout \u2014 the app decides, the learner just shows up.
     * One review + two from today's lesson + one weak spot + one mixed.
     * Falls back to a mixed quiz when there is nothing personal yet.
     */
    fun dailyWorkout(
        dueTopicIds: List<String>,
        todayTopicId: String?,
        weakTopicIds: List<String>,
        learnedTopicIds: List<String>,
        masteredTopicIds: List<String>
    ): List<Exercise> {
        val out = mutableListOf<Exercise>()
        dueTopicIds.firstOrNull()?.let { reviewExercise(it, 0) }?.let { out.add(it) }
        val teachId = todayTopicId
            ?: (learnedTopicIds + masteredTopicIds).firstOrNull()
        if (teachId != null) {
            mcqPool(teachId).randomOrNull()?.let { out.add(mcqExercise(it)) }
            typePool(teachId).randomOrNull()?.let { out.add(it) }
        }
        weakTopicIds.firstOrNull { it != teachId }?.let { id ->
            fixExercise(id) ?: reviewExercise(id, 1)
        }?.let { out.add(it) }
        (learnedTopicIds + masteredTopicIds)
            .shuffled()
            .firstOrNull { it != teachId }
            ?.let { reviewExercise(it, 2) }
            ?.let { out.add(it) }
        val distinct = out.distinctBy { it.prompt + "|" + it.sentence + "|" + it.answer }
        return distinct.ifEmpty { mixedQuizSet() }
    }

    /** One paragraph drill: a short text, one planted mistake per sentence. */
    fun paragraphDrill(): List<Exercise> {
        val drill = ParagraphBank.drills.random()
        return drill.sentences.mapIndexed { i, (wrong, right, topicId) ->
            Exercise(
                topicId = topicId,
                kind = ExKind.FIX,
                prompt = "Paragraph: " + drill.theme + " \u2014 fix sentence " + (i + 1) +
                    " of " + drill.sentences.size + " (one mistake per sentence)",
                sentence = wrong,
                accepted = listOf(right),
                answer = right,
                explanation = "The natural sentence: " + right,
                hint = "Look for one grammar slip \u2014 word form, word order or preposition"
            )
        }
    }

    /**
     * A DIFFERENT question on the SAME rule \u2014 served right after a wrong answer
     * so the learner proves the rule transfers instead of memorizing one sentence.
     * Excludes every prompt/sentence/answer already seen in the running set.
     */
    fun followUpExercise(topicId: String, excludeKeys: Set<String>): Exercise? {
        val candidates = mutableListOf<Exercise>()
        typePool(topicId).forEach { e ->
            if (e.sentence !in excludeKeys && e.answer !in excludeKeys) candidates.add(e)
        }
        mcqPool(topicId).forEach { q ->
            val e = mcqExercise(q)
            if (e.prompt !in excludeKeys &&
                e.options.getOrNull(e.correctIndex) !in excludeKeys
            ) candidates.add(e)
        }
        reorderExercise(topicId)?.let { e ->
            if (e.answer !in excludeKeys) candidates.add(e)
        }
        fixExercise(topicId)?.let { e ->
            if (e.answer !in excludeKeys) candidates.add(e)
        }
        return candidates.randomOrNull()
    }

    fun placementTest(): List<Exercise> {
        val test = mutableListOf<Exercise>()
        val kindOrder = listOf(ExKind.TYPE, ExKind.REORDER, ExKind.FIX, ExKind.MCQ)
        // Bands A1..B2 from the curriculum; the final band is the hard
        // "company English test" ending from HardBank. Exactly 3 per band so
        // the early-stop rule (a failed band of 3) always stays aligned.
        Level.entries.dropLast(1).forEachIndexed { band, level ->
            val topics = GrammarCurriculum.topicsByLevel[level].orEmpty().shuffled()
            var added = 0
            var cursor = 0
            var guard = 0
            while (added < 3 && topics.isNotEmpty() && guard < topics.size * 4) {
                guard++
                val topic = topics[cursor % topics.size]
                cursor++
                val wanted = kindOrder[(band + added) % kindOrder.size]
                val mcqHardest = mcqPool(topic.id).lastOrNull()?.let { mcqExercise(it) }
                val exercise: Exercise? = when (wanted) {
                    ExKind.TYPE -> typePool(topic.id).lastOrNull()
                    ExKind.REORDER -> reorderExercise(topic.id)
                    ExKind.FIX -> fixExercise(topic.id)
                    ExKind.MCQ -> mcqHardest
                    ExKind.LISTEN -> null
                    ExKind.WRITE -> null
                    ExKind.TRANSLATE -> null
                } ?: typePool(topic.id).lastOrNull()
                    ?: reorderExercise(topic.id)
                    ?: fixExercise(topic.id)
                    ?: mcqHardest
                if (exercise != null) {
                    test.add(exercise)
                    added++
                }
            }
        }
        test.addAll(HardBank.items.shuffled().take(3))
        return test
    }

    fun levelFromResults(exercises: List<Exercise>, results: List<ExerciseResult>): Level {
        var highest = Level.A1
        for ((bandIndex, band) in exercises.chunked(3).withIndex()) {
            val bandResults = results.drop(bandIndex * 3).take(3)
            val correct = bandResults.count { it.correct }
            if (correct < 2) break
            highest = Level.fromIndex(bandIndex)
        }
        return highest
    }

    fun topicScores(exercises: List<Exercise>, results: List<ExerciseResult>): Map<String, Pair<Int, Int>> {
        val scores = linkedMapOf<String, Pair<Int, Int>>()
        // Only answered questions count — an adaptive test can stop early,
        // and unanswered levels must not appear as 0/1 failures.
        results.forEachIndexed { i, res ->
            val topicId = exercises.getOrNull(i)?.topicId ?: return@forEachIndexed
            val (c, t) = scores[topicId] ?: Pair(0, 0)
            scores[topicId] = Pair(c + if (res.correct) 1 else 0, t + 1)
        }
        return scores
    }

    fun studyNext(exercises: List<Exercise>, results: List<ExerciseResult>, max: Int = 5): List<String> {
        val missed = exercises.zip(results).filter { !it.second.correct }.map { it.first.topicId }
        val order = Level.entries.flatMap { GrammarCurriculum.topicsByLevel[it].orEmpty().map { t -> t.id } }
        return missed.distinct().sortedBy { order.indexOf(it) }.take(max)
    }
}
