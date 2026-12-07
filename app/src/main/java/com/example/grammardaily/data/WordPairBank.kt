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
        ),
    )

    fun byId(id: String): WordPairRoutine? = routines.firstOrNull { it.id == id }
}
