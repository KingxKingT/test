package com.example.grammardaily.data

// The teacher's 7-step routine for confusable word pairs (built with a real tutor's method):
// fill-blank -> sentence choice -> swap test -> Arabic mapping -> dual blanks -> trick spotting -> free writing.
// Pair misses are recorded under topicId "pairs:<id>" so they flow into the AI coach.

data class PairStep(
    val title: String,
    val tip: String,
    val tipArabic: String,
    val exercises: List<Exercise>
)

data class WordPairRoutine(
    val id: String,
    val title: String,
    val tagline: String,
    val intro: String,
    val introArabic: String,
    val steps: List<PairStep>
)

object WordPairBank {

    private fun type(topicId: String, prompt: String, sentence: String, answer: String, explanation: String, hint: String = "") = Exercise(
        topicId = topicId, kind = ExKind.TYPE, prompt = prompt, sentence = sentence,
        accepted = listOf(answer), answer = answer, explanation = explanation, hint = hint
    )

    private fun mcq(topicId: String, prompt: String, options: List<String>, correctIndex: Int, explanation: String, hint: String = "") = Exercise(
        topicId = topicId, kind = ExKind.MCQ, prompt = prompt, options = options,
        correctIndex = correctIndex, explanation = explanation, hint = hint
    )

    private fun write(topicId: String, prompt: String, model: String) = Exercise(
        topicId = topicId, kind = ExKind.WRITE, prompt = prompt, answer = model,
        explanation = "Model sentence: " + model
    )

