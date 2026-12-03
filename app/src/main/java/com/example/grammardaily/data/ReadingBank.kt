package com.example.grammardaily.data

/**
 * Short readings where the lesson's rule appears naturally in the wild,
 * followed by one "did you notice it" question. Bridges knowing the rule
 * and recognizing it in real English.
 */
object ReadingBank {

    data class Reading(
        val topicId: String,
        val title: String,
        val story: List<String>,
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val why: String
    )

    private val all = listOf(
        Reading(
            "A1:present-simple",
            "Nadia's morning",
            listOf(
                "Nadia wakes up at six every morning.",
                "She drinks tea and reads the news.",
                "Her brother never wakes up before eight.",
                "He always runs to the bus stop."
            ),
            "Which sentence shows a habit (something happens again and again)?",
            listOf(
                "Nadia wakes up at six every morning.",
                "The news is interesting today.",
                "Her tea is hot.",
                "The bus stop is near."
            ),
            0,
            "Every morning + a plain verb = a habit. That is the present simple doing its job."
        ),
        Reading(
            "A2:past-simple",
            "The cancelled flight",
            listOf(
                "Last Thursday, Marco flew to Berlin for a client meeting.",
                "The flight was delayed twice, so he arrived at midnight.",
                "He didn't complain \u2014 he just rebooked his hotel.",
                "The next day, the meeting went very well."
            ),
            "Which time words in the story tell you this is finished past time?",
            listOf(
                "Last Thursday, twice, at midnight, the next day",
                "Every day, usually, often",
                "Tomorrow, soon, later",
                "Now, at the moment, still"
            ),
            0,
            "Finished past time walks with past-simple signals: last Thursday, yesterday, in 2019."
        ),
        Reading(
            "B1:present-perfect",
            "Two colleagues in the kitchen",
            listOf(
                "Anna has worked at the company for six years.",
                "She has never missed a deadline.",
                "Ben has just joined the design team.",
                "\u201cHave you seen the new office plan?\u201d she asked him."
            ),
            "Why does the story say has worked and not worked?",
            listOf(
                "Because the situation connects the past to now \u2014 she still works there",
                "Because it happened last week and is over",
                "Because Anna is telling a story about yesterday",
                "Because the sentence is a question"
            ),
            0,
            "Present perfect = past action with a bridge to now. for six years + still true."
        ),
        Reading(
            "B1:conditionals-1-2",
            "The refund email",
            listOf(
                "Dear Mr. Okafor, if you send the receipt, we will process the refund today.",
                "If we processed refunds without receipts, we would lose money every week.",
                "So: if you have the receipt, send it \u2014 and the money comes back.",
                "Kind regards, Support Team"
            ),
            "Which sentence talks about an unreal, imaginary situation?",
            listOf(
                "If we processed refunds without receipts, we would lose money every week.",
                "If you send the receipt, we will process the refund today.",
                "Send it \u2014 and the money comes back.",
                "Kind regards, Support Team"
            ),
            0,
            "If + past simple + would = imaginary/unreal. If + present + will = real and possible."
        ),
        Reading(
            "B2:passive",
            "Release notes",
            listOf(
                "Version 4.2 was released last night.",
                "Three bugs were found by the QA team and fixed within an hour.",
                "The update will be rolled out to all users by Friday.",
                "No action is required from you."
            ),
            "Why do the writers prefer the passive voice here?",
            listOf(
                "Because the action and the result matter more than who did it",
                "Because the QA team wants credit",
                "Because passive is shorter in every sentence",
                "Because the notes are written in the past only"
            ),
            0,
            "Passive puts the important thing first: the release, the bugs, the update \u2014 not the people."
        ),
        Reading(
            "B2:reported-speech",
            "What Maria said",
            listOf(
                "On Monday, Maria said: \u201cI will finish the report tomorrow.\u201d",
                "On Tuesday, Ben told the team that Maria would finish the report that day.",
                "He added that she had already sent the draft.",
                "Everyone relaxed."
            ),
            "In Ben's sentence, will became would. Why?",
            listOf(
                "Because reported speech steps the tense back when the moment of speaking moves to the past",
                "Because Maria changed her plans",
                "Because would is more polite than will",
                "Because the report was finished"
            ),
            0,
            "When you report later, tenses step back: will \u2192 would, tomorrow \u2192 that day."
        ),
        Reading(
            "C1:inversion",
            "The annual review",
            listOf(
                "Rarely does a candidate impress the whole panel.",
                "Not only did she answer every question, but she also challenged our assumptions politely.",
                "Hardly had the interview ended when the offers were drafted.",
                "Seldom have we made a decision this fast."
            ),
            "What happens to the word order after Rarely, Not only and Hardly?",
            listOf(
                "The subject and the auxiliary verb swap places (does a candidate, did she)",
                "The verb moves to the end of the sentence",
                "The sentence becomes a question",
                "Nothing changes"
            ),
            0,
            "Negative adverbials at the front force inversion \u2014 formal, emphatic, very C1."
        ),
        Reading(
            "A2:will-future",
            "The weather app",
            listOf(
                "Tomorrow will be cloudy in the morning.",
                "The rain will stop by noon, according to the forecast.",
                "I think it will be a good day for a walk.",
                "Don't worry \u2014 I'll take an umbrella just in case."
            ),
            "Which sentence uses will for a decision made right now (not a prediction)?",
            listOf(
                "Don't worry \u2014 I'll take an umbrella just in case.",
                "Tomorrow will be cloudy in the morning.",
                "The rain will stop by noon.",
                "I think it will be a good day."
            ),
            0,
            "Predictions use will + be/seem. Instant decisions use the short 'll: I'll take one."
        ),
        Reading(
            "B1:used-to",
            "The village that changed",
            listOf(
                "My grandfather used to walk two hours to school.",
                "There didn't use to be electricity in his village.",
                "Now every house has internet.",
                "Children there no longer walk long distances \u2014 they used to, but times changed."
            ),
            "What does used to walk tell us?",
            listOf(
                "A past habit that is not true anymore",
                "Something he is still doing today",
                "Something he wanted to do but never did",
                "A habit he keeps every week"
            ),
            0,
            "used to + verb = a past habit or state that has stopped. Now + present shows the change."
        ),
        Reading(
            "A1:be-questions",
            "At the hotel desk",
            listOf(
                "\u201cIs breakfast included?\u201d the guest asked.",
                "\u201cYes, it is. Are you here for the conference?\u201d",
                "\u201cNo, I'm not. Where is the lift, please?\u201d",
                "\u201cIt's on the second floor \u2014 and so is the gym.\u201d"
            ),
            "How do the guests and the clerk build their yes/no questions?",
            listOf(
                "They put am/is/are at the front: Is it...? Are you...?",
                "They add do or does at the front",
                "They raise their voice at the end",
                "They use what and where"
            ),
            0,
            "With be, the question is just a flip: You are here \u2192 Are you here?"
        )
    )

    fun forTopic(topicId: String): Reading? = all.firstOrNull { it.topicId == topicId }
}
