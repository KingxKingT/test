package com.example.grammardaily.data

/**
 * The mistakes almost every learner makes, collected in one place:
 * the wrong sentence, the right one, and the one-line reason.
 * Every card points at a real lesson, so one tap goes from the mistake
 * to the full teaching.
 */
data class MistakeCard(
    val wrong: String,
    val right: String,
    val why: String,
    val topicId: String
)

object MistakeBank {

    val cards: List<MistakeCard> = listOf(
        MistakeCard(
            wrong = "I have been to Paris since a year.",
            right = "I have been to Paris for a year.",
            why = "for + a length of time; since + a starting point (since 2024, since Monday).",
            topicId = "B1:present-perfect"
        ),
        MistakeCard(
            wrong = "She is knowing the answer.",
            right = "She knows the answer.",
            why = "Stative verbs like know, believe and love do not use continuous forms.",
            topicId = "B1:stative-verbs"
        ),
        MistakeCard(
            wrong = "If I would have known, I would have told you.",
            right = "If I had known, I would have told you.",
            why = "In the third conditional if-clause, use had + third form \u2014 never would have.",
            topicId = "C1:third-mixed"
        ),
        MistakeCard(
            wrong = "It\u2019s tail is long.",
            right = "Its tail is long.",
            why = "it\u2019s always means it is or it has; its is the possessive.",
            topicId = "A2:negatives"
        ),
        MistakeCard(
            wrong = "There is less cars on the road today.",
            right = "There are fewer cars on the road today.",
            why = "fewer for countable plurals (cars, people); less for uncountables (water, time).",
            topicId = "B1:quantifiers"
        ),
        MistakeCard(
            wrong = "She is a engineer.",
            right = "She is an engineer.",
            why = "Use an before a vowel SOUND \u2014 an hour too, but a university.",
            topicId = "A1:articles"
        ),
        MistakeCard(
            wrong = "I am agree with you.",
            right = "I agree with you.",
            why = "Agree is already a verb \u2014 it never needs am/is/are in front.",
            topicId = "A1:be"
        ),
        MistakeCard(
            wrong = "I didn\u2019t went to the party.",
            right = "I didn\u2019t go to the party.",
            why = "After didn\u2019t the main verb goes back to its plain form: go.",
            topicId = "A2:past-simple"
        ),
        MistakeCard(
            wrong = "She said me the truth.",
            right = "She told me the truth.",
            why = "You say something, but you tell SOMEONE: said the truth, told me.",
            topicId = "B2:reported-speech"
        ),
        MistakeCard(
            wrong = "The book what you lent me was great.",
            right = "The book that you lent me was great.",
            why = "Use that or which for things \u2014 what cannot join a relative clause here.",
            topicId = "B2:relative-clauses"
        ),
        MistakeCard(
            wrong = "I am living here since 2019.",
            right = "I have been living here since 2019.",
            why = "An action still true now, started in the past \u2192 present perfect (continuous).",
            topicId = "B1:present-perfect-continuous"
        ),
        MistakeCard(
            wrong = "He is used to play football every day.",
            right = "He used to play football every day.",
            why = "used to + verb = a past habit. be used to + -ing = be familiar with something.",
            topicId = "B1:used-to"
        ),
        MistakeCard(
            wrong = "She is very good in cooking.",
            right = "She is very good at cooking.",
            why = "good at, bad at, interested in \u2014 the small word is fixed with the adjective.",
            topicId = "B1:prepositions"
        ),
        MistakeCard(
            wrong = "Despite it was raining, we walked home.",
            right = "Although it was raining, we walked home.",
            why = "despite + noun (despite the rain); although + a full clause.",
            topicId = "B1:connectors"
        ),
        MistakeCard(
            wrong = "You are tired, isn\u2019t it?",
            right = "You are tired, aren\u2019t you?",
            why = "The tag copies the helper and the subject: are \u2192 aren\u2019t you.",
            topicId = "B1:question-tags"
        ),
        MistakeCard(
            wrong = "I want going home now.",
            right = "I want to go home now.",
            why = "want takes to + verb. like, enjoy and avoid take -ing.",
            topicId = "B1:gerunds-infinitives"
        ),
        MistakeCard(
            wrong = "Please turn off it.",
            right = "Please turn it off.",
            why = "With it/them the small word jumps after: turn it off, give it up.",
            topicId = "B2:phrasal-verbs"
        ),
        MistakeCard(
            wrong = "The window was broke by the boys.",
            right = "The window was broken by the boys.",
            why = "The passive needs be + third form: was broken, was made, was taken.",
            topicId = "B2:passive"
        ),
        MistakeCard(
            wrong = "If I will see him, I will tell him.",
            right = "If I see him, I will tell him.",
            why = "No will in the if-clause \u2014 the first conditional uses present + will.",
            topicId = "B1:conditionals-1-2"
        ),
        MistakeCard(
            wrong = "I have much friends here.",
            right = "I have many friends here.",
            why = "many + countable plural; much + uncountable (much time, much water).",
            topicId = "B1:quantifiers"
        ),
        MistakeCard(
            wrong = "She did a mistake in the report.",
            right = "She made a mistake in the report.",
            why = "mistake teams with make; do teams with favour and homework.",
            topicId = "B2:collocations"
        ),
        MistakeCard(
            wrong = "The colour of these walls are blue.",
            right = "The colour of these walls is blue.",
            why = "The subject is the colour (singular) \u2014 of these walls is extra.",
            topicId = "B1:subject-verb-agreement"
        ),
        MistakeCard(
            wrong = "I am believing you.",
            right = "I believe you.",
            why = "Believe is a state, not an action \u2014 simple form only.",
            topicId = "B1:stative-verbs"
        ),
        MistakeCard(
            wrong = "She doesn\u2019t likes tea.",
            right = "She doesn\u2019t like tea.",
            why = "The helper doesn\u2019t already carries the s \u2014 the main verb goes plain.",
            topicId = "A2:negatives"
        ),
        MistakeCard(
            wrong = "I don\u2019t know nothing.",
            right = "I don\u2019t know anything.",
            why = "One negative per verb \u2014 two make a positive.",
            topicId = "A2:negatives"
        ),
        MistakeCard(
            wrong = "She can to swim.",
            right = "She can swim.",
            why = "After can/could/must/should the verb goes plain \u2014 no to.",
            topicId = "B1:modals"
        ),
        MistakeCard(
            wrong = "He suggested to go.",
            right = "He suggested going.",
            why = "suggest takes -ing; want and decide take to + verb.",
            topicId = "C1:verb-patterns"
        ),
        MistakeCard(
            wrong = "I look forward to see you.",
            right = "I look forward to seeing you.",
            why = "After look forward to the verb wears -ing \u2014 to is a small word here, not part of to go.",
            topicId = "B2:phrasal-verbs"
        ),
        MistakeCard(
            wrong = "This is more better than that.",
            right = "This is better than that.",
            why = "Better is already comparative \u2014 never add more to it.",
            topicId = "A2:comparatives"
        ),
        MistakeCard(
            wrong = "I have 20 years.",
            right = "I am 20 years old.",
            why = "Age uses be: I am 20 years old.",
            topicId = "A1:be"
        ),
        MistakeCard(
            wrong = "Can you borrow me your pen?",
            right = "Can you lend me your pen?",
            why = "You lend TO someone; you borrow FROM someone.",
            topicId = "B2:collocations"
        ),
        MistakeCard(
            wrong = "How much brothers do you have?",
            right = "How many brothers do you have?",
            why = "Brothers you can count \u2014 many; water or time you cannot \u2014 much.",
            topicId = "A2:countable-uncountable"
        ),
        MistakeCard(
            wrong = "It was so good film.",
            right = "It was such a good film.",
            why = "Before a noun use such \u2014 and film is singular, so add a.",
            topicId = "B1:so-such"
        ),
        MistakeCard(
            wrong = "I need some advices.",
            right = "I need some advice.",
            why = "Advice is uncountable \u2014 it never wears -s.",
            topicId = "A2:countable-uncountable"
        )
    )
}