    val routines: List<WordPairRoutine> = listOf(
        WordPairRoutine(
            id = "affect-effect",
            title = "Affect vs. Effect",
            tagline = "The most fooled pair in English — verb or noun, in 7 steps.",
            intro = "affect = the VERB: an action, it changes something. effect = the NOUN: a result, the change itself. Swap test: if 'change/influence' fits, use affect; if 'result/impact' fits, use effect.",
            introArabic = "affect = \u0627\u0644\u0641\u0639\u0644: \u064a\u0624\u062b\u0631 | effect = \u0627\u0644\u0627\u0633\u0645: \u062a\u0623\u062b\u064a\u0631 \u2014 \u0627\u0633\u062a\u0628\u062f\u0644: change \u062a\u0639\u0646\u064a affect\u060c \u0648result \u062a\u0639\u0646\u064a effect",
            steps = listOf(
                PairStep(
                    title = "Fill the blank",
                    tip = "Decide: does the sentence need the action (the verb) or the result (the noun)?",
                    tipArabic = "\u0642\u0631\u0631: \u0647\u0644 \u0627\u0644\u062c\u0645\u0644\u0629 \u062a\u062d\u062a\u0627\u062c \u0641\u0639\u0644\u0627 \u0623\u0645 \u0627\u0633\u0645\u0627\u061f",
                    exercises = listOf(
                    type("%s", "Fill the blank — one right word.", "How will the new schedule ____ your sleep?", "affect", "It is the action — the schedule changes your sleep — so the verb affect. Swap test: 'How will the schedule change your sleep?' fits.", "Action = verb."),
                    type("%s", "Fill the blank — one right word.", "The new law had an immediate ____ on prices.", "effect", "After 'had an' you need a noun slot — the result: effect. Swap test: 'had a result on prices' fits.", "After a/an/the + adjective: noun."),
                    type("%s", "Fill the blank — one right word.", "Smoke from the factory is ____ the air quality.", "affecting", "'is ____-ing' needs a verb. Swap: 'is changing the air quality' fits.", "After is/are + ____ing: verb.")
                    )
                ),
                PairStep(
                    title = "Choose the natural sentence",
                    tip = "Two sentences, one small difference. Only one sounds right — train your ear.",
                    tipArabic = "\u0627\u062e\u062a\u0631 \u0627\u0644\u062c\u0645\u0644\u0629 \u0627\u0644\u0637\u0628\u064a\u0639\u064a\u0629 \u2014 \u062f\u0631\u0628 \u0623\u0630\u0646\u0643",
                    exercises = listOf(
                    mcq("%s", "Which sentence is right?", listOf("The medicine had no affect on the pain.", "The medicine had no effect on the pain."), 1, "After 'no' you need the noun: effect. 'Affect' as a noun is the classic trap."),
                    mcq("%s", "Which sentence is right?", listOf("The weather affects my mood.", "The weather effects my mood."), 0, "The weather changes my mood — an action, so the verb: affects.")
                    )
                ),
                PairStep(
                    title = "The swap test",
                    tip = "Replace the blank with the synonym in brackets. If 'change' fits it is the verb; if 'result' fits it is the noun.",
                    tipArabic = "\u0627\u0633\u062a\u0628\u062f\u0644 \u0627\u0644\u0643\u0644\u0645\u0629 \u0628\u0645\u0631\u0627\u062f\u0641\u0647\u0627 \u0644\u0644\u062a\u0623\u0643\u062f \u0627\u0644\u0641\u0648\u0631\u064a",
                    exercises = listOf(
                    type("%s", "Swap test — the blank means [changing]. Type the word that fits.", "Cold air is ____ my lungs.", "affecting", "[Changing] fits, so the verb: affecting."),
                    type("%s", "Swap test — the blank means [the result]. Type the word that fits.", "The treatment had a positive ____ on recovery.", "effect", "[The result] fits, so the noun: effect.")
                    )
                ),
                PairStep(
                    title = "Meaning in Arabic",
                    tip = "Map each English word to its exact Arabic role, so the verb and the noun stop blurring.",
                    tipArabic = "\u0627\u0631\u0628\u0637 \u0643\u0644 \u0643\u0644\u0645\u0629 \u0628\u0645\u0639\u0646\u0627\u0647\u0627 \u0627\u0644\u0639\u0631\u0628\u064a \u0627\u0644\u062f\u0642\u064a\u0642",
                    exercises = listOf(
                    mcq("%s", "للضجيج تأثير سيئ — which English sentence says it with the right word?", listOf("Noise has a bad effect.", "Noise has a bad affect."), 0, "تأثير = the noun = effect. The other Arabic partner: يؤثر = the verb = affect.", "تأثير = effect."),
                    mcq("%s", "الحرارة تؤثر على تركيزي — which is right?", listOf("The heat affects my focus.", "The heat effects my focus."), 0, "تؤثر = the verb = affects. An action needs the verb form.", "يؤثر = affect.")
                    )
                ),
                PairStep(
                    title = "Both blanks, one sentence",
                    tip = "Switch between the verb and the noun inside a single thought — real writing flexibility.",
                    tipArabic = "\u0641\u0631\u0627\u063a\u0627\u0646 \u0641\u064a \u062c\u0645\u0644\u0629 \u0648\u0627\u062d\u062f\u0629 \u2014 \u062a\u062f\u0631\u064a\u0628 \u0639\u0644\u0649 \u0627\u0644\u0627\u0646\u062a\u0642\u0627\u0644 \u0627\u0644\u0633\u0631\u064a\u0639",
                    exercises = listOf(
                    mcq("%s", "Two blanks — pick the correct pair in order.", listOf("affect / effect", "effect / affect", "affect / affect", "effect / effect"), 0, "First blank: the action (didn't change the plan) = affect. Second blank: after 'no', a noun = effect."),
                    mcq("%s", "Two blanks — pick the correct pair in order.", listOf("effects / affects", "affects / effect", "affects / affects", "effects / effect"), 1, "'Noise ____ sleep' = the action = affects. 'and it has a bad ____' = the noun = effect.")
                    )
                ),
                PairStep(
                    title = "Spot the trick",
                    tip = "One word in the sentence is used wrongly. Find it and say why — proofreading at C1 level.",
                    tipArabic = "\u0643\u0644\u0645\u0629 \u0648\u0627\u062d\u062f\u0629 \u0645\u0633\u062a\u062e\u062f\u0645\u0629 \u062e\u0637\u0623 \u2014 \u0627\u0643\u0634\u0641\u0647\u0627 \u0648\u0635\u062d\u062d\u0647\u0627",
                    exercises = listOf(
                    mcq("%s", "One word is wrong. Which one — and why? \"The heat is having a bad affect on my focus.\"", listOf("affect — a noun slot needs effect", "effect — an action needs affect", "Nothing is wrong"), 0, "'Having a bad ____' is a noun slot (a result), so: effect. The swap test proves it: 'having a bad result' fits."),
                    mcq("%s", "One word is wrong. Which one — and why? \"The delay started to effect our deadline.\"", listOf("effect — an action needs affect", "affect — a noun slot needs effect", "Nothing is wrong"), 0, "'Started to ____ our deadline' is an action, so: affect. Swap: 'started to change our deadline' fits.")
                    )
                ),
                PairStep(
                    title = "Write your own",
                    tip = "Use BOTH words in your own sentence about something you care about. This moves the pair into active production.",
                    tipArabic = "\u0627\u0643\u062a\u0628 \u062c\u0645\u0644\u062a\u0643 \u0627\u0644\u062e\u0627\u0635\u0629 \u0628\u0627\u0644\u0643\u0644\u0645\u062a\u064a\u0646 \u0645\u0639\u0627",
                    exercises = listOf(
                    write("%s", "Write your own sentence using BOTH affect and effect — about sleep, football, studies, anything real.", "Lack of sleep affects my focus, and it has a bad effect on my grades.")
                    )
                )
            )
        ),
        WordPairRoutine(
            id = "imply-infer",
            title = "Imply vs. Infer",
            tagline = "Speaker's side or listener's side — the trap even native speakers fall into.",
            intro = "imply = the SPEAKER's side: you hint something without saying it. infer = the LISTENER's side: you work the meaning out from evidence. The speaker implies; the listener infers.",
            introArabic = "imply = \u0627\u0644\u0645\u062a\u062d\u062f\u062b \u064a\u0648\u062d\u064a | infer = \u0627\u0644\u0645\u0633\u062a\u0645\u0639 \u064a\u0633\u062a\u0646\u062a\u062c \u2014 \u0627\u0644\u0645\u062a\u062d\u062f\u062b \u064a\u0648\u062d\u064a\u060c \u0648\u0627\u0644\u0645\u0633\u062a\u0645\u0639 \u064a\u0633\u062a\u0646\u062a\u062c",
            steps = listOf(
                PairStep(
                    title = "Fill the blank",
                    tip = "Ask: is this the speaker hinting, or the listener working it out?",
                    tipArabic = "\u0642\u0631\u0631: \u0647\u0644 \u0627\u0644\u062c\u0645\u0644\u0629 \u062a\u062d\u062a\u0627\u062c \u0641\u0639\u0644\u0627 \u0623\u0645 \u0627\u0633\u0645\u0627\u061f",
                    exercises = listOf(
                    type("%s", "Fill the blank — one right form.", "Her silence seemed to ____ that she was not interested.", "imply", "Her silence is the speaker's side — it hints. Swap: 'her silence hinted it' fits.", "The sender hints."),
                    type("%s", "Fill the blank — one right form.", "From his tone, I ____ that the deal was dead.", "inferred", "I worked the meaning out from evidence — the listener's side: inferred.", "The listener works it out."),
                    type("%s", "Fill the blank — one right form.", "What do you ____ by that comment?", "imply", "You are asking what the speaker hinted — the sender's side.")
                    )
                ),
                PairStep(
                    title = "Choose the natural sentence",
                    tip = "Two sentences, one small difference. Only one is standard English.",
                    tipArabic = "\u0627\u062e\u062a\u0631 \u0627\u0644\u062c\u0645\u0644\u0629 \u0627\u0644\u0637\u0628\u064a\u0639\u064a\u0629 \u2014 \u062f\u0631\u0628 \u0623\u0630\u0646\u0643",
                    exercises = listOf(
                    mcq("%s", "Which question is standard English?", listOf("Are you inferring that I lied?", "Are you implying that I lied?"), 1, "You ask about the speaker's hint — implying. 'Are you inferring?' is the classic native-speaker slip."),
                    mcq("%s", "Which sentence is right?", listOf("The report implies that costs will rise.", "The report infers that costs will rise."), 0, "The report is the source sending the hint — implies. A text can imply; a reader infers.")
                    )
                ),
                PairStep(
                    title = "The swap test",
                    tip = "Replace the blank with the meaning in brackets, then type the pair word that fits.",
                    tipArabic = "\u0627\u0633\u062a\u0628\u062f\u0644 \u0627\u0644\u0643\u0644\u0645\u0629 \u0628\u0645\u0631\u0627\u062f\u0641\u0647\u0627 \u0644\u0644\u062a\u0623\u0643\u062f \u0627\u0644\u0641\u0648\u0631\u064a",
                    exercises = listOf(
                    type("%s", "Swap test — the blank means [hinted without saying it]. Type the right word.", "His answer ____ that he already knew.", "implied", "[Hinted] fits, so the speaker's side: implied."),
                    type("%s", "Swap test — the blank means [worked it out from evidence]. Type the right word.", "I ____ from her email that the project was over.", "inferred", "[Worked it out] fits, so the listener's side: inferred.")
                    )
                ),
                PairStep(
                    title = "Meaning in Arabic",
                    tip = "Map each English word to its exact Arabic role.",
                    tipArabic = "\u0627\u0631\u0628\u0637 \u0643\u0644 \u0643\u0644\u0645\u0629 \u0628\u0645\u0639\u0646\u0627\u0647\u0627 \u0627\u0644\u0639\u0631\u0628\u064a \u0627\u0644\u062f\u0642\u064a\u0642",
                    exercises = listOf(
                    mcq("%s", "كلمته توحي بأنه رفض — which is right?", listOf("His word implies that he refused.", "His word infers that he refused."), 0, "توحي = يوحي = the sender's side = implies.", "يوحي = imply."),
                    mcq("%s", "استنتجت من رسالتها أن المشروع انتهى — which is right?", listOf("I implied from her email that the project was over.", "I inferred from her email that the project was over."), 1, "استنتجت = the listener's side = inferred.", "يستنتج = infer.")
                    )
                ),
                PairStep(
                    title = "Both blanks, one sentence",
                    tip = "Switch sides inside one sentence: sender first, listener second.",
                    tipArabic = "\u0641\u0631\u0627\u063a\u0627\u0646 \u0641\u064a \u062c\u0645\u0644\u0629 \u0648\u0627\u062d\u062f\u0629 \u2014 \u062a\u062f\u0631\u064a\u0628 \u0639\u0644\u0649 \u0627\u0644\u0627\u0646\u062a\u0642\u0627\u0644 \u0627\u0644\u0633\u0631\u064a\u0639",
                    exercises = listOf(
                    mcq("%s", "Two blanks — pick the correct pair in order.", listOf("implied / inferred", "inferred / implied", "implied / implied", "inferred / inferred"), 0, "Her smile sent the hint (implied); the stranger worked it out (inferred)."),
                    mcq("%s", "Two blanks — pick the correct pair in order.", listOf("implies / infer", "infers / imply", "implies / imply", "infers / infer"), 0, "A red sky sends the hint (implies); sailors work it out (infer).")
                    )
                ),
                PairStep(
                    title = "Spot the trick",
                    tip = "One word is used wrongly. Find it and say why.",
                    tipArabic = "\u0643\u0644\u0645\u0629 \u0648\u0627\u062d\u062f\u0629 \u0645\u0633\u062a\u062e\u062f\u0645\u0629 \u062e\u0637\u0623 \u2014 \u0627\u0643\u0634\u0641\u0647\u0627 \u0648\u0635\u062d\u062d\u0647\u0627",
                    exercises = listOf(
                    mcq("%s", "One word is wrong. Which one — and why? \"His silence inferred that he disagreed.\"", listOf("inferred — silence is the sender's side: implied", "implied — the listener's side is needed", "Nothing is wrong"), 0, "Silence cannot work anything out — it sends the hint. Sender's side: implied."),
                    mcq("%s", "One word is wrong. Which one — and why? \"What are you inferring by that look?\"", listOf("inferring — a look implies; you ask about the sender", "implying — the listener's side is needed", "Nothing is wrong"), 0, "The look is the sender. You are asking what it hints — implying.")
                    )
                ),
                PairStep(
                    title = "Write your own",
                    tip = "Use BOTH words — one for the sender, one for the listener.",
                    tipArabic = "\u0627\u0643\u062a\u0628 \u062c\u0645\u0644\u062a\u0643 \u0627\u0644\u062e\u0627\u0635\u0629 \u0628\u0627\u0644\u0643\u0644\u0645\u062a\u064a\u0646 \u0645\u0639\u0627",
                    exercises = listOf(
                    write("%s", "Write your own sentence using BOTH imply and infer. Shape: 'Her email implied X, so I inferred Y.'", "Her email implied the deadline had moved, so I inferred we had one more week.")
                    )
                )
            )
        ),
        WordPairRoutine(
            id = "historic-historical",
            title = "Historic vs. Historical",
            tagline = "Important in history — or just about the past? Two different jobs.",
            intro = "historic = important IN history: a moment that matters and gets remembered. historical = simply ABOUT the past: related to history, no fame needed. Historic earns its place; historical just records it.",
            introArabic = "historic = \u062a\u0627\u0631\u064a\u062e\u064a \u0645\u0647\u0645 | historical = \u0645\u062a\u0639\u0644\u0642 \u0628\u0627\u0644\u0645\u0627\u0636\u064a \u0641\u0642\u0637",
            steps = listOf(
                PairStep(
                    title = "Fill the blank",
                    tip = "Ask: does this moment matter in history, or does it just belong to the past?",
                    tipArabic = "\u0642\u0631\u0631: \u0647\u0644 \u0627\u0644\u062c\u0645\u0644\u0629 \u062a\u062d\u062a\u0627\u062c \u0641\u0639\u0644\u0627 \u0623\u0645 \u0627\u0633\u0645\u0627\u061f",
                    exercises = listOf(
                    type("%s", "Fill the blank — one right word.", "Nelson Mandela's release was a ____ moment.", "historic", "A moment that matters in history — historic.", "Famous moment = historic."),
                    type("%s", "Fill the blank — one right word.", "She keeps a collection of ____ maps of the region.", "historical", "Maps from the past, no fame needed — historical.", "Just about the past = historical."),
                    type("%s", "Fill the blank — one right word.", "The two leaders signed a ____ peace agreement.", "historic", "An agreement people will remember — historic.")
                    )
                ),
                PairStep(
                    title = "Choose the natural sentence",
                    tip = "Two sentences, one small difference. Only one fits the meaning.",
                    tipArabic = "\u0627\u062e\u062a\u0631 \u0627\u0644\u062c\u0645\u0644\u0629 \u0627\u0644\u0637\u0628\u064a\u0639\u064a\u0629 \u2014 \u062f\u0631\u0628 \u0623\u0630\u0646\u0643",
                    exercises = listOf(
                    mcq("%s", "Which sentence is right?", listOf("The museum has many historic documents.", "The museum has many historical documents."), 1, "Old documents as records of the past — historical. They matter as evidence, not as famous moments."),
                    mcq("%s", "Which sentence is right?", listOf("The first moon landing was a historical event.", "The first moon landing was a historic event."), 1, "A famous turning point — historic. (A historical event would just mean it happened in the past.)")
                    )
                ),
                PairStep(
                    title = "The swap test",
                    tip = "Replace the blank with the meaning in brackets, then type the pair word that fits.",
                    tipArabic = "\u0627\u0633\u062a\u0628\u062f\u0644 \u0627\u0644\u0643\u0644\u0645\u0629 \u0628\u0645\u0631\u0627\u062f\u0641\u0647\u0627 \u0644\u0644\u062a\u0623\u0643\u062f \u0627\u0644\u0641\u0648\u0631\u064a",
                    exercises = listOf(
                    type("%s", "Swap test — the blank means [important in history]. Type the right word.", "Winning the final was a ____ night for the club.", "historic", "[Important in history] fits — historic."),
                    type("%s", "Swap test — the blank means [from the past, about the past]. Type the right word.", "The book is based on ____ fact, not invention.", "historical", "[About the past] fits — historical.")
                    )
                ),
                PairStep(
                    title = "Meaning in Arabic",
                    tip = "Map each English word to its exact Arabic role.",
                    tipArabic = "\u0627\u0631\u0628\u0637 \u0643\u0644 \u0643\u0644\u0645\u0629 \u0628\u0645\u0639\u0646\u0627\u0647\u0627 \u0627\u0644\u0639\u0631\u0628\u064a \u0627\u0644\u062f\u0642\u064a\u0642",
                    exercises = listOf(
                    mcq("%s", "قرار تاريخي مهم — which is right?", listOf("They announced a historic decision.", "They announced a historical decision."), 0, "تاريخي مهم = important = historic.", "مهم = historic."),
                    mcq("%s", "مقاطع تاريخية فقط — which is right?", listOf("The channel shows historic clips only.", "The channel shows historical clips only."), 1, "متعلق بالماضي فقط = about the past = historical.", "فقط ماضي = historical.")
                    )
                ),
                PairStep(
                    title = "Both blanks, one sentence",
                    tip = "Switch between the two jobs inside one sentence.",
                    tipArabic = "\u0641\u0631\u0627\u063a\u0627\u0646 \u0641\u064a \u062c\u0645\u0644\u0629 \u0648\u0627\u062d\u062f\u0629 \u2014 \u062a\u062f\u0631\u064a\u0628 \u0639\u0644\u0649 \u0627\u0644\u0627\u0646\u062a\u0642\u0627\u0644 \u0627\u0644\u0633\u0631\u064a\u0639",
                    exercises = listOf(
                    mcq("%s", "Two blanks — pick the correct pair in order.", listOf("historic / historical", "historical / historic", "historic / historic", "historical / historical"), 0, "The treaty was a breakthrough that matters (historic); scholars cite it in studies about the past (historical)."),
                    mcq("%s", "Two blanks — pick the correct pair in order.", listOf("historical / historic", "historic / historical", "historical / historical", "historic / historic"), 0, "The film recreates past Cairo (historical); its premiere was a night to remember (historic).")
                    )
                ),
                PairStep(
                    title = "Spot the trick",
                    tip = "One word is used wrongly. Find it and say why.",
                    tipArabic = "\u0643\u0644\u0645\u0629 \u0648\u0627\u062d\u062f\u0629 \u0645\u0633\u062a\u062e\u062f\u0645\u0629 \u062e\u0637\u0623 \u2014 \u0627\u0643\u0634\u0641\u0647\u0627 \u0648\u0635\u062d\u062d\u0647\u0627",
                    exercises = listOf(
                    mcq("%s", "One word is wrong. Which one — and why? \"The fall of the wall was a historical moment that changed Europe.\"", listOf("historical — a famous turning point is historic", "historic — just-about-the-past is needed", "Nothing is wrong"), 0, "A moment that changed Europe matters in history — historic."),
                    mcq("%s", "One word is wrong. Which one — and why? \"Historic research shows the street is older than the city.\"", listOf("Historic — research about the past is historical", "historical — important research is historic", "Nothing is wrong"), 0, "Research about the past — historical. It is evidence, not fame.")
                    )
                ),
                PairStep(
                    title = "Write your own",
                    tip = "Use BOTH words — one famous moment, one plain record of the past.",
                    tipArabic = "\u0627\u0643\u062a\u0628 \u062c\u0645\u0644\u062a\u0643 \u0627\u0644\u062e\u0627\u0635\u0629 \u0628\u0627\u0644\u0643\u0644\u0645\u062a\u064a\u0646 \u0645\u0639\u0627",
                    exercises = listOf(
                    write("%s", "Write your own sentence using BOTH historic and historical.", "Visiting the old citadel was historical research for my novel — and standing on its walls felt like a historic moment.")
                    )
                )
            )

        WordPairRoutine(
            id = "advice-advise",
            title = "Advice vs. Advise",
            tagline = "The noun or the verb — one letter apart in spelling, completely different in sound.",
            intro = "adviCe = the NOUN: some advice, a piece of advice. adviSe = the VERB: to advise someone. Swap test: if 'a piece of' fits before it, spell it with C.",
            introArabic = "adviCe = \u0627\u0644\u0627\u0633\u0645: \u0646\u0635\u064a\u062d\u0629 | adviSe = \u0627\u0644\u0641\u0639\u0644: \u064a\u0646\u0635\u062d \u2014 \u0625\u0630\u0627 \u0642\u0628\u0644\u0647\u0627 a piece of \u0627\u0643\u062a\u0628\u0647\u0627 \u0628\u0640 c",
            steps = listOf(
                PairStep(
                    title = "Fill the blank",
                    tip = "Decide: does the sentence need the thing (the noun) or the act of telling (the verb)?",
                    tipArabic = "\u0642\u0631\u0651\u0631: \u0647\u0644 \u0627\u0644\u062c\u0645\u0644\u0629 \u062a\u062d\u062a\u0627\u062c \u0627\u0644\u0646\u0635\u064a\u062d\u0629 \u0646\u0641\u0633\u0647\u0627 \u0623\u0645 \u0641\u0639\u0644 \u0627\u0644\u0646\u0635\u062d\u061f",
                    exercises = listOf(
                    type("pairs:advice-advise", "Fill the blank — one right spelling.", "My teacher gave me useful ____ about the exam.", "advice", "After 'gave me useful' you need the noun: advice. Swap test: 'a piece of advice' fits, so C."),
                    type("pairs:advice-advise", "Fill the blank — one right spelling.", "The lawyer will ____ you before you sign anything.", "advise", "After 'will' you need the verb: advise. Swap: 'will tell you' fits, so S."),
                    type("pairs:advice-advise", "Fill the blank — one right spelling.", "I strongly ____ booking early in summer.", "advise", "'I strongly ____' needs the verb: advise.")
                    )
                ),
                PairStep(
                    title = "Choose the natural sentence",
                    tip = "Two sentences, one small difference. Only one is standard English.",
                    tipArabic = "\u0627\u062e\u062a\u0631 \u0627\u0644\u062c\u0645\u0644\u0629 \u0627\u0644\u0637\u0628\u064a\u0639\u064a\u0629 \u2014 \u062f\u0631\u0651\u0628 \u0623\u0630\u0646\u0643",
                    exercises = listOf(
                    mcq("pairs:advice-advise", "Which sentence is right?", listOf("Can you advice me on this?", "Can you advise me on this?"), 1, "Asking someone to do the action — the verb: advise. 'Advice me' is the classic slip."),
                    mcq("pairs:advice-advise", "Which sentence is right?", listOf("She never takes my advise.", "She never takes my advice."), 0, "After 'my' you need the noun: advice. Swap: 'takes my suggestion' fits.")
                    )
                ),
                PairStep(
                    title = "The swap test",
                    tip = "Replace the blank with the meaning in brackets, then type the pair word that fits.",
                    tipArabic = "\u0627\u0633\u062a\u0628\u062f\u0644 \u0627\u0644\u0643\u0644\u0645\u0629 \u0628\u0645\u0639\u0646\u0627\u0647\u0627 \u0627\u0644\u0644\u0630\u064a \u0628\u064a\u0646 \u0627\u0644\u0642\u0648\u0633\u064a\u0646",
                    exercises = listOf(
                    type("pairs:advice-advise", "Swap test — the blank means [the suggestion itself]. Type the right spelling.", "Following his ____, we left at dawn.", "advice", "[The suggestion] fits, so the noun: advice."),
                    type("pairs:advice-advise", "Swap test — the blank means [to tell someone what to do]. Type the right spelling.", "Doctors ____ at least thirty minutes of walking a day.", "advise", "[To tell someone what to do] fits, so the verb: advise.")
                    )
                ),
                PairStep(
                    title = "Meaning in Arabic",
                    tip = "Map each English word to its exact Arabic role.",
                    tipArabic = "\u0627\u0631\u0628\u0637 \u0643\u0644 \u0643\u0644\u0645\u0629 \u0628\u0645\u0639\u0646\u0627\u0647\u0627 \u0627\u0644\u0639\u0631\u0628\u064a \u0627\u0644\u062f\u0642\u064a\u0642",
                    exercises = listOf(
                    mcq("pairs:advice-advise", "\u0646\u0635\u064a\u062d\u0629 \u062c\u064a\u0651\u062f\u0629 \u2014 which is right?", listOf("She gave me a good advice.", "She gave me good advice."), 1, "\u0644\u0627 \u062a\u0642\u0644 an advice \u2014 advice \u063a\u064a\u0631 \u0645\u0639\u062f\u0648\u062f\u0629", "\u0646\u0635\u064a\u062d\u0629 = advice"),
                    mcq("pairs:advice-advise", "\u0627\u0644\u0645\u062f\u0631\u0628 \u0646\u0635\u062d\u0646\u0627 \u0623\u0646 \u0646\u0633\u062a\u0631\u064a\u062d \u2014 which is right?", listOf("The coach advised us to rest.", "The coach advice us to rest."), 0, "\u0646\u0635\u062d = \u0627\u0644\u0641\u0639\u0644 = advised")
                    )
                ),
                PairStep(
                    title = "Both blanks, one sentence",
                    tip = "Switch between the noun and the verb inside one sentence.",
                    tipArabic = "\u0641\u0631\u0627\u063a\u0627\u0646 \u0641\u064a \u062c\u0645\u0644\u0629 \u0648\u0627\u062d\u062f\u0629 \u2014 \u062a\u062f\u0631\u064a\u0628 \u0639\u0644\u0649 \u0627\u0644\u0627\u0646\u062a\u0642\u0627\u0644 \u0627\u0644\u0633\u0631\u064a\u0639",
                    exercises = listOf(
                    mcq("pairs:advice-advise", "Two blanks — pick the correct pair in order.", listOf("advice / advise", "advise / advice", "advice / advice", "advise / advise"), 0, "'Her ____ was clear' = the noun = advice. 'so I ____ them' = the verb = advise."),
                    mcq("pairs:advice-advise", "Two blanks — pick the correct pair in order.", listOf("advises / advice", "advice / advises", "advises / advises", "advice / advice"), 0, "'The manual ____ users' = the verb = advises. 'against ____ that costs money' = the noun = advice.")
                    )
                ),
                PairStep(
                    title = "Spot the trick",
                    tip = "One word is used wrongly. Find it and say why.",
                    tipArabic = "\u0643\u0644\u0645\u0629 \u0648\u0627\u062d\u062f\u0629 \u0645\u0633\u062a\u062e\u062f\u0645\u0629 \u062e\u0637\u0623 \u2014 \u0627\u0643\u0634\u0641\u0647\u0627 \u0648\u0635\u062d\u062d\u0647\u0627",
                    exercises = listOf(
                    mcq("pairs:advice-advise", "One word is wrong. Which one — and why? \"I advise you to take his advise seriously.\"", listOf("advise — after 'his' a noun is needed: advice", "Nothing is wrong", "advise — the first word should be advice"), 0, "After 'his' you need the noun: advice. The first 'advise' (after 'I ... you to') is correctly the verb."),
                    mcq("pairs:advice-advise", "One word is wrong. Which one — and why? \"The expert advices were hard to follow.\"", listOf("advices — advice is uncountable: 'the advice was'", "expert — it should be expertise", "Nothing is wrong"), 0, "Advice has no plural — say 'the advice was' or 'the pieces of advice were'.")
                    )
                ),
                PairStep(
                    title = "Write your own",
                    tip = "Use BOTH words — one noun, one verb — in a sentence about something real.",
                    tipArabic = "\u0627\u0643\u062a\u0628 \u062c\u0645\u0644\u062a\u0643 \u0627\u0644\u062e\u0627\u0635\u0629 \u0628\u0627\u0644\u0643\u0644\u0645\u062a\u064a\u0646 \u0645\u0639\u064b\u0627",
                    exercises = listOf(
                    write("pairs:advice-advise", "Write your own sentence using BOTH advice and advise.", "My uncle advised me to save early, and that advice changed how I spend money.")
                    )
                )
            )
        ),

        WordPairRoutine(
            id = "lose-loose",
            title = "Lose vs. Loose",
            tagline = "One extra ‘o’ turns losing into something that is not tight.",
            intro = "lose = the VERB: to lose a game, lose your keys, lose weight (rhymes with 'choose'). loose = the ADJECTIVE: not tight — a loose screw, loose clothes (rhymes with 'goose').",
            introArabic = "lose = \u0627\u0644\u0641\u0639\u0644: \u064a\u062e\u0633\u0631 / \u064a\u0641\u0642\u062f | loose = \u0627\u0644\u0635\u0641\u0629: \u0641\u0636\u0641\u0627\u0636 / \u063a\u064a\u0631 \u0645\u062d\u0643\u0645 \u2014 o \u0648\u0627\u062d\u062f\u0629 = \u064a\u062e\u0633\u0631\u060c o \u0627\u062b\u0646\u062a\u0627\u0646 = \u0641\u0636\u0641\u0627\u0636",
            steps = listOf(
                PairStep(
                    title = "Fill the blank",
                    tip = "Decide: does the sentence need an action (the verb) or a description (the adjective)?",
                    tipArabic = "\u0642\u0631\u0651\u0631: \u0647\u0644 \u0627\u0644\u062c\u0645\u0644\u0629 \u062a\u062d\u062a\u0627\u062c \u0641\u0639\u0644\u064b\u0627 \u0623\u0645 \u0648\u0635\u0641\u064b\u0627\u061f",
                    exercises = listOf(
                    type("pairs:lose-loose", "Fill the blank — one right spelling.", "Be careful not to ____ your ticket before the gate.", "lose", "It is the action of no longer having it — the verb: lose."),
                    type("pairs:lose-loose", "Fill the blank — one right spelling.", "This screw is ____ — tighten it before it falls out.", "loose", "Describing the screw: not tight — the adjective: loose."),
                    type("pairs:lose-loose", "Fill the blank — one right spelling.", "If we play like this, we will ____ the final.", "lose", "The action of not winning — the verb: lose.")
                    )
                ),
                PairStep(
                    title = "Choose the natural sentence",
                    tip = "Two sentences, one small difference. Only one is standard English.",
                    tipArabic = "\u0627\u062e\u062a\u0631 \u0627\u0644\u062c\u0645\u0644\u0629 \u0627\u0644\u0637\u0628\u064a\u0639\u064a\u0629 \u2014 \u062f\u0631\u0651\u0628 \u0623\u0630\u0646\u0643",
                    exercises = listOf(
                    mcq("pairs:lose-loose", "Which sentence is right?", listOf("I don’t want to loose my progress.", "I don’t want to lose my progress."), 1, "Losing progress is an action — the verb: lose. 'Loose' would mean the progress is not tight."),
                    mcq("pairs:lose-loose", "Which sentence is right?", listOf("These jeans are too lose on me now.", "These jeans are too loose on me now."), 0, "Describing the jeans — not tight — the adjective: loose.")
                    )
                ),
                PairStep(
                    title = "The swap test",
                    tip = "Replace the blank with the meaning in brackets, then type the pair word that fits.",
                    tipArabic = "\u0627\u0633\u062a\u0628\u062f\u0644 \u0627\u0644\u0643\u0644\u0645\u0629 \u0628\u0645\u0639\u0646\u0627\u0647\u0627 \u0627\u0644\u0644\u0630\u064a \u0628\u064a\u0646 \u0627\u0644\u0642\u0648\u0633\u064a\u0646",
                    exercises = listOf(
                    type("pairs:lose-loose", "Swap test — the blank means [not tight]. Type the right spelling.", "The bolt was so ____ that the wheel wobbled.", "loose", "[Not tight] fits, so the adjective: loose."),
                    type("pairs:lose-loose", "Swap test — the blank means [to no longer have]. Type the right spelling.", "Teams that panic ____ their shape.", "lose", "[To no longer have] fits, so the verb: lose.")
                    )
                ),
                PairStep(
                    title = "Meaning in Arabic",
                    tip = "Map each English word to its exact Arabic role.",
                    tipArabic = "\u0627\u0631\u0628\u0637 \u0643\u0644 \u0643\u0644\u0645\u0629 \u0628\u0645\u0639\u0646\u0627\u0647\u0627 \u0627\u0644\u0639\u0631\u0628\u064a \u0627\u0644\u062f\u0642\u064a\u0642",
                    exercises = listOf(
                    mcq("pairs:lose-loose", "\u0642\u062f \u0646\u062e\u0633\u0631 \u0627\u0644\u0645\u0628\u0627\u0631\u0627\u0629 \u2014 which is right?", listOf("We might loose the match.", "We might lose the match."), 1, "\u064a\u062e\u0633\u0631 = \u0627\u0644\u0641\u0639\u0644 = lose", "\u064a\u062e\u0633\u0631 = \u0627\u0644\u0641\u0639\u0644 = lose"),
                    mcq("pairs:lose-loose", "\u0627\u0644\u0639\u0642\u062f\u0629 \u0641\u0636\u0641\u0627\u0636\u0629 \u2014 which is right?", listOf("The knot is loose.", "The knot is lose."), 0, "\u0641\u0636\u0641\u0627\u0636 = \u0635\u0641\u0629 = loose")
                    )
                ),
                PairStep(
                    title = "Both blanks, one sentence",
                    tip = "Switch between the verb and the adjective inside one sentence.",
                    tipArabic = "\u0641\u0631\u0627\u063a\u0627\u0646 \u0641\u064a \u062c\u0645\u0644\u0629 \u0648\u0627\u062d\u062f\u0629 \u2014 \u062a\u062f\u0631\u064a\u0628 \u0639\u0644\u0649 \u0627\u0644\u0627\u0646\u062a\u0642\u0627\u0644 \u0627\u0644\u0633\u0631\u064a\u0639",
                    exercises = listOf(
                    mcq("pairs:lose-loose", "Two blanks — pick the correct pair in order.", listOf("loose / lose", "lose / loose", "lose / lose", "loose / loose"), 0, "'Runners ____ time' = the verb = lose. 'when their shoes are ____' = the adjective = loose."),
                    mcq("pairs:lose-loose", "Two blanks — pick the correct pair in order.", listOf("lose / loose", "loose / lose", "loose / loose", "lose / lose"), 0, "'Don’t ____ the receipt' = the verb = lose. 'keep the knot ____' = the adjective = loose.")
                    )
                ),
                PairStep(
                    title = "Spot the trick",
                    tip = "One word is used wrongly. Find it and say why.",
                    tipArabic = "\u0643\u0644\u0645\u0629 \u0648\u0627\u062d\u062f\u0629 \u0645\u0633\u062a\u062e\u062f\u0645\u0629 \u062e\u0637\u0623 \u2014 \u0627\u0643\u0634\u0641\u0647\u0627 \u0648\u0635\u062d\u062d\u0647\u0627",
                    exercises = listOf(
                    mcq("pairs:lose-loose", "One word is wrong. Which one — and why? \"If you loose this file, the office can’t print it.\"", listOf("loose — an action is needed: lose", "Nothing is wrong", "print — it should be printed"), 0, "Losing the file is an action — the verb: lose. 'Loose' only describes things that are not tight."),
                    mcq("pairs:lose-loose", "One word is wrong. Which one — and why? \"My tooth feels lose after the accident.\"", listOf("lose — describing the tooth needs loose", "feels — it should be felt", "Nothing is wrong"), 0, "After 'feels' you describe the tooth — the adjective: loose.")
                    )
                ),
                PairStep(
                    title = "Write your own",
                    tip = "Use BOTH words — one verb, one adjective — in a sentence about something real.",
                    tipArabic = "\u0627\u0643\u062a\u0628 \u062c\u0645\u0644\u062a\u0643 \u0627\u0644\u062e\u0627\u0635\u0629 \u0628\u0627\u0644\u0643\u0644\u0645\u062a\u064a\u0646 \u0645\u0639\u064b\u0627",
                    exercises = listOf(
                    write("pairs:lose-loose", "Write your own sentence using BOTH lose and loose.", "If the screws stay loose, you will lose the whole shelf.")
                    )
                )
            )
        ),

        WordPairRoutine(
            id = "fewer-less",
            title = "Fewer vs. Less",
            tagline = "Can you count it? Then it takes fewer — the rule even shop signs get wrong.",
            intro = "fewer = for countable nouns you can count one by one: fewer cars, fewer mistakes. less = for uncountable quantities: less money, less traffic, less time. Exception kept simple: money, time, distance and weight take less even when you can count the units.",
            introArabic = "fewer = \u0644\u0644\u0645\u0639\u062f\u0648\u062f: \u0639\u062f\u062f \u0623\u0642\u0644 | less = \u0644\u063a\u064a\u0631 \u0627\u0644\u0645\u0639\u062f\u0648\u062f: \u0643\u0645\u064a\u0629 \u0623\u0642\u0644 \u2014 \u0627\u0630\u0627 \u062a\u0639\u062f\u0651\u0647\u0627 \u0627\u0633\u062a\u062e\u062f\u0645 fewer",
            steps = listOf(
                PairStep(
                    title = "Fill the blank",
                    tip = "Ask: is the noun something you count one by one, or a mass you measure?",
                    tipArabic = "\u0642\u0631\u0651\u0631: \u0647\u0644 \u0627\u0644\u0627\u0633\u0645 \u064a\u064f\u0639\u062f\u0651 \u0623\u0645 \u0644\u0627\u061f",
                    exercises = listOf(
                    type("pairs:fewer-less", "Fill the blank — one right word.", "The new bridge carries ____ cars every day.", "fewer", "Cars can be counted one by one — countable, so: fewer. (The famous '10 items or less' checkout sign breaks this rule.)"),
                    type("pairs:fewer-less", "Fill the blank — one right word.", "We have ____ money than we planned for.", "less", "Money is a mass, not counted one by one — uncountable, so: less."),
                    type("pairs:fewer-less", "Fill the blank — one right word.", "There are ____ students in the morning class.", "fewer", "Students are countable — fewer.")
                    )
                ),
                PairStep(
                    title = "Choose the natural sentence",
                    tip = "Two sentences, one small difference. Only one is standard English.",
                    tipArabic = "\u0627\u062e\u062a\u0631 \u0627\u0644\u062c\u0645\u0644\u0629 \u0627\u0644\u0637\u0628\u064a\u0639\u064a\u0629 \u2014 \u062f\u0631\u0651\u0628 \u0623\u0630\u0646\u0643",
                    exercises = listOf(
                    mcq("pairs:fewer-less", "Which sentence is standard English?", listOf("There were less people at the meeting.", "There were fewer people at the meeting."), 1, "People are countable — fewer. ('Less people' is the everyday slip this routine kills.)"),
                    mcq("pairs:fewer-less", "Which sentence is right?", listOf("The medicine made me feel less anxious.", "The medicine made me feel fewer anxious."), 0, "Anxious is a quality, not something you count — less.")
                    )
                ),
                PairStep(
                    title = "The swap test",
                    tip = "Replace the blank with the meaning in brackets, then type the pair word that fits.",
                    tipArabic = "\u0627\u0633\u062a\u0628\u062f\u0644 \u0627\u0644\u0643\u0644\u0645\u0629 \u0628\u0645\u0639\u0646\u0627\u0647\u0627 \u0627\u0644\u0644\u0630\u064a \u0628\u064a\u0646 \u0627\u0644\u0642\u0648\u0633\u064a\u0646",
                    exercises = listOf(
                    type("pairs:fewer-less", "Swap test — the blank means [a smaller number of]. Type the right word.", "____ flights were delayed this year than last.", "Fewer", "A smaller number of countable flights — Fewer (a capital letter is fine here)."),
                    type("pairs:fewer-less", "Swap test — the blank means [a smaller amount of]. Type the right word.", "Try to drink ____ coffee after noon.", "less", "Coffee is a mass — a smaller amount — less.")
                    )
                ),
                PairStep(
                    title = "Meaning in Arabic",
                    tip = "Map each English word to its exact Arabic role.",
                    tipArabic = "\u0627\u0631\u0628\u0637 \u0643\u0644 \u0643\u0644\u0645\u0629 \u0628\u0645\u0639\u0646\u0627\u0647\u0627 \u0627\u0644\u0639\u0631\u0628\u064a \u0627\u0644\u062f\u0642\u064a\u0642",
                    exercises = listOf(
                    mcq("pairs:fewer-less", "\u0639\u062f\u062f \u0623\u0642\u0644 \u0645\u0646 \u0627\u0644\u0633\u064a\u0627\u0631\u0627\u062a \u2014 which is right?", listOf("There are less cars on the road.", "There are fewer cars on the road."), 1, "cars \u0645\u0639\u062f\u0648\u062f\u0629 \u2192 fewer cars", "cars \u0645\u0639\u062f\u0648\u062f\u0629 \u2192 fewer cars"),
                    mcq("pairs:fewer-less", "\u0643\u0645\u064a\u0629 \u0623\u0642\u0644 \u0645\u0646 \u0627\u0644\u0645\u0627\u0644 \u2014 which is right?", listOf("I spent fewer money this month.", "I spent less money this month."), 1, "money \u063a\u064a\u0631 \u0645\u0639\u062f\u0648\u062f\u0629 \u2192 less money")
                    )
                ),
                PairStep(
                    title = "Both blanks, one sentence",
                    tip = "Switch between countable and uncountable inside one sentence.",
                    tipArabic = "\u0641\u0631\u0627\u063a\u0627\u0646 \u0641\u064a \u062c\u0645\u0644\u0629 \u0648\u0627\u062d\u062f\u0629 \u2014 \u062a\u062f\u0631\u064a\u0628 \u0639\u0644\u0649 \u0627\u0644\u0627\u0646\u062a\u0642\u0627\u0644 \u0627\u0644\u0633\u0631\u064a\u0639",
                    exercises = listOf(
                    mcq("pairs:fewer-less", "Two blanks — pick the correct pair in order.", listOf("less / fewer", "fewer / less", "fewer / fewer", "less / less"), 0, "'____ traffic' = uncountable = less. '____ accidents' = countable = fewer."),
                    mcq("pairs:fewer-less", "Two blanks — pick the correct pair in order.", listOf("fewer / less", "less / fewer", "fewer / fewer", "less / less"), 0, "'____ emails' = countable = fewer. '____ stress' = uncountable = less.")
                    )
                ),
                PairStep(
                    title = "Spot the trick",
                    tip = "One word is used wrongly. Find it and say why.",
                    tipArabic = "\u0643\u0644\u0645\u0629 \u0648\u0627\u062d\u062f\u0629 \u0645\u0633\u062a\u062e\u062f\u0645\u0629 \u062e\u0637\u0623 \u2014 \u0627\u0643\u0634\u0641\u0647\u0627 \u0648\u0635\u062d\u062d\u0647\u0627",
                    exercises = listOf(
                    mcq("pairs:fewer-less", "One word is wrong. Which one — and why? \"The app saved me less hours every week.\"", listOf("less — hours are countable: fewer hours", "saved — it should be spared", "Nothing is wrong"), 0, "Hours can be counted — fewer hours."),
                    mcq("pairs:fewer-less", "One word is wrong. Which one — and why? \"Add fewer salt to the sauce than the recipe says.\"", listOf("fewer — salt is uncountable: less salt", "Add — it should be Adding", "Nothing is wrong"), 0, "Salt is a mass — less salt.")
                    )
                ),
                PairStep(
                    title = "Write your own",
                    tip = "Use BOTH words — one countable noun, one uncountable — in a sentence about your life.",
                    tipArabic = "\u0627\u0643\u062a\u0628 \u062c\u0645\u0644\u062a\u0643 \u0627\u0644\u062e\u0627\u0635\u0629 \u0628\u0627\u0644\u0643\u0644\u0645\u062a\u064a\u0646 \u0645\u0639\u064b\u0627",
                    exercises = listOf(
                    write("pairs:fewer-less", "Write your own sentence using BOTH fewer and less.", "Working from home gives me fewer interruptions and less stress.")
                    )
                )
            )
        ),

        WordPairRoutine(
            id = "used-to-be-used-to",
            title = "Used to vs. Be Used To",
            tagline = "Same two words — one means a finished past habit, the other means comfortable with now.",
            intro = "used to + verb = a past habit that STOPPED: 'I used to smoke' (not anymore). be used to + -ing = accustomed to something, comfortable with it now: 'I am used to driving at night'. The giveaway: after 'be used to' you will find -ing or a noun.",
            introArabic = "used to + \u0641\u0639\u0644 = \u0639\u0627\u062f\u0629 \u0641\u064a \u0627\u0644\u0645\u0627\u0636\u064a \u062a\u064f\u0648\u0642\u0641\u062a | be used to + \u0641\u0639\u0644 \u0628\u0640 ing = \u0645\u0639\u062a\u0627\u062f \u0627\u0644\u0622\u0646",
            steps = listOf(
                PairStep(
                    title = "Fill the blank",
                    tip = "Ask: did the habit stop, or is the person comfortable with it now?",
                    tipArabic = "\u0642\u0631\u0651\u0631: \u0647\u0644 \u0627\u0644\u0639\u0627\u062f\u0629 \u0641\u064a \u0627\u0644\u0645\u0627\u0636\u064a \u0648\u0627\u0646\u062a\u0647\u062a\u061f \u0623\u0645 \u0627\u0644\u0645\u062a\u0639\u0627\u062f\u0644 \u0645\u0639\u062a\u0627\u062f \u0627\u0644\u0622\u0646\u061f",
                    exercises = listOf(
                    type("pairs:used-to-be-used-to", "Fill the blank — the habit stopped years ago.", "I ____ smoke, but I gave up in 2019.", "used to", "A past habit that ended — used to smoke."),
                    type("pairs:used-to-be-used-to", "Fill the blank — she is comfortable with it now.", "She is ____ driving on the left after a year in London.", "used to", "'Is ____ driving' — accustomed to it now: used to driving."),
                    type("pairs:used-to-be-used-to", "Fill the blank — a past habit, one word before 'wake'.", "He ____ to wake at five when he was a soldier.", "used", "'____ to wake' — a stopped past habit: used to wake.")
                    )
                ),
                PairStep(
                    title = "Choose the natural sentence",
                    tip = "Two sentences, one small difference. Only one matches the meaning.",
                    tipArabic = "\u0627\u062e\u062a\u0631 \u0627\u0644\u062c\u0645\u0644\u0629 \u0627\u0644\u0637\u0628\u064a\u0639\u064a\u0629 \u2014 \u062f\u0631\u0651\u0628 \u0623\u0630\u0646\u0643",
                    exercises = listOf(
                    mcq("pairs:used-to-be-used-to", "Which sentence means he has stopped?", listOf("He used to drink coffee at midnight.", "He is used to drinking coffee at midnight."), 0, "'Used to + verb' = a finished past habit. 'Is used to + -ing' = he still does it, comfortably."),
                    mcq("pairs:used-to-be-used-to", "Which sentence means she is comfortable now?", listOf("She is used to working weekends.", "She used to working weekends."), 0, "'Is used to + -ing' = accustomed. 'Used to working' without 'is' is the classic error.")
                    )
                ),
                PairStep(
                    title = "The swap test",
                    tip = "Replace the blank with the meaning in brackets, then type the form that fits.",
                    tipArabic = "\u0627\u0633\u062a\u0628\u062f\u0644 \u0627\u0644\u0643\u0644\u0645\u0629 \u0628\u0645\u0639\u0646\u0627\u0647\u0627 \u0627\u0644\u0644\u0630\u064a \u0628\u064a\u0646 \u0627\u0644\u0642\u0648\u0633\u064a\u0646",
                    exercises = listOf(
                    type("pairs:used-to-be-used-to", "Swap test — the blank means [was accustomed to]. Type the right form.", "After six months abroad, he ____ eating rice for breakfast.", "was used to", "[Was accustomed to] — be used to + -ing: was used to eating."),
                    type("pairs:used-to-be-used-to", "Swap test — the blank means [had a habit that stopped]. Type the right form.", "We ____ spend every summer by the sea.", "used to", "[A stopped habit] — used to spend.")
                    )
                ),
                PairStep(
                    title = "Meaning in Arabic",
                    tip = "Map each form to its exact Arabic meaning.",
                    tipArabic = "\u0627\u0631\u0628\u0637 \u0643\u0644 \u0635\u064a\u063a\u0629 \u0628\u0645\u0639\u0646\u0627\u0647\u0627 \u0627\u0644\u0639\u0631\u0628\u064a \u0627\u0644\u062f\u0642\u064a\u0642",
                    exercises = listOf(
                    mcq("pairs:used-to-be-used-to", "\u0643\u0627\u0646 \u064a\u062f\u062e\u0646 \u0648\u062a\u0648\u0642\u0641 \u2014 which is right?", listOf("He is used to smoking.", "He used to smoke."), 1, "\u0639\u0627\u062f\u0629 \u0645\u0627\u0636\u064a\u0629 \u0627\u0646\u062a\u0647\u062a = used to smoke", "\u0639\u0627\u062f\u0629 \u0645\u0627\u0636\u064a\u0629 \u0627\u0646\u062a\u0647\u062a = used to smoke"),
                    mcq("pairs:used-to-be-used-to", "\u0645\u0639\u062a\u0627\u062f \u0627\u0644\u0622\u0646 \u0639\u0644\u0649 \u0627\u0644\u0642\u064a\u0627\u062f\u0629 \u2014 which is right?", listOf("She used to drive on the left.", "She is used to driving on the left."), 1, "\u0645\u0639\u062a\u0627\u062f \u0627\u0644\u0622\u0646 = is used to driving")
                    )
                ),
                PairStep(
                    title = "Both blanks, one sentence",
                    tip = "Switch between the two forms inside one sentence.",
                    tipArabic = "\u0641\u0631\u0627\u063a\u0627\u0646 \u0641\u064a \u062c\u0645\u0644\u0629 \u0648\u0627\u062d\u062f\u0629 \u2014 \u062a\u062f\u0631\u064a\u0628 \u0639\u0644\u0649 \u0627\u0644\u0627\u0646\u062a\u0642\u0627\u0644 \u0627\u0644\u0633\u0631\u064a\u0639",
                    exercises = listOf(
                    mcq("pairs:used-to-be-used-to", "Two blanks — pick the correct pair in order.", listOf("used to / am used to", "am used to / used to", "used to / used to", "am used to / am used to"), 0, "'I ____ hate mornings' = a stopped habit = used to. 'Now I ____ them' = accustomed = am used to."),
                    mcq("pairs:used-to-be-used-to", "Two blanks — pick the correct pair in order.", listOf("used to live / is used to living", "is used to living / used to live", "used to live / used to living", "is used to live / used to living"), 0, "The stopped habit takes used to + verb; the current comfort takes is used to + -ing.")
                    )
                ),
                PairStep(
                    title = "Spot the trick",
                    tip = "One form is used wrongly. Find it and say why.",
                    tipArabic = "\u0643\u0644\u0645\u0629 \u0648\u0627\u062d\u062f\u0629 \u0645\u0633\u062a\u062e\u062f\u0645\u0629 \u062e\u0637\u0623 \u2014 \u0627\u0643\u0634\u0641\u0647\u0627 \u0648\u0635\u062d\u062d\u0647\u0627",
                    exercises = listOf(
                    mcq("pairs:used-to-be-used-to", "One form is wrong. Which one — and why? \"I used to waking up early now, and I love it.\"", listOf("used to — present comfort needs: am used to waking", "waking — it should be wake", "Nothing is wrong"), 0, "With 'now' and no 'be' verb it is broken — present comfort: I am used to waking up early."),
                    mcq("pairs:used-to-be-used-to", "One form is wrong. Which one — and why? \"Did she used to live here?\"", listOf("used — in questions use: use (Did she use to...?)", "here — it should be there", "Nothing is wrong"), 0, "In questions and negatives the 'd' disappears: did she use to...? / she didn't use to...")
                    )
                ),
                PairStep(
                    title = "Write your own",
                    tip = "Use BOTH forms — one stopped habit, one present comfort — in a sentence about your life.",
                    tipArabic = "\u0627\u0643\u062a\u0628 \u062c\u0645\u0644\u062a\u0643 \u0627\u0644\u062e\u0627\u0635\u0629 \u0628\u0627\u0644\u0635\u064a\u063a\u062a\u064a\u0646 \u0645\u0639\u064b\u0627",
                    exercises = listOf(
                    write("pairs:used-to-be-used-to", "Write your own sentence using BOTH used to and am/is used to.", "I used to fear public speaking, but after a year of teaching I am used to it.")
                    )
                )
            )
        ),
        ),
    )

    fun byId(id: String): WordPairRoutine? = routines.firstOrNull { it.id == id }
}
