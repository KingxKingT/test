package com.example.grammardaily.data

/**
 * Paragraph check \u2014 short real-life texts with ONE planted mistake per
 * sentence. The learner fixes each sentence: transfer practice on a whole
 * text, the way company tests and real writing work.
 */
object ParagraphBank {

    data class Drill(
        val theme: String,
        val sentences: List<Triple<String, String, String>> // wrong, right, topicId
    )

    val drills: List<Drill> = listOf(
        Drill(
            "A work email",
            listOf(
                Triple(
                    "Hi Tom, I am writing to ask about the meeting on yesterday.",
                    "Hi Tom, I am writing to ask about the meeting from yesterday.",
                    "B1:prepositions"
                ),
                Triple(
                    "I have worked on the report since three days.",
                    "I have worked on the report for three days.",
                    "B1:present-perfect"
                ),
                Triple(
                    "The first draft was finish on Monday.",
                    "The first draft was finished on Monday.",
                    "B2:passive"
                ),
                Triple(
                    "Please send me your comments until Friday.",
                    "Please send me your comments by Friday.",
                    "A2:prepositions-time"
                )
            )
        ),
        Drill(
            "Weekend plans",
            listOf(
                Triple(
                    "We are going to the beach in Saturday.",
                    "We are going to the beach on Saturday.",
                    "A2:prepositions-time"
                ),
                Triple(
                    "My sister don't want to come with us.",
                    "My sister doesn't want to come with us.",
                    "A1:present-simple"
                ),
                Triple(
                    "I think it will sunny tomorrow.",
                    "I think it will be sunny tomorrow.",
                    "A2:will-future"
                ),
                Triple(
                    "She is a honest person \u2014 she told us if she can't come.",
                    "She is an honest person \u2014 she told us if she can't come.",
                    "A1:articles"
                )
            )
        ),
        Drill(
            "Last week at the office",
            listOf(
                Triple(
                    "Last week I have finished the migration project.",
                    "Last week I finished the migration project.",
                    "A2:past-simple"
                ),
                Triple(
                    "While I was testing the system, the power was going out.",
                    "While I was testing the system, the power went out.",
                    "A2:past-continuous"
                ),
                Triple(
                    "There was many tickets waiting for me.",
                    "There were many tickets waiting for me.",
                    "A1:plurals-there"
                ),
                Triple(
                    "Before I left, I have written a handover note.",
                    "Before I left, I had written a handover note.",
                    "B1:past-perfect"
                )
            )
        ),
        Drill(
            "A message to a friend",
            listOf(
                Triple(
                    "How much luggages do you take on holiday?",
                    "How much luggage do you take on holiday?",
                    "A2:countable-uncountable"
                ),
                Triple(
                    "I didn't went abroad last year.",
                    "I didn't go abroad last year.",
                    "A2:past-simple"
                ),
                Triple(
                    "I use to travel every summer when I was a student.",
                    "I used to travel every summer when I was a student.",
                    "B1:used-to"
                ),
                Triple(
                    "Next year I will to fly to Portugal with friends.",
                    "Next year I will fly to Portugal with friends.",
                    "A2:will-future"
                )
            )
        ),
        Drill(
            "Customer support reply",
            listOf(
                Triple(
                    "Please contact with me if anything is unclear.",
                    "Please contact me if anything is unclear.",
                    "B1:prepositions"
                ),
                Triple(
                    "Your order have been shipped this morning.",
                    "Your order has been shipped this morning.",
                    "B2:passive"
                ),
                Triple(
                    "It will arrive between 3 and 5 working days.",
                    "It will arrive in 3 to 5 working days.",
                    "A2:prepositions-time"
                ),
                Triple(
                    "If you will have any questions, just reply to this email.",
                    "If you have any questions, just reply to this email.",
                    "B1:conditionals-1-2"
                )
            )
        ),
        Drill(
            "Monday standup update",
            listOf(
                Triple(
                    "I am working on the login bug since Friday.",
                    "I have been working on the login bug since Friday.",
                    "B1:present-perfect-continuous"
                ),
                Triple(
                    "The bug was fix by Maria yesterday, so we can close the ticket.",
                    "The bug was fixed by Maria yesterday, so we can close the ticket.",
                    "B2:passive"
                ),
                Triple(
                    "She said she will send the patch today.",
                    "She said she would send the patch today.",
                    "B2:reported-speech"
                ),
                Triple(
                    "There is two open questions for the design team.",
                    "There are two open questions for the design team.",
                    "A1:plurals-there"
                )
            )
        )
    )
}
