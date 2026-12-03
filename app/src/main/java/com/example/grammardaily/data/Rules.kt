package com.example.grammardaily.data

data class RuleSpec(
    val pattern: String,
    val examples: List<String> = emptyList(),
    val short: String = "",
    val wrong: String = "",
    val right: String = "",
    val why: String = "",
    val timeline: String = "",
    val diagram: String = ""
)

object Rules {

    val map: Map<String, RuleSpec> = mapOf(
        "A1:be" to RuleSpec(
            pattern = "[I] + [am]   [He/She] + [is]   [You/We/They] + [are]",
            examples = listOf("I **am** tired.", "She **is** a doctor.", "We **are** friends."),
            short = "One verb, three shapes. Pick the shape that matches the person before it.",
            wrong = "They is late.",
            right = "They are late.",
            why = "\u201cThey\u201d always takes \u201care\u201d."
        ),
        "A1:present-simple" to RuleSpec(
            pattern = "[I/You/We/They] + [work]   [He/She/It] + [works]",
            examples = listOf("I **play** tennis on Sundays.", "He **works** in a bank.", "She **doesn\u2019t like** tea."),
            short = "He, she and it add -s to the verb. Nobody else does.",
            wrong = "He work in a bank.",
            right = "He works in a bank.",
            why = "He/she/it needs the -s on the verb."
        ),
        "A1:articles" to RuleSpec(
            pattern = "[a] + consonant sound   [an] + vowel sound   [the] + the one we both know",
            examples = listOf("I have **a** dog and **a** cat.", "She is **an** engineer.", "**The** sun is bright today."),
            short = "A/an means \u201cone of many\u201d. The means \u201cthat one, you know which\u201d.",
            wrong = "She is a engineer.",
            right = "She is an engineer.",
            why = "Before a vowel sound (e\u2011\u2011en\u2011gineer) use \u201can\u201d.",
            diagram = "a / an  =  one of many   │   the  =  we both know which one\nI see [a] dog.  The dog is black.  (now we know the dog)"
        ),
        "A1:plurals-there" to RuleSpec(
            pattern = "[There is] + one thing   [There are] + many things",
            examples = listOf("**There is** a park near my house.", "**There are** three cars outside.", "Two **children** are playing."),
            short = "One thing \u2192 there is. Two or more \u2192 there are.",
            wrong = "There are a park near my house.",
            right = "There is a park near my house.",
            why = "\u201cA park\u201d is one thing, so \u201cthere is\u201d.",
            diagram = "THERE IS  + one        → There is a park.\nTHERE ARE + 2 or more  → There are two parks."
        ),
        "A1:present-continuous" to RuleSpec(
            pattern = "[am/is/are] + [verb-ing]",
            examples = listOf("I **am reading** now.", "Look! It **is raining**.", "They **are studying**."),
            short = "Actions happening right now use am/is/are plus -ing.",
            wrong = "I am knowing the answer.",
            right = "I know the answer.",
            why = "\u201cKnow\u201d is a state, not an action, so no -ing.",
            timeline = "PAST \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u25cf\u2500\u2192 NOW \u2500\u2500\u2500\u2500\u2500\u2192 FUTURE\n           (action is still going)",
            diagram = "NOW \u2500─●───\n     am  / is  / are  +  verb-ing\nI am reading.  She is reading.  They are reading."
        ),
        "A2:past-simple" to RuleSpec(
            pattern = "[watched] or [went, saw] \u2014 used with finished times   questions: [Did you watch?]",
            examples = listOf("We **watched** a film yesterday.", "I **went** to London in 2020.", "Did you **call** her last night?"),
            short = "Finished time \u2192 verb-ed (or an irregular form like went).",
            wrong = "Did you went home?",
            right = "Did you go home?",
            why = "After \u201cdid\u201d always use the base form.",
            timeline = "PAST \u2500\u2500\u2500\u25cf\u2500\u2500\u2500\u2500\u2500\u2192 NOW \u2500\u2500\u2500\u2192 FUTURE\n  (finished \u2014 it is over)",
            diagram = "PAST ──●─────────────→ NOW   (finished)\nregular:  work  →  work+ed\nirregular: go → went,  have → had,  buy → bought"
        ),
        "A2:comparatives" to RuleSpec(
            pattern = "[short adj] + [-er / the -est]   [long adj] + [more / the most]",
            examples = listOf("This car is **faster** than that one.", "She is **the tallest** in the class.", "A laptop is **more expensive** than a book."),
            short = "Short words take -er/-est. Long words take more/the most.",
            wrong = "This book is more big.",
            right = "This book is bigger.",
            why = "Short adjectives take -er, not \u201cmore\u201d."
        ),
        "A2:going-to" to RuleSpec(
            pattern = "[am/is/are] + [going to] + [verb]",
            examples = listOf("I **am going to start** a course.", "It **is going to rain** \u2014 see the clouds.", "They **are going to move** house."),
            short = "A plan or a clear sign before it happens \u2192 going to.",
            wrong = "I going to sleep now.",
            right = "I am going to sleep now.",
            why = "You need am/is/are before \u201cgoing to\u201d.",
            timeline = "NOW \u2500\u2500plan\u2500\u2192 \u25cf\u2500\u2500\u2500\u2192 FUTURE\n  (decided before it happens)"
        ),
        "B1:present-perfect" to RuleSpec(
            pattern = "[have lost / has seen] = result now, no time   |   [lost / saw] + yesterday, in 2020",
            examples = listOf("I **have lost** my keys. (I don\u2019t have them now)", "I **lost** my keys yesterday. (finished time)", "She **has worked** here since 2020."),
            short = "Result matters now \u2192 have lost, has seen. The sentence says when (yesterday, in 2020) \u2192 lost, saw.",
            wrong = "I have seen him yesterday.",
            right = "I saw him yesterday.",
            why = "\u201cYesterday\u201d is a finished time, so this is past simple.",
            timeline = "PAST \u2500\u2500\u25cf\u2500\u2500\u2500?\u2500\u2500\u2500\u2192 NOW\n have seen (no time said) \u2192 still matters now\n saw yesterday \u2192 over, done",
            diagram = "PAST ──●───────────●─→ NOW  (bridge still open)\nhave / has + past participle\nfor 6 years │ since 2019 │ just │ already │ never"
        ),
        "B1:gerunds-infinitives" to RuleSpec(
            pattern = "[enjoy / avoid / finish] + [verb-ing]   [want / decide / hope] + [to verb]",
            examples = listOf("I **enjoy swimming**.", "She **decided to leave**.", "He **avoided answering** me."),
            short = "Some verbs pull -ing after them, others pull to + verb. Learn them in pairs.",
            wrong = "I want going home.",
            right = "I want to go home.",
            why = "\u201cWant\u201d needs \u201cto + verb\u201d, never -ing."
        ),
        "B1:conditionals-1-2" to RuleSpec(
            pattern = "Real:  [If + present] , [will + verb]     Imagined:  [If + past] , [would + verb]",
            examples = listOf("If it **rains**, I **will stay** home. (possible)", "If I **had** money, I **would travel**. (not real now)", "If she **studies**, she **will pass**."),
            short = "Possible future \u2192 if + present, will. Only in your head \u2192 if + past, would.",
            wrong = "If I will see him, I will tell him.",
            right = "If I see him, I will tell him.",
            why = "No \u201cwill\u201d in the if-part \u2014 use present there."
        ),
        "B1:modals" to RuleSpec(
            pattern = "[can / must / should / might] + [verb]  (no \u201cto\u201d)",
            examples = listOf("I **can swim**.", "You **must stop** when it\u2019s red.", "You **should rest** today."),
            short = "can, must, should are helper words; the main verb follows bare: can swim, must stop.",
            wrong = "You should to see a doctor.",
            right = "You should see a doctor.",
            why = "Modal + verb, never modal + to + verb."
        ),
        "B1:used-to" to RuleSpec(
            pattern = "[used to] + [verb]  = true in the past, not now",
            examples = listOf("I **used to smoke**, but I stopped.", "She **used to live** in Rome.", "He **didn\u2019t use to** cook."),
            short = "\u201cUsed to\u201d looks back at an old habit or state that is finished now.",
            wrong = "She use to play piano.",
            right = "She used to play piano.",
            why = "It keeps the -d even with she/he/it: used to.",
            timeline = "PAST \u25cf\u2550\u2550\u2550\u2550\u2550\u255d\u2500\u2500\u2500\u2192 NOW\n old habit \u2014 it stopped"
        ),
        "B1:future-forms" to RuleSpec(
            pattern = "[will] = decide now / promise   [going to] = plan or evidence   [present continuous] = fixed plan with a time",
            examples = listOf("I\u2019**ll help** you! (decided this second)", "Look at those clouds \u2014 it **is going to rain**.", "We\u2019**re meeting** Anne at six."),
            short = "Timescale decides the form: instant choice \u2192 will, plan \u2192 going to, diary entry \u2192 present continuous.",
            wrong = "I will to meet her tomorrow.",
            right = "I will meet her tomorrow.",
            why = "After \u201cwill\u201d use the base verb, no \u201cto\u201d.",
            timeline = "NOW \u2500\u2500\u2500\u2500\u2500\u2192 \u25cf FUTURE\n decided now / planned / fixed"
        ),
        "B1:question-tags" to RuleSpec(
            pattern = "[positive sentence] + [\u2013 tag?]   [negative sentence] + [+ tag?]",
            examples = listOf("You are tired, **aren\u2019t you**?", "She can swim, **can\u2019t she**?", "He doesn\u2019t smoke, **does he**?"),
            short = "The tag mirrors the sentence: opposite sign, same verb, same subject as a pronoun.",
            wrong = "You are tired, isn\u2019t it?",
            right = "You are tired, aren\u2019t you?",
            why = "The tag copies \u201care\u201d and \u201cyou\u201d from the sentence."
        ),
        "B1:connectors" to RuleSpec(
            pattern = "[although] + full clause   [despite] + noun / -ing   [However,] + new sentence",
            examples = listOf("**Although** it was cold, we swam.", "**Despite** the cold, we swam.", "It was cold. **However**, we still swam."),
            short = "Same idea, different words: although needs a little sentence, despite needs just a noun.",
            wrong = "Despite it was cold, we swam.",
            right = "Although it was cold, we swam.",
            why = "\u201cDespite\u201d takes a noun; for a full clause use \u201calthough\u201d."
        ),
        "B2:past-narrative" to RuleSpec(
            pattern = "[was cooking] = the long background   [rang, left] = the short event",
            examples = listOf("I **was cooking** when the phone **rang**.", "The sun **was shining** all morning.", "We **were talking**, then he suddenly **left**."),
            short = "Long action in the background \u2192 was/were + -ing. The short thing that happened \u2192 past simple.",
            wrong = "I cooked when the phone was ringing.",
            right = "I was cooking when the phone rang.",
            why = "Cooking is the long background, ring is the short event.",
            timeline = "PAST \u2500\u2500\u2500\u2500\u2500\u2192 \u2739 \u2500\u2500\u2192 NOW\n was cooking (long) \u2500\u2500\u2500\u2500\u2500\u2506\n              the phone rang \u2739"
        ),
        "B2:reported-speech" to RuleSpec(
            pattern = "He said (that) \u2026 / He told + person \u2026  \u2014 tense moves one step back",
            examples = listOf("\u201cI am tired.\u201d \u2192 He said he **was** tired.", "\u201cI will call.\u201d \u2192 She said she **would** call.", "He **told me** the truth."),
            short = "Report it one step back in time: am \u2192 was, will \u2192 would. Say + words, tell + person.",
            wrong = "He said me he was tired.",
            right = "He told me he was tired.",
            why = "\u201cSay\u201d takes no person; use \u201ctell\u201d for that."
        ),
        "B2:passive" to RuleSpec(
            pattern = "[is / was / are] + [broken, made, spoken]  (+ by Ana\u2026)",
            examples = listOf("The cake **was made** by Ana.", "English **is spoken** here.", "The road **is being repaired**."),
            short = "The thing matters more than who did it: it goes first, then is/was + the after-have form.",
            wrong = "The window was broke.",
            right = "The window was broken.",
            why = "After is/was say broken, not broke: He broke it \u2192 It was broken.",
            diagram = "ACTIVE:   [Maria] fixed [the bug].\nPASSIVE:  [The bug] was fixed (by Maria).\n          thing first  →  be + past participle  →  by + doer (optional)"
        ),
        "B2:relative-clauses" to RuleSpec(
            pattern = "[who] = people   [which] = things   [that] = both   [whose] = owner",
            examples = listOf("The man **who** called is my boss.", "The film **that** we saw was long.", "The girl **whose** dog ran away is crying."),
            short = "These little glue words connect extra information to a noun.",
            wrong = "The film what we saw was long.",
            right = "The film that we saw was long.",
            why = "\u201cWhat\u201d cannot glue clauses; use \u201cthat\u201d."
        ),
        "B2:future-perfect" to RuleSpec(
            pattern = "[will have finished] + (by 2030, by nine)",
            examples = listOf("By 2030 I **will have finished** the course.", "She **will have arrived** by nine.", "We **will have saved** enough by June."),
            short = "Picture the future moment (by nine). The action is finished before it: will have arrived.",
            wrong = "By nine I will finished it.",
            right = "By nine I will have finished it.",
            why = "\u201cBy a future time\u201d needs \u201cwill have finished\u201d \u2014 not \u201cwill finished\u201d.",
            timeline = "NOW \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2713\u2500\u2713\u2500\u2192 \u25cf by 2030\n (both ticks before \u25cf)"
        ),
        "B2:modals-deduction" to RuleSpec(
            pattern = "[must] = I\u2019m sure it\u2019s true   [might/could] = maybe   [can\u2019t] = I\u2019m sure it\u2019s false",
            examples = listOf("He **must be** tired \u2014 he ran 10 km.", "She **might be** at home.", "That **can\u2019t be** John \u2014 he\u2019s in Rome."),
            short = "Judging how sure you are: must (sure yes), might (maybe), can\u2019t (sure no).",
            wrong = "He mustn\u2019t be the thief.",
            right = "He can\u2019t be the thief.",
            why = "\u201cCan\u2019t\u201d = sure it is false; \u201cmustn\u2019t\u201d means don\u2019t do it."
        ),
        "B2:unreal-past" to RuleSpec(
            pattern = "[wish / if only] + [past simple] = I want it now   [wish] + [past perfect] = I regret the past",
            examples = listOf("I wish I **knew** the answer. (I don\u2019t know now)", "I wish I **had studied** harder. (too late now)", "If only she **had called** me!"),
            short = "Everything after \u201cwish\u201d moves one step back: reality is not what you say.",
            wrong = "I wish I have more time.",
            right = "I wish I had more time.",
            why = "After \u201cwish\u201d, have steps back to had."
        ),
        "B2:conditionals-advanced" to RuleSpec(
            pattern = "[If I had left], [I would have caught] \u2014 both about the past",
            examples = listOf("If I **had left** earlier, I **would have caught** the train.", "If I **had studied** medicine, I **would be** a doctor now. (mixed)", "**Had I known**, I **would have said** something."),
            short = "The truth: I didn\u2019t leave, so I missed the train. Speak that way: if + had left, would have caught.",
            wrong = "If I would have known, I would help.",
            right = "If I had known, I would have helped.",
            why = "Never \u201cIf I would have known\u201d \u2014 say \u201cIf I had known\u201d."
        ),
        "C1:inversion" to RuleSpec(
            pattern = "[Never] + [have I seen]   [Only then] + [did I understand]",
            examples = listOf("**Never have I seen** such a mess.", "**Only then did** I understand.", "**Not only did he lie**, but he also ran."),
            short = "After a drama word like Never at the front, the verb jumps before the subject.",
            wrong = "Never I have seen such a mess.",
            right = "Never have I seen such a mess.",
            why = "It becomes question word order: Never have I seen. When the verb has no helper, use did: Only then did I understand."
        ),
        "C1:third-mixed" to RuleSpec(
            pattern = "[If she had taken], [she wouldn\u2019t have got]   mixed: [If they hadn\u2019t missed], [they would be here now]",
            examples = listOf("If she **had taken** the map, she **wouldn\u2019t have got** lost.", "If they **hadn\u2019t missed** the bus, they **would be** here now. (mixed)", "If I **hadn\u2019t met** you, we **wouldn\u2019t be** friends. (mixed)"),
            short = "All past: had taken \u2192 would have got. Mixed: past cause (had missed), result now (would be).",
            wrong = "If you had asked me, I would tell you.",
            right = "If you had asked me, I would have told you.",
            why = "The past result needs \u201cwould have told\u201d \u2014 would + have + the after-have form."
        ),
        "C1:cleft" to RuleSpec(
            pattern = "[It is/was X that/who \u2026]   [What I need is \u2026]",
            examples = listOf("**It was Ana who** solved it.", "**What I need is** a holiday.", "**The reason why** he left is money."),
            short = "Put the important word first and glue the rest on with who/that/what.",
            wrong = "It was Ana solved it.",
            right = "It was Ana who solved it.",
            why = "\u201cWho/that\u201d connects the person to the rest of the sentence."
        ),
        "C1:participle-clauses" to RuleSpec(
            pattern = "[Having finished], she closed\u2026   [Walking home], I saw\u2026",
            examples = listOf("**Having finished** the email, she closed the laptop.", "**Walking home**, I saw an accident.", "**Written** in 1920, the novel still feels modern."),
            short = "Two actions, one person? Shrink the first action: Walking home\u2026 or Having finished\u2026",
            wrong = "Having wrote the email, she closed the laptop.",
            right = "Having written the email, she closed the laptop.",
            why = "After \u201chaving\u201d say written, not wrote."
        ),
        "B1:quantifiers" to RuleSpec(
            pattern = "[much / little] + water, time   |   [many / few] + friends, days   |   [a lot of] + both",
            examples = listOf("I don\u2019t have **much** time.", "She has **many** friends here.", "We made **a lot of** mistakes."),
            short = "Can you count it? \u2192 many, few. One mass? \u2192 much, little. Not sure? \u2192 a lot of.",
            wrong = "I have much friends here.",
            right = "I have many friends here.",
            why = "\u201CFriends\u201D can be counted, so it takes \u201Cmany\u201D."
        ),
        "B1:prepositions" to RuleSpec(
            pattern = "[good / bad] + at   [interested] + in   [depend / rely] + on   [wait / look] + for",
            examples = listOf("She is **good at** maths.", "It **depends on** the weather.", "I\u2019m **waiting for** the bus."),
            short = "Some words drag the same little word with them every time. Learn the pair, not the logic.",
            wrong = "I am waiting the bus.",
            right = "I am waiting for the bus.",
            why = "\u201CWait\u201D always carries \u201Cfor\u201D before the thing you wait for."
        ),
        "B1:articles-deep" to RuleSpec(
            pattern = "[a] = first time   [the] = we know which   [no word] = all of them: dogs, music, life",
            examples = listOf("I bought **a** coat. **The** coat was expensive.", "**Life** is strange sometimes.", "He plays **the** guitar."),
            short = "First time \u2192 a. Known which \u2192 the. Talking about everything of a kind \u2192 no word.",
            wrong = "The life in cities is fast.",
            right = "Life in cities is fast.",
            why = "\u201CLife\u201D in general takes no word at all."
        ),
        "B2:phrasal-verbs" to RuleSpec(
            pattern = "[verb] + [small word] = new meaning   [give up] = stop   [run out of] = have no more",
            examples = listOf("Don\u2019t **give up** now.", "She **looks after** her brother.", "We **ran out of** milk."),
            short = "Small words build new verbs. With \u201Cit\u201D, the small word jumps after: give it up.",
            wrong = "Don\u2019t give up it.",
            right = "Don\u2019t give it up.",
            why = "With \u201Cit/them\u201D, the small word moves after the object."
        ),
        "A2:past-continuous" to RuleSpec(
            pattern = "[I/He/She] + [was + verb-ing]   [You/We/They] + [were + verb-ing]",
            examples = listOf(
                "I **was cooking** when the phone rang.",
                "We **were walking** home when it started to rain.",
                "She **was sleeping** at midnight."
            ),
            short = "An action already running at a past moment: was/were plus -ing.",
            wrong = "I cooked dinner when the phone was ringing.",
            right = "I was cooking dinner when the phone rang.",
            why = "The cooking was long and running; the ring came and finished.",
            timeline = "PAST \u2500\u2500\u2500\u2500\u25CF\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u25CF\u2500\u2500\u2500\u2192 NOW\n   (rang)   (was cooking)",
        ),
        "A2:will-future" to RuleSpec(
            pattern = "[any person] + [will + plain verb]",
            examples = listOf(
                "I **will call** you tonight.",
                "It **will be** cold tomorrow.",
                "I think she **will love** the gift."
            ),
            short = "Will never changes. Every person gets will plus the plain verb.",
            wrong = "I will to call you tomorrow.",
            right = "I will call you tomorrow.",
            why = "After will the verb comes plain \u2014 no to, no -s, no -ing.",
            timeline = "NOW \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u25CF\u2500\u2500\u2500\u2192 FUTURE\n            (will call)",
        ),
        "B1:present-perfect-continuous" to RuleSpec(
            pattern = "[I/You/We/They] + [have been + verb-ing]   [He/She/It] + [has been + verb-ing]",
            examples = listOf(
                "I **have been learning** English for two years.",
                "He **has been working** here since May.",
                "You look tired \u2014 have you **been running**?"
            ),
            short = "Started before, still running or just stopped: have/has been plus -ing.",
            wrong = "I am learning English since 2022.",
            right = "I have been learning English since 2022.",
            why = "The action started in the past and still runs, so English uses have been + -ing.",
            timeline = "PAST \u25CF\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u2501\u25CF NOW\n since 2022   still running",
        ),
        "C1:verb-patterns" to RuleSpec(
            pattern = "[verb] + [small word] + [verb-ing]   accuse of \u00B7 insist on \u00B7 prevent from \u00B7 succeed in",
            examples = listOf(
                "They **accused him of lying**.",
                "She **insisted on paying**.",
                "He **succeeded in opening** the jar."
            ),
            short = "After these verbs a small word comes first, and the next verb ends in -ing.",
            wrong = "She insisted to pay for dinner.",
            right = "She insisted on paying for dinner.",
            why = "Insist needs on, and after a small word English uses -ing.",
        ),
        "C1:ellipsis" to RuleSpec(
            pattern = "[So] + [helper + subject]   [Neither] + [helper + subject]   [hope] + [so / not]",
            examples = listOf(
                "\"I love coffee.\" \u2014 **So do I**.",
                "\"I haven't finished.\" \u2014 **Neither have I**.",
                "Will it rain? I **hope not**."
            ),
            short = "Say less: so/neither + helper + subject answers for you.",
            wrong = "I love coffee. \u2014 I also love.",
            right = "I love coffee. \u2014 So do I.",
            why = "The helper (do) carries the tense, so the main verb can be dropped.",
        ),
        "C1:discourse-linkers" to RuleSpec(
            pattern = "[furthermore] = and more   [nonetheless] = even so   [consequently] = as a result",
            examples = listOf(
                "The plan is cheap; **furthermore**, it is quick.",
                "The odds were low; **nonetheless**, she tried.",
                "Prices rose; **consequently**, sales fell."
            ),
            short = "These linkers glue whole sentences together in formal writing.",
            wrong = "The plan is cheap; furthermore it is quick also.",
            right = "The plan is cheap; furthermore, it is quick.",
            why = "One linker does one job \u2014 adding also opens the door twice.",
        ),
        "A2:negatives" to RuleSpec(
            pattern = "[I/You/We/They] + don\u2019t + plain verb   [He/She/It] + doesn\u2019t + plain verb",
            examples = listOf(
                "I **don\u2019t watch** TV in the morning.",
                "She **doesn\u2019t work** on Sundays.",
                "We **didn\u2019t go** out last night."
            ),
            short = "The helper carries the not, the main verb goes plain.",
            wrong = "She doesn\u2019t likes tea.",
            right = "She doesn\u2019t like tea.",
            why = "doesn\u2019t already carries the s \u2014 the main verb must be plain: like.",
            timeline = "",
        ),
        "B1:subject-verb-agreement" to RuleSpec(
            pattern = "[true subject] decides the verb \u2014 singular \u2192 verb+s, plural \u2192 plain",
            examples = listOf(
                "My brother **works** in a bank.",
                "The books on that table **belong** to Sara.",
                "Everyone **was** late again."
            ),
            short = "Match the verb to the real subject, not the nearest noun.",
            wrong = "The box of chocolates are empty.",
            right = "The box of chocolates is empty.",
            why = "The subject is the box \u2014 of chocolates is only extra information.",
            timeline = "",
        ),
        "B1:stative-verbs" to RuleSpec(
            pattern = "know / like / want / believe / belong / understand \u2192 simple form only",
            examples = listOf(
                "I **know** the answer. (not am knowing)",
                "She **wants** a new phone.",
                "This bag **belongs** to me."
            ),
            short = "States are not actions \u2014 no -ing, even for right now.",
            wrong = "I am believing you.",
            right = "I believe you.",
            why = "Believing is a state inside the head, not an action you can watch \u2014 simple form.",
            timeline = "",
        ),
        "B2:collocations" to RuleSpec(
            pattern = "make a decision / do a favour / take a photo / pay attention",
            examples = listOf(
                "We **made** a decision yesterday.",
                "Can you **do** me a favour?",
                "She **took** a photo of the sunset."
            ),
            short = "Learn verb + noun as one team \u2014 the team, not the word, is what natives store.",
            wrong = "She did a mistake in the report.",
            right = "She made a mistake in the report.",
            why = "mistake teams with make; do teams with favour, homework, the washing up.",
            timeline = "",
        ),
        "C1:hedging" to RuleSpec(
            pattern = "may / might \u00b7 tend to \u00b7 likely \u00b7 somewhat \u2192 soften the claim",
            examples = listOf(
                "This **may** explain the results.",
                "Prices **tend to** rise in winter.",
                "The effect is **somewhat** stronger for beginners."
            ),
            short = "Careful writers lower the volume: may, tend to, likely, somewhat.",
            wrong = "This obviously proves that all students always fail.",
            right = "This suggests that many students often struggle.",
            why = "Absolute words dare the reader to find one exception \u2014 hedged claims survive.",
            timeline = "",
        ),
        "C1:nominalization" to RuleSpec(
            pattern = "decide \u2192 decision \u00b7 fail \u2192 failure \u00b7 analyse \u2192 analysis \u00b7 improve \u2192 improvement",
            examples = listOf(
                "The **decision** to expand surprised everyone.",
                "The **failure** of the engine delayed the launch.",
                "The **analysis** of the samples took hours."
            ),
            short = "Pack the action into a noun to make the sentence dense and formal.",
            wrong = "The analysation of the data was careful.",
            right = "The analysis of the data was careful.",
            why = "analyse makes analysis \u2014 there is no word analysation.",
            timeline = "",
        ),
        "A1:pronouns" to RuleSpec(
            pattern = "[subject: I/you/he/she/it/we/they] + verb + [object: me/you/him/her/it/us/them]",
            examples = listOf(
                "**I** know **him**.",
                "**She** calls **us** every week.",
                "**They** invited **me** to dinner."
            ),
            short = "Doer before the verb, receiver after it.",
            wrong = "Her loves he.",
            right = "She loves him.",
            why = "The doer takes he/she; the receiver takes him/her.",
            timeline = "",
        ),
        "A2:question-forms" to RuleSpec(
            pattern = "[Wh- word] + [do/does/did] + [subject] + [plain verb]?",
            examples = listOf(
                "**Where do** you live?",
                "**What did** she say?",
                "**Does** he like football?"
            ),
            short = "Every question flips: helper first, then subject, then plain verb.",
            wrong = "Where you live?",
            right = "Where do you live?",
            why = "The helper do jumps in front of the subject \u2014 sentence order never survives a question.",
            timeline = "",
        ),
        "A2:prepositions-time" to RuleSpec(
            pattern = "at + clock time \u00b7 on + day/date \u00b7 in + month/year/season",
            examples = listOf(
                "The train leaves **at** 6:30.",
                "We meet **on** Friday.",
                "She was born **in** 1998."
            ),
            short = "at a point, on a day, in a period.",
            wrong = "I will see you in Monday.",
            right = "I will see you on Monday.",
            why = "Days take on; only long periods take in.",
            timeline = "",
        ),
        "A2:adverbs-frequency" to RuleSpec(
            pattern = "subject + [always/usually/often/sometimes/never] + main verb   but   subject + be + [frequency word]",
            examples = listOf(
                "I **always** drink tea in the morning.",
                "He is **never** late.",
                "We **usually** eat at home."
            ),
            short = "Before the main verb, after be.",
            wrong = "I drink always tea in the morning.",
            right = "I always drink tea in the morning.",
            why = "The frequency word sits before the main verb, not after it.",
            timeline = "",
            diagram = "BEFORE the action verb      AFTER am/is/are\nShe OFTEN works late.       She is OFTEN late.\n100% always → usually → often → sometimes → rarely → never 0%"
        ),
        "A2:too-enough" to RuleSpec(
            pattern = "too + adjective = problem \u00b7 adjective + enough = fine \u00b7 enough + noun",
            examples = listOf(
                "This tea is **too hot** to drink.",
                "The room is **big enough** for two.",
                "We don\u2019t have **enough time**."
            ),
            short = "enough follows an adjective but leads a noun: big enough, enough money.",
            wrong = "This bag is not enough big.",
            right = "This bag is not big enough.",
            why = "enough goes after the adjective; before a noun it goes first: enough money.",
            timeline = "",
        ),
        "B1:past-perfect" to RuleSpec(
            pattern = "[earlier action] + had + third form, then [later action] + past simple",
            examples = listOf(
                "When we arrived, the film **had started**.",
                "She **had finished** lunch before he came.",
                "I couldn\u2019t enter because I **had lost** my key."
            ),
            short = "The flashback tense: the earlier of two past actions wears had.",
            wrong = "When we arrived, the film already started.",
            right = "When we arrived, the film had already started.",
            why = "The starting was earlier than the arriving \u2014 the earlier action takes had.",
            timeline = "PAST \u2500\u2500\u2500\u25CF\u2500\u2500\u2500\u2500\u2500\u25CF\u2500\u2500\u2192 NOW\n (film had started) (we arrived)",
        ),
        "A1:imperatives" to RuleSpec(
            pattern = "plain verb + rest \u00b7 Don't + verb to stop it",
            examples = listOf(
                "**Open** your books.",
                "**Listen** to this song.",
                "**Don't worry** \u2014 it is easy."
            ),
            short = "Commands wear no subject \u2014 the plain verb is the sentence.",
            wrong = "You open the door, please.",
            right = "Open the door, please.",
            why = "The imperative drops \u201Cyou\u201D; the plain verb alone gives the order."
        ),
        "A1:possessives" to RuleSpec(
            pattern = "owner + 's + thing \u00b7 plural in s + ' + thing",
            examples = listOf(
                "**Maria's** book is new.",
                "My **brother's** car is red.",
                "The **students'** desks are clean."
            ),
            short = "Hang 's on the owner, right before the thing owned.",
            wrong = "This is the book of Maria.",
            right = "This is Maria's book.",
            why = "English shows the owner with 's before the thing \u2014 not with \u201Cof\u201D."
        ),
        "A2:conjunctions" to RuleSpec(
            pattern = "[reason], so + [result] \u00b7 [result] because + [reason]",
            examples = listOf(
                "It was raining, **so** we stayed in.",
                "We stayed in **because** it was raining.",
                "I like tea **and** coffee, **but** not together."
            ),
            short = "and adds \u00b7 but flips \u00b7 so = result \u00b7 because = reason.",
            wrong = "I was tired because I went to bed early.",
            right = "I was tired, so I went to bed early.",
            why = "Going to bed is the result of being tired \u2014 results take so."
        ),
        "A2:countable-uncountable" to RuleSpec(
            pattern = "many + countable \u00b7 much + uncountable \u00b7 some/any + both",
            examples = listOf(
                "How **many** brothers do you have?",
                "How **much** time do we have?",
                "There isn't **any** milk."
            ),
            short = "Count them? many. Pour them? much. some/any fit both.",
            wrong = "How much brothers do you have?",
            right = "How many brothers do you have?",
            why = "Brothers can be counted one by one \u2014 many; sugar or time cannot \u2014 much."
        ),
        "B1:so-such" to RuleSpec(
            pattern = "so + adjective \u00b7 such + (a/an) + adjective + noun",
            examples = listOf(
                "The film was **so** good.",
                "It was **such a** good film.",
                "We had **such** fun."
            ),
            short = "so before adjectives, such before nouns \u2014 with a/an for one single thing.",
            wrong = "It was so good film.",
            right = "It was such a good film.",
            why = "Film is a singular noun, so it needs such a, not so alone."
        ),
        "B1:lend-borrow" to RuleSpec(
            pattern = "lend + thing + to + person \u00b7 borrow + thing + from + person",
            examples = listOf(
                "Can you **lend** your pen **to** me?",
                "I **borrowed** a book **from** the library.",
                "She **lent** me her umbrella."
            ),
            short = "lend = give out \u00b7 borrow = take in \u2014 the small word points the way.",
            wrong = "Can you borrow me your pen?",
            right = "Can you lend me your pen?",
            why = "The pen moves to me, so you lend it to me \u2014 I borrow it from you."
        ),
        "A1:be-questions" to RuleSpec(
            pattern = "[Am/Is/Are] + [person] + [the rest]?",
            examples = listOf("You **are** late. \u2192 **Are** you late?", "**Is** she a doctor?", "**Are** they at home?"),
            short = "Flip the verb to the front to ask. Am I? Is he? Are they? Never do/does here.",
            wrong = "Does she is tired?",
            right = "Is she tired?",
            why = "With am/is/are we never use do/does \u2014 just flip the verb."
        ),
        "A1:possessive-adjectives" to RuleSpec(
            pattern = "[my/your/his/her/its/our/their] + [thing]",
            examples = listOf("This is **my** desk.", "**Her** son is six.", "**Their** dog is friendly."),
            short = "his for he, her for she \u2014 the word sits right before the thing owned.",
            wrong = "She loves him car.",
            right = "She loves his car.",
            why = "Before a noun use his (he owns it) or her (she owns it), never him."
        ),
        "A1:question-words" to RuleSpec(
            pattern = "[What/Where/Who/When/How] + [is/are/do/does] + ...?",
            examples = listOf("**What** is this?", "**Where** do you live?", "**Who** is she?"),
            short = "Each word asks for a different missing piece: thing, place, person, time, way.",
            wrong = "What do you live?",
            right = "Where do you live?",
            why = "A place needs Where, not What.",
            diagram = "WHAT?      thing       \u2192 What is this?\nWHERE?     place       \u2192 Where do you live?\nWHO?       person      \u2192 Who is she?\nWHEN?      time        \u2192 When is the meeting?\nHOW?       way/manner  \u2192 How does it work?"
        ),
        "A1:can" to RuleSpec(
            pattern = "[I/You/She/They] + [can / can't] + [plain verb]",
            examples = listOf("I **can swim**.", "She **can't drive**.", "**Can** you help me?"),
            short = "can never changes, and the verb stays plain \u2014 can swim, never can to swim.",
            wrong = "He can plays guitar.",
            right = "He can play guitar.",
            why = "After can the verb is always the plain form: no -s, no to, no -ing."
        ),
        "B1:work-emails" to RuleSpec(
            pattern = "[Dear / Hi + Name] \u2192 [I am writing to + verb] \u2192 [details] \u2192 [Could you please + verb...?] \u2192 [Best regards]",
            examples = listOf("Dear Ms Lee, **I am writing to** confirm tomorrow\u2019s meeting.", "**Could you please** send me the report **by** Friday?", "Best regards, Omar"),
            short = "Open with why you write, ask politely, close with a name. Short sentences win.",
            wrong = "Send me the report until Friday.",
            right = "Could you please send me the report by Friday?",
            why = "A deadline takes by, not until \u2014 and a polite Could you please gets things done faster than a bare order."
        ),
        "B1:polite-requests" to RuleSpec(
            pattern = "[Could you / Could we] + [plain verb]   \u00b7   [Would you mind] + [verb-ing]",
            examples = listOf("**Could** you send me the file?", "**Would you mind opening** the window?", "**Could** we move the call to 3 pm?"),
            short = "Could you + plain verb for most asks. Would you mind + -ing for extra-polite asks.",
            wrong = "Would you mind to open the window?",
            right = "Would you mind opening the window?",
            why = "After would you mind the verb takes -ing. And Not at all is the friendly yes."
        ),
        "B1:progress-reports" to RuleSpec(
            pattern = "[finished] \u2192 have + done   \u00b7   [in progress] \u2192 is/are + doing   \u00b7   [next] \u2192 will + do",
            examples = listOf("We **have finished** the first draft.", "The team **is fixing** the last bugs.", "We **will launch** the update next week."),
            short = "Finished work takes have done, current work takes is doing, future plans take will do.",
            wrong = "We are finished the first draft yesterday.",
            right = "We finished the first draft yesterday.",
            why = "A finished time like yesterday takes past simple \u2014 have done is for results with no set time."
        ),
    )

    fun forTopic(id: String): RuleSpec? = map[id]
}
