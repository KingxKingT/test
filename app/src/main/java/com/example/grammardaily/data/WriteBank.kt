package com.example.grammardaily.data

data class WriteTask(
    val starter: String,
    val example: String
)

object WriteBank {
    val tasks: Map<String, List<WriteTask>> = mapOf(
        "A1:articles" to listOf(
            WriteTask(
                "Write about something in your room. Start with: there is ",
                "There is an old chair next to the window."
            ),
            WriteTask(
                "Write about your city. Start with: my city has ",
                "My city has a big park and an old market."
            ),
            WriteTask(
                "Write about a meal you love and why. Start with: the ",
                "The bread here is fresh because the bakery opens at five."
            )
        ),
        "A1:be" to listOf(
            WriteTask(
                "Write a true sentence about you or a friend. Start with: my ",
                "My brother is a teacher, and we are very close."
            ),
            WriteTask(
                "Describe a friend in one honest line. Start with: my friend ",
                "My friend is very kind, but she is always late."
            ),
            WriteTask(
                "Say where your family is from. Start with: we ",
                "We are from the north, and our town is small."
            )
        ),
        "A1:plurals-there" to listOf(
            WriteTask(
                "Write what is in your kitchen. Start with: there are ",
                "There are two apples and some milk in the fridge."
            ),
            WriteTask(
                "Write what is missing from your kitchen. Start with: in my kitchen, there is no ",
                "In my kitchen, there is no sugar, but there are three cups."
            ),
            WriteTask(
                "Count something you own. Start with: I have ",
                "I have two pairs of shoes and many old books."
            )
        ),
        "A1:present-simple" to listOf(
            WriteTask(
                "Write your morning. Start with: every morning, I ",
                "Every morning, I wake up at seven and make tea."
            ),
            WriteTask(
                "Write what a person in your family does every day. Start with: he ",
                "He works at a shop, and he closes at eight."
            ),
            WriteTask(
                "Write what you never do on Sundays. Start with: on sundays, I ",
                "On Sundays, I never wake up early."
            )
        ),
        "A2:comparatives" to listOf(
            WriteTask(
                "Compare two things you know. Start with: my phone is ",
                "My phone is cheaper than my laptop, but the laptop is better for films."
            ),
            WriteTask(
                "Compare your town with a town nearby. Start with: my town is ",
                "My town is smaller, but the streets are cleaner."
            ),
            WriteTask(
                "Compare you now with you five years ago. Start with: today I am ",
                "Today I am calmer than I was five years ago."
            )
        ),
        "A2:going-to" to listOf(
            WriteTask(
                "Write your plans for tomorrow. Start with: tomorrow, I am going to ",
                "Tomorrow, I am going to clean my desk and call my grandmother."
            ),
            WriteTask(
                "Write your plans for the weekend. Start with: this weekend, we are going to ",
                "This weekend, we are going to visit the lake if the weather is good."
            ),
            WriteTask(
                "Write one thing you decided to stop doing. Start with: I am not going to ",
                "I am not going to check my phone at dinner anymore."
            )
        ),
        "A2:past-simple" to listOf(
            WriteTask(
                "Write what you did yesterday. Start with: yesterday, I ",
                "Yesterday, I called my cousin and played football."
            ),
            WriteTask(
                "Write two things that went wrong last week. Start with: last week, ",
                "Last week, I lost my keys and missed the bus."
            ),
            WriteTask(
                "Write about your last birthday. Start with: on my birthday, we ",
                "On my birthday, we cooked together and told old stories."
            )
        ),
        "A1:present-continuous" to listOf(
            WriteTask(
                "Write what is happening in your home right now. Start with: I am ",
                "I am sitting by the window, and my mother is cooking."
            ),
            WriteTask(
                "Write what the people around you are doing at this moment. Start with: my neighbours ",
                "My neighbours are arguing about a parking space."
            ),
            WriteTask(
                "Describe a photo you took this week. Start with: in the photo, I ",
                "In the photo, I am laughing at something silly."
            )
        ),
        "B1:conditionals-1-2" to listOf(
            WriteTask(
                "Write one real plan and one dream. Start with: if it rains, ",
                "If it rains, we will stay in. If I had a garden, I would grow peppers."
            ),
            WriteTask(
                "Write comfort for a friend with a problem. Start with: if you rest, ",
                "If you rest, you will feel better. If you talked to her, she would understand."
            ),
            WriteTask(
                "Write one possible future and one impossible one. Start with: if I win, ",
                "If I win, I will travel slowly. If I were rich, I would buy my mother a house."
            )
        ),
        "B1:connectors" to listOf(
            WriteTask(
                "Connect two true things about your day. Start with: I was tired, but ",
                "I was tired, but I finished the report because tomorrow is the deadline."
            ),
            WriteTask(
                "Say one thing happened despite another. Start with: although I was busy, ",
                "Although I was busy, I called my grandmother because I miss her."
            ),
            WriteTask(
                "Chain three events with so and because. Start with: the bus was late, so ",
                "The bus was late, so I walked, because the traffic was worse than ever."
            )
        ),
        "B1:future-forms" to listOf(
            WriteTask(
                "Write one fixed plan and one guess. Start with: I am meeting ",
                "I am meeting Sam at six. I think the bus will be late."
            ),
            WriteTask(
                "Write what you will not do tonight, plus one guess. Start with: tonight, I am not ",
                "Tonight, I am not working late. I think my friends will call."
            ),
            WriteTask(
                "Write a promise and a guess about next month. Start with: next month, I will ",
                "Next month, I will save money, and I believe prices will rise."
            )
        ),
        "B1:gerunds-infinitives" to listOf(
            WriteTask(
                "Write what you enjoy and what you want. Start with: I like ",
                "I like swimming, but I want to learn tennis."
            ),
            WriteTask(
                "Write a plan and what blocks it. Start with: I want to ",
                "I want to start running again, but I do not feel like waking up early."
            ),
            WriteTask(
                "Write what you avoid and why. Start with: I avoid ",
                "I avoid arguing at night because sleeping angry is worse."
            )
        ),
        "B1:modals" to listOf(
            WriteTask(
                "Write two house rules, one gentle and one strict. Start with: you ",
                "You should open the windows every day. You must not smoke inside."
            ),
            WriteTask(
                "Write advice to your younger self. Start with: you should ",
                "You should worry less, and you must not leave school."
            ),
            WriteTask(
                "Write what is allowed where you live. Start with: here, you ",
                "Here, you can park at night, but you must not make noise after ten."
            )
        ),
        "B1:present-perfect" to listOf(
            WriteTask(
                "Write about your life, with no day named. Start with: I have ",
                "I have visited five countries, but I have never seen the sea."
            ),
            WriteTask(
                "Write about something brand new in your life, with no date. Start with: I have just ",
                "I have just started a new job, and my desk is still empty."
            ),
            WriteTask(
                "Write the news about a friend. Start with: she has ",
                "She has moved to Berlin, and she has already found a flat."
            )
        ),
        "B1:question-tags" to listOf(
            WriteTask(
                "Write two small checks you would ask a friend. Start with: you are coming, ",
                "You are coming, are not you? She works there, does not she?"
            ),
            WriteTask(
                "Check the weather and a plan. Start with: it is hot today, ",
                "It is hot today, is not it? We are still meeting at seven, are not we?"
            ),
            WriteTask(
                "Check the news about a friend's week. Start with: your interview went well, ",
                "Your interview went well, did not it? You start on Monday, do not you?"
            )
        ),
        "B1:used-to" to listOf(
            WriteTask(
                "Write how your life changed. Start with: I used to ",
                "I used to be shy, but now I talk to strangers every day."
            ),
            WriteTask(
                "Write about an old habit that is gone. Start with: I did not use to ",
                "I did not use to like coffee, but now I drink two cups."
            ),
            WriteTask(
                "Write how your town used to be. Start with: my town used to ",
                "My town used to be quiet, but now the traffic never stops."
            )
        ),
        "B2:conditionals-advanced" to listOf(
            WriteTask(
                "Build one long sentence about a past choice. Start with: if I had left earlier, ",
                "If I had left earlier, I would not have missed the train, and I would be home now."
            ),
            WriteTask(
                "Warn a friend who almost signed a bad contract. Start with: if you had not checked ",
                "If you had not checked the contract, you would have lost the deposit."
            ),
            WriteTask(
                "One job choice, two lives. Start with: if I had taken that job, ",
                "If I had taken that job, I would not be living here, and I would never have met you."
            )
        ),
        "B2:future-perfect" to listOf(
            WriteTask(
                "Write where you will be by next year. Start with: by next year, I will have ",
                "By next year, I will have finished my studies and moved to a new city."
            ),
            WriteTask(
                "Write what will be done by the end of this month. Start with: by the end of this month, I will have ",
                "By the end of this month, I will have read four books and saved some money."
            ),
            WriteTask(
                "Write what will be done before a small person grows up. Start with: by the time my cousin starts school, I will have ",
                "By the time my cousin starts school, I will have finished my course and found work."
            )
        ),
        "B2:modals-deduction" to listOf(
            WriteTask(
                "Guess about a friend who is not answering. Start with: he ",
                "He must be at work, because his bike is gone. He cannot be at home; the lights are off."
            ),
            WriteTask(
                "A note appeared on your door. Work out who left it. Start with: the note ",
                "The note must be from my neighbour; it cannot be from the postman, because he never writes."
            ),
            WriteTask(
                "Someone has eaten the cake. Say who. Start with: it ",
                "It must have been my brother; he cannot have been at his friend's house."
            )
        ),
        "B2:passive" to listOf(
            WriteTask(
                "Describe how something gets done where you work or study. Start with: every morning, the emails ",
                "Every morning, the emails are checked by the manager, and new tasks are sent out."
            ),
            WriteTask(
                "Write how your favourite dish is made. Start with: in my country, this dish ",
                "In my country, this dish is cooked slowly, and it is served with rice."
            ),
            WriteTask(
                "Write a news line you might read, in the passive. Start with: the bridge ",
                "The bridge was closed last night after the storm, and it will be repaired next week."
            )
        ),
        "B2:past-narrative" to listOf(
            WriteTask(
                "Tell a small story in the past. Start with: I was walking ",
                "I was walking home when I saw a fox; it had crossed the road and was watching me."
            ),
            WriteTask(
                "Write a story with a surprise. Start with: I had just closed the door when ",
                "I had just closed the door when my phone rang from inside the flat."
            ),
            WriteTask(
                "Write about a journey that almost went wrong. Start with: we were driving ",
                "We were driving home when the rain started; by the time we saw the river, it had covered the road."
            )
        ),
        "B2:relative-clauses" to listOf(
            WriteTask(
                "Describe a person in one connected sentence. Start with: the woman ",
                "The woman who lives next door, whose dog barks all night, is a nurse."
            ),
            WriteTask(
                "Describe a place in one connected sentence. Start with: the cafe ",
                "The cafe where we first met, which is near the station, has closed."
            ),
            WriteTask(
                "Describe an object you love in one sentence. Start with: the jacket ",
                "The jacket that I bought in Istanbul, which was too expensive, is still my favourite."
            )
        ),
        "B2:reported-speech" to listOf(
            WriteTask(
                "Repeat what someone told you. Start with: yesterday, she told me ",
                "Yesterday, she told me that she would call me the next day."
            ),
            WriteTask(
                "Report a promise someone made you. Start with: he promised me that ",
                "He promised me that he would help me move the next weekend."
            ),
            WriteTask(
                "Report a question someone asked you. Start with: she asked me whether ",
                "She asked me whether I had seen her keys that morning."
            )
        ),
        "B2:unreal-past" to listOf(
            WriteTask(
                "Write one small regret. Start with: I wish I ",
                "I wish I had said sorry, because then she would not have left."
            ),
            WriteTask(
                "Write what you wish you had done sooner. Start with: I wish I had ",
                "I wish I had listened to my father, because he was right about the job."
            ),
            WriteTask(
                "Write a wish with if only. Start with: if only we ",
                "If only we had taken the earlier train; we would not have missed her."
            )
        ),
        "C1:cleft" to listOf(
            WriteTask(
                "Put the surprising part first. Start with: what surprised me ",
                "What surprised me was how quickly she adapted; it was her calm attitude that helped most."
            ),
            WriteTask(
                "Point at the one frightening thing. Start with: it was the silence ",
                "It was the silence that frightened me; all I wanted was a normal evening."
            ),
            WriteTask(
                "Explain your reason, front-loaded. Start with: the reason I stayed ",
                "The reason I stayed was the students; what they taught me was patience."
            )
        ),
        "C1:inversion" to listOf(
            WriteTask(
                "Start with a negative word for strong style. Start with: never ",
                "Never had I seen such silence; only then did I understand."
            ),
            WriteTask(
                "Start with a rare-event word, inverted. Start with: rarely ",
                "Rarely does a week pass without a new idea; not once have I been bored."
            ),
            WriteTask(
                "Start with only after, inverted. Start with: only after ",
                "Only after the meeting did I understand him; hardly had we sat down when the news arrived."
            )
        ),
        "C1:participle-clauses" to listOf(
            WriteTask(
                "Shrink a long sentence into a short one. Start with: walking home, ",
                "Walking home, I met my boss; tired as I was, I smiled anyway."
            ),
            WriteTask(
                "Start with having done something. Start with: having read the report, ",
                "Having read the report, she called a meeting; the decision, having been delayed twice, could not wait."
            ),
            WriteTask(
                "Start with a built/made description. Start with: built in 1890, ",
                "Built in 1890, the house leaned slightly, its windows rattling in the wind."
            )
        ),
        "C1:third-mixed" to listOf(
            WriteTask(
                "Mix a past cause with the present result. Start with: if I had studied ",
                "If I had studied law, I would be a lawyer today, and I would have saved years."
            ),
            WriteTask(
                "Invert the if for style. Start with: had she known ",
                "Had she known the cost, she would not have signed, and today she would still own her shop."
            ),
            WriteTask(
                "A storm changes everything, past and present. Start with: if the storm had not come, ",
                "If the storm had not come, the harvest would have been fine, and we would not be borrowing money now."
            )
        ),
        "B1:quantifiers" to listOf(
            WriteTask(
                "Write about your week with countable things. Start with: this week, I had many ",
                "This week, I had many small problems, but I had little time to worry about them."
            ),
            WriteTask(
                "Write honestly about your time or money. Start with: I don\u2019t have much ",
                "I don\u2019t have much free time, but I have a lot of energy."
            ),
            WriteTask(
                "Compare two rooms in your home. Start with: my kitchen has ",
                "My kitchen has a lot of light, but the bedroom has little space."
            )
        ),
        "B1:prepositions" to listOf(
            WriteTask(
                "Write what your plans depend on. Start with: my plans depend on ",
                "My plans depend on the weather and on how much sleep I get."
            ),
            WriteTask(
                "Write one talent and one struggle. Start with: I am good at ",
                "I am good at cooking, but I am terrible at singing."
            ),
            WriteTask(
                "Write who or what you are waiting for these days. Start with: these days, I am waiting for ",
                "These days, I am waiting for an answer about the job."
            )
        ),
        "B1:articles-deep" to listOf(
            WriteTask(
                "Describe your street using a, the and no word. Start with: there is ",
                "There is a bakery at the corner; the smell reaches our flat, and tourists love the street."
            ),
            WriteTask(
                "Write what you love in general, with no word. Start with: I love ",
                "I love old films and quiet mornings."
            ),
            WriteTask(
                "Tell a small first-time story. Start with: yesterday I saw a ",
                "Yesterday I saw a fox in the garden; the fox was not afraid of me."
            )
        ),
        "B2:phrasal-verbs" to listOf(
            WriteTask(
                "Write a promise about something you are stopping. Start with: I am giving up ",
                "I am giving up late nights, because mornings are better without them."
            ),
            WriteTask(
                "Write about the last time something finished unexpectedly. Start with: we ran out of ",
                "We ran out of milk on Sunday, and the shops were closed."
            ),
            WriteTask(
                "Write who cares for whom in your family. Start with: in my family, ",
                "In my family, my aunt looks after my grandmother, and nobody ever gives up on her."
            )
        ),
        "A2:past-continuous" to listOf(
            WriteTask(
                "Write what you were doing at eight this morning. Start with: at eight this morning, I was ",
                "At eight this morning, I was making coffee and half listening to the news."
            ),
            WriteTask(
                "Write a small scene with one interruption. Start with: while I was ",
                "While I was watering the plants, a neighbor stopped by for a chat."
            ),
            WriteTask(
                "Write what a family member was doing when you came home. Start with: when I came home, ",
                "When I came home, my father was fixing the old radio in the kitchen."
            )
        ),
        "A2:will-future" to listOf(
            WriteTask(
                "Make a promise for this week. Start with: this week I will ",
                "This week I will call my grandmother every evening."
            ),
            WriteTask(
                "Predict tomorrow's weather in your town. Start with: tomorrow it will ",
                "Tomorrow it will be sunny, so I will walk to work."
            ),
            WriteTask(
                "Offer to help someone. Start with: do not worry, ",
                "Don't worry, I will carry the heavy box for you."
            )
        ),
        "B1:present-perfect-continuous" to listOf(
            WriteTask(
                "Write how long you have done a hobby. Start with: I have been ",
                "I have been playing chess since last winter, and I still lose a lot."
            ),
            WriteTask(
                "Write why someone looks tired. Start with: he looks tired because ",
                "He looks tired because he has been driving all night."
            ),
            WriteTask(
                "Ask a friend about their new life. Start with: how long have you been ",
                "How long have you been living in your new flat?"
            )
        ),
        "C1:verb-patterns" to listOf(
            WriteTask(
                "Write about a time you insisted on something. Start with: I insisted on ",
                "I insisted on paying for my own ticket, even though it was a gift."
            ),
            WriteTask(
                "Write about something that stops you working. Start with: nothing prevents me from ",
                "Nothing prevents me from working late when a deadline is close."
            ),
            WriteTask(
                "Write about something you succeeded in doing. Start with: last year I succeeded in ",
                "Last year I succeeded in running a full ten kilometers."
            )
        ),
        "C1:ellipsis" to listOf(
            WriteTask(
                "Write a chat where you agree with a friend. Start with: A: I love weekends. B: ",
                "A: I love weekends. B: So do I \u2014 two whole days of nothing planned."
            ),
            WriteTask(
                "Write a reply agreeing with something negative. Start with: A: I can't cook. B: ",
                "A: I can't cook. B: Neither can I, so we should order pizza."
            ),
            WriteTask(
                "Write a short answer that replaces a whole sentence. Start with: will you join us? ",
                "Will you join us? I think so, if the meeting ends early."
            )
        ),
        "C1:discourse-linkers" to listOf(
            WriteTask(
                "Write one sentence linking two advantages. Start with: the course is online; furthermore, ",
                "The course is online; furthermore, it costs less than half of a classroom."
            ),
            WriteTask(
                "Write about the result of something. Start with: the app went free; consequently, ",
                "The app went free; consequently, thousands of new learners joined."
            ),
            WriteTask(
                "Write about something that happened against the odds. Start with: the odds were against us; nonetheless, ",
                "The odds were against us; nonetheless, we finished the project on time."
            )
        ),
        "A2:negatives" to listOf(
            WriteTask(
                "Write about a food you never eat. Start with: i don\u2019t eat ",
                "I don\u2019t eat fast food because my mother cooks better."
            ),
            WriteTask(
                "Write what a friend never does. Start with: she doesn\u2019t ",
                "She doesn\u2019t drink coffee, but she loves tea."
            ),
            WriteTask(
                "Write something you did not do last weekend. Start with: we didn\u2019t ",
                "We didn\u2019t go out because it rained all day."
            )
        ),
        "B1:subject-verb-agreement" to listOf(
            WriteTask(
                "Describe your family with one true sentence. Start with: my family ",
                "My family is big, but we all live close together."
            ),
            WriteTask(
                "Write about something a person you know does every day. Start with: my friend ",
                "My friend works at a hospital and walks there every morning."
            ),
            WriteTask(
                "Use the box-of-chocolates trick: subject + of + plural + verb. Start with: the cost of ",
                "The cost of new phones keeps rising every year."
            )
        ),
        "B1:stative-verbs" to listOf(
            WriteTask(
                "Write what you know about a good friend. Start with: i know ",
                "I know she hates surprises, so I always call first."
            ),
            WriteTask(
                "Write something you want this year. Start with: i want ",
                "I want a quieter room where I can study properly."
            ),
            WriteTask(
                "Write what something belongs to or means. Start with: this ",
                "This old photo belongs to my grandfather and means a lot to us."
            )
        ),
        "B2:collocations" to listOf(
            WriteTask(
                "Write about a choice you made. Start with: last week i made ",
                "Last week I made a decision to wake up at six every day."
            ),
            WriteTask(
                "Ask for help politely. Start with: could you do ",
                "Could you do me a favour and check this message before I send it?"
            ),
            WriteTask(
                "Describe weather or traffic with heavy. Start with: there was heavy ",
                "There was heavy traffic on the bridge, so we took the train instead."
            )
        ),
        "C1:hedging" to listOf(
            WriteTask(
                "Make a careful claim about learning. Start with: learners tend to ",
                "Learners tend to forget new words unless they meet them again within a week."
            ),
            WriteTask(
                "Soften an opinion about your city. Start with: living here may ",
                "Living here may be expensive, but it tends to save time on travel."
            ),
            WriteTask(
                "Report a careful result. Start with: the results suggest that ",
                "The results suggest that short daily practice is somewhat better than one long session."
            )
        ),
        "C1:nominalization" to listOf(
            WriteTask(
                "Turn a verb into a noun decision. Start with: the decision to ",
                "The decision to move abroad changed the way our family talks."
            ),
            WriteTask(
                "Write about a failure politely. Start with: the failure of ",
                "The failure of the first plan taught us to test smaller ideas."
            ),
            WriteTask(
                "Describe an analysis result. Start with: the analysis of ",
                "The analysis of the survey shows that most students study late at night."
            )
        ),
        "A1:pronouns" to listOf(
            WriteTask(
                "Describe your family with he and she. Start with: my mother ",
                "My mother works in a hospital, and she loves her job."
            ),
            WriteTask(
                "Write about you and a friend. Start with: my friend and I ",
                "My friend and I play football together every weekend."
            ),
            WriteTask(
                "Say who you help. Start with: I help ",
                "I help him with his English, and he helps me with maths."
            )
        ),
        "A2:question-forms" to listOf(
            WriteTask(
                "Ask about a friend's new job. Start with: where does ",
                "Where does your sister work now?"
            ),
            WriteTask(
                "Ask about the past. Start with: what did ",
                "What did you do last weekend?"
            ),
            WriteTask(
                "Ask about a plan. Start with: are you ",
                "Are you going to visit your family this summer?"
            )
        ),
        "A2:prepositions-time" to listOf(
            WriteTask(
                "Write your morning with clock times. Start with: I wake up at ",
                "I wake up at seven in the morning and start work at nine."
            ),
            WriteTask(
                "Describe your weekend days. Start with: on Saturdays ",
                "On Saturdays I visit my grandmother in the afternoon."
            ),
            WriteTask(
                "Write about a month or season. Start with: in ",
                "In December my whole family comes together for the holidays."
            )
        ),
        "A2:adverbs-frequency" to listOf(
            WriteTask(
                "Describe your week honestly. Start with: I usually ",
                "I usually cook dinner at home, but I sometimes eat out on Fridays."
            ),
            WriteTask(
                "Write about someone's habits. Start with: my father always ",
                "My father always reads the news before breakfast."
            ),
            WriteTask(
                "Write about something you never do. Start with: I never ",
                "I never drink coffee late at night because I cannot sleep."
            )
        ),
        "A2:too-enough" to listOf(
            WriteTask(
                "Complain politely about a problem. Start with: this soup is too ",
                "This soup is too salty, so I cannot eat it."
            ),
            WriteTask(
                "Describe when something is just right. Start with: the room is ",
                "The room is big enough for all of us."
            ),
            WriteTask(
                "Explain why you cannot do something. Start with: I am not ",
                "I am not tall enough to reach the top shelf."
            )
        ),
        "B1:past-perfect" to listOf(
            WriteTask(
                "Tell a story about arriving late. Start with: when I got to the station ",
                "When I got to the station, the train had already left."
            ),
            WriteTask(
                "Explain a misunderstanding. Start with: she was upset because ",
                "She was upset because nobody had told her about the meeting."
            ),
            WriteTask(
                "Look back after a trip. Start with: by the time we returned ",
                "By the time we returned, the guests had gone home."
            )
        ),
        "A1:imperatives" to listOf(
            WriteTask(
                "Give a friendly order. Start with: open ",
                "Open the window \u2014 it is hot in here."
            ),
            WriteTask(
                "Warn someone kindly. Start with: don't ",
                "Don't touch the wet paint."
            ),
            WriteTask(
                "Make a polite request. Start with: please ",
                "Please bring your book tomorrow."
            )
        ),
        "A1:possessives" to listOf(
            WriteTask(
                "Say whose thing it is. Start with: this is ",
                "This is my sister's bike."
            ),
            WriteTask(
                "Describe a family member's job. Start with: my ",
                "My mother's shop opens at eight."
            ),
            WriteTask(
                "Write about a friend's dream. Start with: my friend's ",
                "My friend's dream is to open a caf\u00e9."
            )
        ),
        "A2:conjunctions" to listOf(
            WriteTask(
                "Join two likes with and. Start with: I like ",
                "I like reading and cooking on quiet Sundays."
            ),
            WriteTask(
                "Give a reason with because. Start with: I stayed home because ",
                "I stayed home because I was not feeling well."
            ),
            WriteTask(
                "Show a result with so. Start with: it was late, so ",
                "It was late, so I took a taxi home."
            )
        ),
        "A2:countable-uncountable" to listOf(
            WriteTask(
                "Ask about a countable thing. Start with: how many ",
                "How many hours do you sleep every night?"
            ),
            WriteTask(
                "Ask about an uncountable thing. Start with: how much ",
                "How much time do you spend on your phone?"
            ),
            WriteTask(
                "Offer something politely. Start with: would you like some ",
                "Would you like some tea and biscuits?"
            )
        ),
        "B1:so-such" to listOf(
            WriteTask(
                "React to an experience with so. Start with: the film was so ",
                "The film was so moving that I cried at the end."
            ),
            WriteTask(
                "Recommend a place with such. Start with: it is such ",
                "It is such a peaceful place that I visit every summer."
            ),
            WriteTask(
                "Describe a person with so. Start with: she is so ",
                "She is so generous that everyone loves visiting her."
            )
        ),
        "B1:lend-borrow" to listOf(
            WriteTask(
                "Ask a friend nicely. Start with: can you lend me ",
                "Can you lend me your charger for an hour?"
            ),
            WriteTask(
                "Say what you took and from where. Start with: I borrowed ",
                "I borrowed a ladder from my neighbour."
            ),
            WriteTask(
                "Offer your own thing. Start with: I can lend you ",
                "I can lend you my notes if you want."
            )
        ),
        "A1:be-questions" to listOf(
            WriteTask(
                "Ask a friend if they are ready. Start with: Are ",
                "Are you ready for the trip?"
            ),
            WriteTask(
                "Ask about a family member. Start with: Is ",
                "Is your brother still a student?"
            ),
            WriteTask(
                "Ask about places. Start with: Are ",
                "Are the shops open on Sunday?"
            )
        ),
        "A1:possessive-adjectives" to listOf(
            WriteTask(
                "Say something your mother does well. Start with: My mother ",
                "My mother cooks better than anyone I know."
            ),
            WriteTask(
                "Describe something a boy owns. Start with: His ",
                "His bike is old but very fast."
            ),
            WriteTask(
                "Say what a girl wants. Start with: Her ",
                "Her dream is to open a small cafe."
            )
        ),
        "A1:question-words" to listOf(
            WriteTask(
                "Ask about a thing and a time in one question. Start with: What ",
                "What music do you like, and when do you listen to it?"
            ),
            WriteTask(
                "Ask about a place. Start with: Where ",
                "Where would you go if you had a free week?"
            ),
            WriteTask(
                "Ask about a person. Start with: Who ",
                "Who makes the best food in your family?"
            )
        ),
        "A1:can" to listOf(
            WriteTask(
                "Say two things you are able to do. Start with: I can ",
                "I can cook rice, and I can fix a bicycle."
            ),
            WriteTask(
                "Say one thing you cannot do yet. Start with: I can't ",
                "I can't drive a car yet, but I am learning."
            ),
            WriteTask(
                "Ask a friend about an ability. Start with: Can ",
                "Can you play any instrument?"
            )
        ),
        "B1:work-emails" to listOf(
            WriteTask(
                "Write a one-line request to a colleague. Start with: could you please ",
                "Could you please send me the updated schedule before Friday?"
            ),
            WriteTask(
                "Open an email to a client. Start with: i am writing to ",
                "I am writing to thank you for your order last week."
            )
        ),
        "B1:polite-requests" to listOf(
            WriteTask(
                "Ask a busy colleague for help politely. Start with: would you mind ",
                "Would you mind checking my report when you have time?"
            ),
            WriteTask(
                "Ask to move a meeting. Start with: could we ",
                "Could we move our call to Thursday afternoon?"
            )
        ),
        "B1:progress-reports" to listOf(
            WriteTask(
                "Report finished work. Start with: we have ",
                "We have completed the customer survey and the results look good."
            ),
            WriteTask(
                "Report a plan for next week. Start with: next week we will ",
                "Next week we will test the app with five customers."
            )
        ),
    )
}
object ChunkBank {
    val byTopic: Map<String, List<String>> = mapOf(
        "A1:be-questions" to listOf(
            "Am I late? \u2014 flip am/is/are to the front of the sentence.",
            "Short answers: Yes, she is. / No, they aren\u2019t."
        ),
        "A1:possessive-adjectives" to listOf(
            "his car = he owns it \u00b7 her car = she owns it.",
            "my/your/his/her + noun \u2014 the noun never takes the."
        ),
        "A1:question-words" to listOf(
            "What = thing \u00b7 Where = place \u00b7 Who = person \u00b7 When = time \u00b7 How = way.",
            "How old / How many / How much \u2014 how teams up a lot."
        ),
        "A1:can" to listOf(
            "can + plain verb \u2014 no to, no -s, no -ing.",
            "Requests: Can you open the window?"
        ),
        "A1:be" to listOf(
            "I'm hungry \u2014 in chat say I'm; I am is for careful writing.",
            "She's / They're \u2014 's and 're glue who to is/are."
        ),
        "A1:present-simple" to listOf(
            "I / you / we / they wake up \u2014 but he / she / it wakes up.",
            "Usually sits right after the doer: we usually eat."
        ),
        "A1:articles" to listOf(
            "a / an = any one \u2014 the = we both know which.",
            "a box \u00b7 an apple \u00b7 the sun"
        ),
        "A1:plurals-there" to listOf(
            "one dog \u2192 two dogs (just add s).",
            "There's a dog \u00b7 but two dogs \u2192 there are"
        ),
        "A1:present-continuous" to listOf(
            "I am + verb-ing \u00b7 we/you/they are \u00b7 he/she/it is",
            "Right now = am/is/are + -ing."
        ),
        "A2:past-simple" to listOf(
            "yesterday, last night, in 2019 \u2192 past form: called, played, went",
            "Talked already became talked \u2014 no extra helper needed."
        ),
        "A2:comparatives" to listOf(
            "cheap \u2192 cheaper \u00b7 big \u2192 bigger (double the last letter)",
            "long words: more beautiful than \u00b7 top word: the best"
        ),
        "A2:going-to" to listOf(
            "I'm going to + action = I decided this before.",
            "Those clouds are heavy \u2014 it's going to rain."
        ),
        "B1:present-perfect" to listOf(
            "have visited = done, result now.",
            "never / ever / already / yet stay with have or has."
        ),
        "B1:gerunds-infinitives" to listOf(
            "like / love / hate + verb-ing",
            "want / need / hope + to + verb"
        ),
        "B1:conditionals-1-2" to listOf(
            "If it rains \u2192 will stay.",
            "If it rained \u2192 would stay (never 'if it will')."
        ),
        "B1:modals" to listOf(
            "must = the boss said \u00b7 must not = do not do it!",
            "do not have to = free to skip."
        ),
        "B1:used-to" to listOf(
            "used to = old habit, finished now: I used to smoke.",
            "Ask it: did you use to? Say no: I did not use to."
        ),
        "B1:future-forms" to listOf(
            "will be = a guess \u00b7 going to = the plan on paper.",
            "I'm meeting = already in my calendar."
        ),
        "B1:question-tags" to listOf(
            "positive sentence \u2192 negative tail: is not it? do not you?",
            "the little question at the end wants a yes or no."
        ),
        "B1:connectors" to listOf(
            "but = opposite \u00b7 because = the why.",
            "although / though = a surprise."
        ),
        "B2:past-narrative" to listOf(
            "was walking = background \u00b7 saw = sudden action.",
            "had crossed = even earlier than that."
        ),
        "B2:reported-speech" to listOf(
            "said + what she said \u00b7 told me + what she said.",
            "yesterday \u2192 the day before \u00b7 I'll call \u2192 she would call"
        ),
        "B2:passive" to listOf(
            "are checked = the doer is not the news.",
            "was built / is made \u2014 the maker often disappears."
        ),
        "B2:relative-clauses" to listOf(
            "who = person \u00b7 which = thing \u00b7 whose = owns it.",
            "that can replace who or which in tight sentences."
        ),
        "B2:future-perfect" to listOf(
            "by 2030 \u2192 will have finished = done before then.",
            "by + future time is the signal for will have + form."
        ),
        "B2:modals-deduction" to listOf(
            "must be = I am sure it is true.",
            "cannot be = impossible \u00b7 might be = maybe."
        ),
        "B2:unreal-past" to listOf(
            "I wish I had known = the past was different, I am sad.",
            "If I had known \u2192 would have come"
        ),
        "B2:conditionals-advanced" to listOf(
            "the earlier past (had left) steers everything after it.",
            "past cause, result now: if I had slept, I would feel fine today."
        ),
        "C1:inversion" to listOf(
            "Never put I first: never have I seen.",
            "only then did I understand \u2014 the helper jumps before the doer."
        ),
        "C1:third-mixed" to listOf(
            "different times, one sentence: had studied (past) \u2192 would be (now).",
            "the if part never takes would \u2014 only the result part does."
        ),
        "C1:cleft" to listOf(
            "What I need is \u2026 \u2014 slide what matters out front.",
            "It was Sam who fixed it."
        ),
        "C1:participle-clauses" to listOf(
            "seeing the house, I stopped \u2014 two sentences become one.",
            "the -ing / -ed part keeps the same doer as the main sentence."
        ),
        "B1:quantifiers" to listOf(
            "Count it \u2192 many, few. One mass \u2192 much, little.",
            "Not sure? \u201CA lot of\u201D is safe with both."
        ),
        "B1:prepositions" to listOf(
            "good at \u00b7 bad at \u00b7 interested in",
            "depend on \u00b7 wait for \u00b7 listen to"
        ),
        "B1:articles-deep" to listOf(
            "First time = a \u00b7 known = the \u00b7 all of them = nothing",
            "the piano, the guitar \u2014 instruments take \u201Cthe\u201D"
        ),
        "B2:phrasal-verbs" to listOf(
            "give up = stop \u00b7 look after = care for \u00b7 run out of = none left",
            "With it/them, small word jumps: give it up"
        ),
        "A2:past-continuous" to listOf(
            "was / were + -ing = the action was already running.",
            "while + was/were-ing, then past simple: long action, short interrupt."
        ),
        "A2:will-future" to listOf(
            "will + plain verb \u2014 no to, no -s, no -ing.",
            "won't = will not \u2014 the promise word for no."
        ),
        "B1:present-perfect-continuous" to listOf(
            "for + length (for an hour) \u00B7 since + start point (since May).",
            "have been + -ing = started before, still going."
        ),
        "C1:verb-patterns" to listOf(
            "accuse of \u00B7 insist on \u00B7 prevent from \u00B7 succeed in \u2014 next verb + ing.",
            "after a small word (of/on/from), the verb wears -ing."
        ),
        "C1:ellipsis" to listOf(
            "so + helper + subject = me too. neither + helper + subject = me neither.",
            "hope so / hope not \u2014 tiny answers carry whole sentences."
        ),
        "C1:discourse-linkers" to listOf(
            "furthermore = +1 reason \u00B7 consequently = result \u00B7 nonetheless = even so.",
            "put a comma after the linker in writing."
        ),
        "A2:negatives" to listOf(
            "don\u2019t / doesn\u2019t + plain verb \u2014 the s lives on the helper.",
            "didn\u2019t + plain verb = yesterday\u2019s no."
        ),
        "B1:subject-verb-agreement" to listOf(
            "match the verb to the TRUE subject, not the nearest noun.",
            "everyone / neither of / each of \u2192 singular verb."
        ),
        "B1:stative-verbs" to listOf(
            "know, like, want, believe, belong \u2192 simple form, no -ing.",
            "states are not actions \u2014 you cannot watch them happen."
        ),
        "B2:collocations" to listOf(
            "make a decision / a mistake \u00b7 do a favour / homework.",
            "take a photo / a break \u00b7 pay attention \u00b7 heavy rain."
        ),
        "C1:hedging" to listOf(
            "may / might \u2192 possible \u00b7 tend to \u2192 often \u00b7 somewhat \u2192 a little.",
            "in essays, swap always/never/obviously for hedged words."
        ),
        "C1:nominalization" to listOf(
            "decide \u2192 decision \u00b7 fail \u2192 failure \u00b7 analyse \u2192 analysis.",
            "the + noun + of = formal, dense, essay-ready."
        ),
        "A1:pronouns" to listOf(
            "doer = I / he / she / we / they \u00b7 receiver = me / him / her / us / them.",
            "he \u2192 him, she \u2192 her \u2014 the word changes shape when it receives."
        ),
        "A2:question-forms" to listOf(
            "wh- \u2192 do/does/did \u2192 subject \u2192 plain verb.",
            "no helper? borrow do \u2014 Where do you live? not Where you live?"
        ),
        "A2:prepositions-time" to listOf(
            "at a point (at 9) \u00b7 on a day (on Monday) \u00b7 in a period (in May).",
            "at night, at the weekend \u2014 but in the morning."
        ),
        "A2:adverbs-frequency" to listOf(
            "before the main verb, after be: I always eat \u00b7 I am always late.",
            "100% always \u2192 usually \u2192 often \u2192 sometimes \u2192 never 0%."
        ),
        "A2:too-enough" to listOf(
            "too + adjective = problem \u00b7 adjective + enough = fine.",
            "enough + noun: enough money \u2014 but tall enough."
        ),
        "B1:past-perfect" to listOf(
            "earlier action wears had \u00b7 later action = past simple.",
            "had + past participle: had left, had eaten, had seen."
        ),
        "A1:imperatives" to listOf(
            "command = plain verb: Open, Listen, Come.",
            "stop it with Don't: Don't worry, Don't be late."
        ),
        "A1:possessives" to listOf(
            "owner + 's + thing: Maria's book, my dad's car.",
            "'s answers Whose? \u2014 whose pen? Tom's."
        ),
        "A2:conjunctions" to listOf(
            "and adds \u00b7 but flips \u00b7 so = result \u00b7 because = reason.",
            "test it: so \u2192 what happened next \u00b7 because \u2192 why."
        ),
        "A2:countable-uncountable" to listOf(
            "many + countable \u00b7 much + uncountable \u00b7 some/any both.",
            "never plural: money, water, time, advice, information."
        ),
        "B1:so-such" to listOf(
            "so + adjective: so tired \u00b7 such + noun: such a day.",
            "such a + singular noun \u00b7 such + plural or uncountable."
        ),
        "B1:lend-borrow" to listOf(
            "lend = give out \u00b7 borrow = take in.",
            "lend to \u00b7 borrow from \u2014 the little words point the way."
        ),
        "B1:work-emails" to listOf(
            "I am writing to + verb \u2014 the universal email opener.",
            "by Friday = deadline \u00b7 until Friday = still happening."
        ),
        "B1:polite-requests" to listOf(
            "Could you + verb \u00b7 Would you mind + -ing.",
            "Not at all = yes, happily."
        ),
        "B1:progress-reports" to listOf(
            "Finished \u2192 have done \u00b7 now \u2192 is doing \u00b7 next \u2192 will do.",
            "yet = not finished \u00b7 already = done earlier than expected."
        ),
    )
}
