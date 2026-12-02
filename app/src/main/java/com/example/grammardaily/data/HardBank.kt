package com.example.grammardaily.data

/**
 * Hard items for the end of the placement test \u2014 the kind of grammar a
 * company test asks: verb patterns (-ing vs to), -ly adverbs, conditionals,
 * passive, reported speech, relative clauses, phrasal verbs, inversion.
 * Every item is tagged with a real curriculum topic so the result report
 * can point the learner to the lesson that teaches it.
 */
object HardBank {

    private fun mcq(
        topicId: String, question: String, options: List<String>,
        correctIndex: Int, explanation: String
    ) = Exercise(
        topicId = topicId,
        kind = ExKind.MCQ,
        prompt = question,
        options = options,
        correctIndex = correctIndex,
        explanation = explanation
    )

    private fun typed(
        topicId: String, sentence: String, answer: String,
        alts: List<String> = emptyList(), explanation: String
    ) = Exercise(
        topicId = topicId,
        kind = ExKind.TYPE,
        prompt = "Type the missing word or words",
        sentence = sentence,
        accepted = listOf(answer) + alts,
        answer = answer,
        explanation = explanation
    )

    val items: List<Exercise> = listOf(
        // --- verb patterns: -ing vs to ---
        typed(
            "C1:verb-patterns",
            "She avoided ___ about the delay until the contract was signed.",
            "mentioning", listOf("talking"),
            "avoid + -ing: avoid mentioning / avoid talking. Never \u201cavoid to mention\u201d."
        ),
        typed(
            "C1:verb-patterns",
            "We can't afford ___ another developer this quarter.",
            "to hire", listOf("to take on"),
            "afford + to + verb: afford to hire. Some verbs take to, some take -ing \u2014 afford takes to."
        ),
        mcq(
            "C1:verb-patterns",
            "Choose the correct sentence.",
            listOf(
                "I look forward to hearing from you.",
                "I look forward to hear from you.",
                "I look forward hear from you.",
                "I am looking forward hear from you."
            ),
            0,
            "look forward to + -ing. The \u201cto\u201d here is a preposition, so the verb takes -ing."
        ),
        // --- -ly adverbs vs adjectives ---
        typed(
            "A2:adverbs-frequency",
            "He speaks English very ___. (good)",
            "well", listOf("good"),
            "well is the adverb of good \u2014 it describes HOW he speaks. \u201cSpeaks good\u201d is wrong."
        ),
        mcq(
            "A2:adverbs-frequency",
            "Choose the correct sentence.",
            listOf(
                "The server runs extremely slowly today.",
                "The server runs extreme slowly today.",
                "The server runs extremely slow today.",
                "The server runs extremer slowly today."
            ),
            0,
            "An -ly adverb (extremely) modifies another adverb (slowly). The adverb of slow is slowly."
        ),
        typed(
            "A2:adverbs-frequency",
            "Change the adjective to an adverb: She answered the question ___. (honest)",
            "honestly", listOf(),
            "honest \u2192 honestly. Most adjectives become adverbs with -ly; the -ly shows it describes the action."
        ),
        // --- conditionals / unreal ---
        typed(
            "B2:conditionals-advanced",
            "If I ___ you, I would ask for the refund in writing.",
            "were", listOf("was"),
            "Second conditional: If I were you \u2014 unreal situations use were."
        ),
        mcq(
            "B2:conditionals-advanced",
            "If she ___ the deadline, the client would have cancelled the project.",
            listOf("had missed", "missed", "would miss", "has missed"),
            0,
            "Third conditional: if + past perfect, would have + past participle \u2014 a finished past that did not happen."
        ),
        typed(
            "C1:third-mixed",
            "If he had backed up the database, he ___ lose any files. (not / would)",
            "wouldn't have", listOf("would not have"),
            "Mixed/third conditional: would not have lost \u2014 the past condition changes the past result."
        ),
        // --- passive ---
        mcq(
            "B2:passive",
            "The invoice ___ before the end of the month.",
            listOf("must be paid", "must pay", "must been paid", "must being paid"),
            0,
            "Passive with a modal: must + be + past participle (must be paid)."
        ),
        typed(
            "B2:passive",
            "Change to passive: They are fixing the server. \u2192 The server ___ fixed.",
            "is being", listOf(),
            "Present continuous passive: is/are + being + past participle."
        ),
        // --- reported speech ---
        mcq(
            "B2:reported-speech",
            "He said he ___ the report the day before.",
            listOf("had finished", "has finished", "finished has", "would finished"),
            0,
            "Reported speech moves present perfect back to past perfect: \u201cI have finished\u201d \u2192 he had finished."
        ),
        typed(
            "B2:reported-speech",
            "Report it: \u201cI will call you tomorrow,\u201d she said. \u2192 She said she ___ call me the next day.",
            "would", listOf(),
            "will \u2192 would in reported speech; tomorrow \u2192 the next day."
        ),
        // --- relative clauses ---
        mcq(
            "B2:relative-clauses",
            "The engineer ___ fixed the bug works remotely.",
            listOf("who", "which", "whose", "whom"),
            0,
            "who for people, which for things, whose for possession."
        ),
        mcq(
            "B2:relative-clauses",
            "This is the tool ___ we built the whole pipeline with.",
            listOf("which", "who", "whose", "what"),
            0,
            "which for things \u2014 and a preposition can end the sentence in natural English."
        ),
        // --- phrasal verbs ---
        mcq(
            "B2:phrasal-verbs",
            "We had to ___ the meeting because the client was late.",
            listOf("put off", "put on", "put up", "put away"),
            0,
            "put off = postpone. put on = schedule/start, put up = tolerate, put away = store."
        ),
        mcq(
            "B2:phrasal-verbs",
            "Sales ___ in March after the price cut.",
            listOf("picked up", "picked out", "picked on", "picked at"),
            0,
            "pick up = improve/increase. pick out = choose, pick on = bully."
        ),
        // --- inversion / cleft (C1 ceiling) ---
        mcq(
            "C1:inversion",
            "Rarely ___ such a well-written proposal.",
            listOf("have I seen", "I have seen", "I saw", "did I saw"),
            0,
            "After a negative adverbial (rarely, never, seldom) the word order inverts: have I seen."
        ),
        mcq(
            "C1:inversion",
            "Not only ___ the deadline, but she also stayed under budget.",
            listOf("did she meet", "she met", "she did meet", "met she"),
            0,
            "Not only at the start forces inversion: did she meet."
        ),
        mcq(
            "C1:hedging",
            "Choose the most professional (hedged) sentence for a work email.",
            listOf(
                "It appears the figures may contain an error.",
                "Your figures are wrong.",
                "You clearly made a mistake in the figures.",
                "The figures are totally wrong, obviously."
            ),
            0,
            "Hedging (appears, may) softens claims \u2014 standard in professional writing."
        ),
        mcq(
            "C1:discourse-linkers",
            "___ the delay, the launch went smoothly.",
            listOf("Despite", "Although", "Even", "In spite"),
            0,
            "Despite + noun phrase. Although needs a full clause; \u201cin spite\u201d needs \u201cof\u201d."
        )
    )
}
