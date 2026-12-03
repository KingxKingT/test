package com.example.grammardaily.data

data class TranslateTask(
    val topicId: String,
    val native: String,
    val english: String
)

object TranslateBank {

    // Arabic + English only for now — more languages can return later.
    val languages: List<Pair<String, String>> = listOf(
        "ar" to "Arabic"
    )

    fun languageName(code: String): String =
        languages.firstOrNull { it.first == code }?.second ?: code

    val sentences: Map<String, List<TranslateTask>> = mapOf(
        "ar" to listOf(
            TranslateTask("A2:past-simple", "\u0627\u062a\u0635\u0644\u062a \u0628\u0627\u0628\u0646 \u0639\u0645\u064a \u0623\u0645\u0633.", "Yesterday, I called my cousin."),
            TranslateTask("A2:going-to", "\u0633\u0623\u0646\u0638\u0641 \u063a\u0631\u0641\u062a\u064a \u063a\u062f\u0627.", "Tomorrow, I am going to clean my room."),
            TranslateTask("B1:present-perfect", "\u0632\u0631\u062a \u062b\u0644\u0627\u062b\u0629 \u0628\u0644\u062f\u0627\u0646.", "I have visited three countries."),
            TranslateTask("B1:conditionals-1-2", "\u0625\u0630\u0627 \u0623\u0645\u0637\u0631\u062a\u060c \u0633\u0623\u0628\u0642\u0649 \u0641\u064a \u0627\u0644\u0628\u064a\u062a.", "If it rains, I will stay home."),
            TranslateTask("B1:modals", "\u064a\u062c\u0628 \u0623\u0646 \u062a\u062a\u0648\u0642\u0641 \u0639\u0646\u062f \u0627\u0644\u0625\u0634\u0627\u0631\u0629 \u0627\u0644\u062d\u0645\u0631\u0627\u0621.", "You must stop at the red light."),
            TranslateTask("B1:connectors", "\u0643\u0646\u062a \u0645\u062a\u0639\u0628\u0627\u060c \u0644\u0630\u0644\u0643 \u0630\u0647\u0628\u062a \u0644\u0644\u0646\u0648\u0645.", "I was tired, so I went to sleep."),
            TranslateTask("B2:passive", "\u0623\u064f\u063a\u0644\u0642 \u0627\u0644\u062c\u0633\u0631 \u0628\u0633\u0628\u0628 \u0627\u0644\u0639\u0627\u0635\u0641\u0629.", "The bridge was closed by the storm."),
            TranslateTask("B2:unreal-past", "\u0623\u062a\u0645\u0646\u0649 \u0644\u0648 \u062f\u0631\u0633\u062a \u0623\u0643\u062b\u0631.", "I wish I had studied more."),
            TranslateTask("A2:past-continuous", "\u0643\u0646\u062a \u0623\u0637\u0628\u062e \u0639\u0646\u062f\u0645\u0627 \u0631\u0646 \u0627\u0644\u0647\u0627\u062a\u0641.", "I was cooking when the phone rang."),
            TranslateTask("B1:present-perfect-continuous", "\u0623\u062f\u0631\u0633 \u0627\u0644\u0644\u063a\u0629 \u0627\u0644\u0625\u0646\u062c\u0644\u064a\u0632\u064a\u0629 \u0645\u0646\u0630 \u062b\u0644\u0627\u062b \u0633\u0646\u0648\u0627\u062a.", "I have been studying English for three years."),
            TranslateTask("A2:comparatives", "\u0647\u0630\u0627 \u0627\u0644\u0643\u062a\u0627\u0628 \u0623\u0633\u0647\u0644 \u0645\u0646 \u0630\u0627\u0643.", "This book is easier than that one."),
            TranslateTask("A2:adverbs-frequency", "\u0623\u0630\u0647\u0628 \u062f\u0627\u0626\u0645\u064b\u0627 \u0625\u0644\u0649 \u0627\u0644\u0639\u0645\u0644 \u0645\u0628\u0643\u0631\u064b\u0627.", "I always go to work early."),
            TranslateTask("A2:countable-uncountable", "\u0623\u062d\u062a\u0627\u062c \u0625\u0644\u0649 \u0642\u0644\u064a\u0644 \u0645\u0646 \u0627\u0644\u0633\u0643\u0631 \u0644\u0642\u0647\u0648\u062a\u064a.", "I need a little sugar for my coffee."),
            TranslateTask("A2:prepositions-time", "\u0627\u0644\u0645\u0643\u062a\u0628 \u064a\u0641\u062a\u062d \u0641\u064a \u0627\u0644\u062b\u0627\u0645\u0646\u0629 \u0635\u0628\u0627\u062d\u064b\u0627.", "The office opens at eight in the morning."),
            TranslateTask("A2:question-forms", "\u0623\u064a\u0646 \u062a\u0639\u0645\u0644 \u0623\u062e\u0648\u0643\u061f", "Where does your brother work?"),
            TranslateTask("A2:too-enough", "\u0627\u0644\u0642\u0647\u0648\u0629 \u0633\u0627\u062e\u0646\u0629 \u062c\u062f\u064b\u0627 \u0644\u062f\u0631\u062c\u0629 \u0623\u0646 \u0644\u0627 \u0623\u0633\u062a\u0637\u064a\u0639 \u0634\u0631\u0628\u0647\u0627.", "The coffee is too hot to drink."),
            TranslateTask("A2:negatives", "\u0644\u0627 \u0623\u062d\u0628 \u0627\u0644\u0642\u0647\u0648\u0629.", "I don't like coffee."),
            TranslateTask("A2:will-future", "\u0633\u0623\u062a\u0635\u0644 \u0628\u0643 \u0627\u0644\u0644\u064a\u0644\u0629.", "I will call you tonight."),
            TranslateTask("B1:past-perfect", "\u0643\u0627\u0646\u0648\u0627 \u0642\u062f \u063a\u0627\u062f\u0631\u0648\u0627 \u0642\u0628\u0644 \u0648\u0635\u0648\u0644\u064a.", "They had already left before I arrived."),
            TranslateTask("B1:prepositions", "\u0646\u0644\u062a\u0642\u064a \u0639\u0646\u062f \u0627\u0644\u0645\u0642\u0647\u0649 \u0627\u0644\u0642\u0631\u064a\u0628 \u0645\u0646 \u0627\u0644\u0645\u062d\u0637\u0629.", "We meet at the caf\u00e9 near the station."),
            TranslateTask("B1:used-to", "\u0643\u0646\u062a \u0623\u0639\u064a\u0634 \u0641\u064a \u0627\u0644\u0642\u0627\u0647\u0631\u0629 \u0639\u0646\u062f\u0645\u0627 \u0643\u0646\u062a \u0637\u0641\u0644\u064b\u0627.", "I used to live in Cairo when I was a child."),
            TranslateTask("B1:gerunds-infinitives", "\u0642\u0631\u0631\u062a \u0623\u0646 \u0623\u062a\u0639\u0644\u0645 \u0627\u0644\u0625\u0646\u062c\u0644\u064a\u0632\u064a\u0629.", "I decided to learn English."),
            TranslateTask("B1:quantifiers", "\u0644\u064a\u0633 \u0644\u062f\u064a \u0627\u0644\u0643\u062b\u064a\u0631 \u0645\u0646 \u0627\u0644\u0648\u0642\u062a \u0627\u0644\u064a\u0648\u0645.", "I don't have much time today."),
            TranslateTask("B1:question-tags", "\u0623\u0646\u062a \u062a\u062d\u0628 \u0627\u0644\u0634\u0627\u064a\u060c \u0623\u0644\u064a\u0633 \u0643\u0630\u0644\u0643\u061f", "You like tea, don't you?"),
            TranslateTask("B1:stative-verbs", "\u0623\u0639\u0631\u0641 \u0627\u0644\u062c\u0648\u0627\u0628.", "I know the answer."),
            TranslateTask("B2:relative-clauses", "\u0627\u0644\u0631\u062c\u0644 \u0627\u0644\u0630\u064a \u064a\u062c\u0644\u0633 \u0642\u0631\u0628 \u0627\u0644\u0646\u0627\u0641\u0630\u0629 \u0637\u0628\u064a\u0628\u064a.", "The man who is sitting by the window is my doctor."),
            TranslateTask("B2:future-perfect", "\u0628\u062d\u0644\u0648\u0644 \u0627\u0644\u062c\u0645\u0639\u0629 \u0633\u0623\u0643\u0648\u0646 \u0642\u062f \u0623\u0646\u0647\u064a\u062a \u0627\u0644\u062a\u0642\u0631\u064a\u0631.", "By Friday, I will have finished the report."),
            TranslateTask("B2:reported-speech", "\u0642\u0627\u0644 \u0625\u0646\u0647 \u0645\u0634\u063a\u0648\u0644.", "He said he was busy."),
            TranslateTask("B2:phrasal-verbs", "\u0623\u062c\u0651\u0644\u062a \u0627\u0644\u0627\u062c\u062a\u0645\u0627\u0639 \u0628\u0633\u0628\u0628 \u0627\u0644\u0632\u062d\u0627\u0645.", "I put off the meeting because of the traffic."),
            TranslateTask("B1:so-such", "\u0643\u0627\u0646 \u0627\u0644\u0637\u0642\u0633 \u062c\u0645\u064a\u0644\u064b\u0627 \u0644\u062f\u0631\u062c\u0629 \u0623\u0646 \u0646\u062e\u0631\u062c \u0643\u0644 \u064a\u0648\u0645.", "The weather was so nice that we went out every day."),
        )
    )
}
