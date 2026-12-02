# Grammar Daily

A native Android app that tests your English grammar, finds your level, and then
teaches you one grammar lesson every day until you have mastered the whole path.

## How it works

1. **Teaching first — the test is optional** — you can skip straight into daily
   lessons ("No test — start from B1"). The short 15-question check (mixed
   type / reorder / fix / multiple-choice across 5 bands, A1→C1) is there only if
   you want your level and a "study this next" list. The check **starts easy and
   gets harder**, ending with a hard company-test-style section (verb patterns,
   -ly adverbs, conditionals, passive, reported speech, inversion) — and it
   **stops early** once a level beats you, so nobody wastes time on questions
   far above or below them. You can also **connect a cloud AI key right on the
   first screen** before taking the test. Daily practice has **no pass
   or fail gate**: every finished set counts as a lesson done, and mistakes just
   schedule more teaching.
2. **One lesson per day — show, don't explain** — every rule fits on one screen:
   a color-coded pattern ([She] + [goes], not "go"), 2-3 examples with the changing
   word highlighted, one common mistake (✘ wrong vs ✔ right) and a monospace
   timeline for tenses. Max 3 short sentences of explanation, in simple A2-level
   words. B1/B2 lessons open with a guided-discovery "Notice" step. The lesson flow
   is **See → Try (1 easy question, instant feedback) → Practice (5 mixed) →
   Review (spaced repetition over days)**.
3. **Real exercises, not just picking** — multiple choice is capped at ~20% of any
   set. The rest: **type the missing word**, **rebuild the sentence** (tap the words
   in order), **fix the mistake** and **listen & type** (offline text-to-speech).
   Wrong answer → the right answer plus a one-line why, **the rule behind the miss**, and then a **different question on the same rule** you must answer before moving on — so you prove the rule transfers instead of memorizing one sentence. Mastery is variety-gated: repeating the same question never fills a mastery box.
4. **AI judge for written answers (offline, open source)** — typed answers are not
   graded by rigid string matching. A layered checker accepts typos, free word
   order and different wording that carries the target grammar; you can import a
   small open-source model (Gemma 3 1B .task or Qwen 0.6B GGUF, MediaPipe on-device
   runtime, like Layla) and it judges every written answer YES/NO, fully offline,
   with no chat. **Download it right in the app** (one button, ~529 MB Gemma 3 1B)
   or import any compatible file. Still unconvinced? "My answer makes sense too"
   accepts your own answer and shows the model answer next to it.
5. **AI grammar report after the test** — at the end of the level check, the AI
   reads your actual written answers (not just right/wrong marks) and answers:
   what your grammar level is and what to learn next, as a short list. Without a
   model installed it gives the same report from your per-topic scores.
6. **Weak-spot tracking** — mistakes are counted per rule; weak rules come back more
   often in reviews and extra practice, and the home screen shows a "Weak spots" card.
7. **Spaced repetition (mastery = proof over days, not one session)** — after the
   lesson, a review waits tomorrow, in 3 days and in 7 days (Leitner boxes), using a
   different exercise type each time. Fail one and the rule is re-taught before a
   fresh question. A lesson is only "mastered" after all reviews pass.
8. **Daily Verb Widget** — pick up to 3 verbs (or use the level-based suggestions);
   a second home-screen widget shows one verb at a time in a random tense
   (present simple → conditional), random form (positive / negative / question),
   with the sentence, the tense name, a "when to use it" line, one extra example and
   the verb's forms (go / went / gone / going). Tapping opens a mini exercise on that
   exact card. Mark cards "**I know this**" or "**Show again**" — show-again cards
   return about twice as often. Rotation honors your chosen times-per-day (1/2/3/6)
   and quiet hours. All sentences are generated offline — no AI calls.
9. **Level-up test** — all topics of a level mastered → 8 hard questions, need 6
   right to move up (A1 → A2 → B1 → B2 → C1).
10. **Reminders without opening the app** — a notification with a micro-review roughly
   every 2 hours, plus a level/streak home-screen widget showing progress. Tapping
   either widget opens the app.
11. **Quick recall + streak freeze** — a 1-minute, 5-question recall of anything
   already learned (weak topics first) keeps the streak alive on busy days; a
   streak freeze (earned every 5 active days, max 1) saves the streak if a whole
   day is missed. Mastered topics now come back every 14 days for long-term
   retention, and reminders turn gentle when you have been away.

## Built on learning science (how people learn grammar fastest)

Every method in this app is backed by published second-language-acquisition research:

- **Study a rule on purpose, then practice it** — meta-analyses (Norris & Ortega 2000; Spada & Tomita 2010) found explicit instruction beats hoping to absorb grammar from exposure. Every lesson here shows a short rule first.
- **Retrieve from memory, don't re-read** — Kim & Webb's 2022 meta-analysis (48 experiments) showed self-testing and spaced recall beat re-studying. Exercises force production; reviews come back on expanding intervals.
- **Self-correct before seeing the answer** — Lyster & Saito's 2010 meta-analysis found prompts (pushing learners to repair their own error) beat recasts (showing the correct version). So one wrong answer gets a nudge and a second try before the model answer appears.
- **Produce the pattern yourself, in your own words** — structural priming studies (McDonough and colleagues) show that producing a just-learned pattern, varied across your own vocabulary, builds the abstract rule. That is why every practice set ends with a "write your own sentence" exercise read by the AI judge.
- **Learn chunks, not just rules** — research on formulaic language (Wray, Conklin & Schmitt) estimates 50–80% of fluent speech is fixed multi-word blocks. Every lesson card includes "say these as one block" chunks.

## Accessibility first (easier for one = easier for everyone)

This follow-up research pass applied the curb-cut effect and Universal Design for Learning (UDL) to every screen. Evidence used: WCAG 2.1 guidance, dyslexia and text-adjustment research (Sustainability 2025 review; UDL framework papers), and the curb-cut literature — features built for disabled learners become everyday conveniences for everyone (captions, TTS, larger text, plain words).

What the app does because of it:

- **Adjustable text size (A / A+ / A++)** on the home screen, remembered between sessions — the single most-requested accessibility feature in learning-app research. Helps dyslexic and low-vision learners first; on a sunny bus, everyone.
- **Hear any rule out loud** — every lesson has a "Hear this pattern" button (text-to-speech) — multimodal representation per UDL; also how commuters learn with their ears.
- **Never color-only** — the highlighted "changing word" in examples is now bold + underlined + colored (WCAG 1.4.1), so color-blind learners lose nothing.
- **Screen-reader friendly feedback** — correctness, corrections, and "AI is judging" states announce themselves (Compose live regions), no tapping around to discover the verdict.
- **Plain words everywhere** — the v9 jargon purge (no "V2/V3", no "auxiliary") is exactly the "easy language" curb cut: clearer for cognitive disabilities, clearer for every non-native speaker.

## Curriculum (v1)

| Level | Topics |
|---|---|
| A1 Beginner | verb to be · be-questions · present simple · present continuous · a/an/the · plurals + there is/are · pronouns · possessive adjectives · imperatives · question words · possessive 's · can |
| A2 Elementary | past simple · past continuous · comparatives/superlatives · going to · will |
| B1 Intermediate | present perfect vs past simple · present perfect continuous · used to & would · future forms · question tags · gerunds & infinitives · 1st/2nd conditionals · modals · connectors (although/however/despite) |
| B2 Upper-Intermediate | narrative tenses · reported speech · passive · relative clauses · future perfect & continuous · modals of deduction · unreal past (wish/if only) · advanced conditionals (inverted/mixed) |
| C1 Advanced | inversion · third/mixed conditionals · cleft sentences · participle clauses · verb + preposition + -ing patterns · short answers (so do I / neither have I) · formal linkers (furthermore, nonetheless, consequently) |

The main teaching path is **B1 → B2**: all 16 topics at those levels carry a guided
-discovery "Notice" step and richer, harder question sets, aligned with the CEFR
B1/B2 grammar syllabus (British Council / English Grammar Profile).

60 lessons · 336 practice questions + the 15-question optional placement test are bundled offline in
`app/src/main/java/com/example/grammardaily/data/GrammarCurriculum.kt` and
`QuestionBank.kt`. Recent additions (benchmarked against englishgrammarpractice.com):
negatives, subject–verb agreement, stative verbs, collocations, hedging, nominalization,
pronouns, question forms, prepositions of time, adverbs of frequency, too/enough,
past perfect, imperatives, possessive ’s, and/but/so/because, countable vs uncountable,
so vs such and lend vs borrow — plus a **Mistake Clinic** (34 classic wrong→right cards with one-tap
practice), a **mixed quiz** (10 random questions from the whole course) and **lesson
search**.

The UI (Build 25) follows the patterns of the top learning apps: a **bottom tab bar**
(Learn / Path / Practice / More), a **fully visible lesson path** — all 50 lessons grouped
by CEFR level with per-level progress and today's lesson highlighted — a **Practice hub**
tab (reviews, quick recall, mixed quiz, weak spots, mistake clinic), **level checkpoint
nodes** between the CEFR levels (pass your level → the level-up test sits right on the
path), smooth **tab transition animations**, a **celebration screen** when a practice round
ends (scale-in score, perfect-round callout), and a warm green **Material 3 theme** with
full dark-mode support.

**Fairer answer checking (Build 27).** Sometimes more than one answer is right, and the app now
knows that: fix-the-mistake and reorder exercises carry a list of alternate correct wordings
(`fixAlts` / `reorderAlts`) that are accepted exactly like the canonical answer; when you paste a
cloud API key (Kilo, cheapllm.shop, etc.) the cloud AI arbitrates close near-misses instead of the
hard local rule rejecting them; and typed/type/listen exercises work with plain exact-match even
when **no** AI is configured at all.

**Understand, don't memorize (Build 28).** Every one of the 56 lessons now opens with a
"Notice" step (a small real-life contrast the learner answers before seeing the rule), each
lesson carries a small pictogram in the path and lesson header, the 6 fix-the-mistake
exercises that reused the taught sentence were replaced with fresh ones, and every practice
round now ends with a "Remember" card: the plain-words rule, the pattern, and one example.

The home-screen **widget** now teaches too: it shows today's lesson with a real **use case**
("Use it when: ...") and one example sentence, plus a **mistake of the day** — one classic
wrong→right card from the Mistake Clinic, picked to match the learner's level and rotated
every day.

**AI Coach (Build 29).** Every mistake the learner makes in lessons, quizzes and reviews is now
logged (what was asked, what they wrote, what was right). The new **AI Coach** section in the
Practice tab sends those real mistakes to the AI (cloud key first, on-device model as fallback)
and gets back a personal plan: which lessons to focus on and why, in plain words, plus a
ready-made "Practice my plan" exercise set built from the AI-chosen lessons. With no AI at all
it still produces a sensible offline plan from the mistake log.

**Real beginner path (Build 30).** The first screen now offers three honest doors: "I'm a
complete beginner — start from A1", "Check my level first", and "Start learning — from B1".
Choosing beginner starts a 12-lesson A1 path in true teaching order (be → be-questions →
present simple → present continuous → articles → plurals → pronouns → possessive
adjectives → imperatives → question words → possessive 's → can). Present continuous now
lives in A1 where it belongs. Every one of the 60 lessons also got a **second fix pair and a
second reorder sentence**, so reviews rotate between different sentences instead of repeating
the same one. 60 lessons · 336 questions · 120 fix pairs · 120 reorder sentences, all offline.

## Tech

- Kotlin + Jetpack Compose (Material 3), single Activity
- Jetpack Glance for the home-screen widget
- WorkManager for the 2-hourly reminder + widget refresh
- SharedPreferences for progress (offline-first, no account needed)

## Build

```bash
# in Android Studio: File > Open, select this folder, then Run
./gradlew assembleDebug
```

Requires JDK 17. Android Studio will set up the Gradle wrapper automatically on first
sync (or run `gradle wrapper` once if you build from the command line).

## Project layout

```
app/src/main/java/com/example/grammardaily/
  MainActivity.kt        # navigation between home / test / lesson / quiz
  GrammarApp.kt          # channel + reminder scheduling on startup
  data/
    Models.kt            # Level, Topic, QuizQuestion
    GrammarCurriculum.kt # lessons + question bank (offline content)
    Placement.kt         # full test assembly + score-to-level mapping
    ProgressStore.kt     # persistent progress (level, mastery, streak)
  notify/
    ReminderWorker.kt    # periodic notifications + widget refresh
  ui/
    Screens.kt           # Home, Lesson, Quiz composables
  widget/
    GrammarWidget.kt     # Glance home-screen widget
```

## The two AIs

The app has two AI roles, and the names on screen mean different things:

- **Laya — the judge.** Silent. It never writes text; it only decides
  right / wrong on your typed answers, fully offline. Named after the
  open-source decision-model idea (typed decisions, no talking). Under the
  hood it currently runs a small on-device model (Gemma 3 1B) in
  decision mode; when a real Laya Android runtime ships, the judge can be
  swapped without touching the rest of the app.
- **The AI — the talker.** A normal generative AI that writes:
  essay grades and feedback, level reports on your placement test. Same
  on-device model today, but used in its normal, talking mode.

One download powers both roles. Without it, a built-in checker
does the judging and says so honestly.

### Making it fast: two honest options

The on-phone 1B model can be slow, especially on cheaper phones. Two ways
to speed things up, both optional and additive:

1. **A bigger model on strong phones.** The app checks how much RAM your
   phone has. With ~6 GB or more it offers a smarter 4B model (2.4 GB,
   Gemma 3 4B int4) as the recommended download; smaller phones are pointed
   at the 529 MB 1B, which is the right fit for them. Both run fully
   offline after one download, and the download resumes where it stopped.
2. **A free cloud AI key (the fast path).** In the Laya card you can paste
   a free API key from Kilo (kilo.ai), cheapllm.shop, Nvidia (build.nvidia.com), Groq, or OpenRouter — or pick **Custom** and paste any OpenAI-compatible base URL, model name, and key.
   With a key on, every AI answer \u2014 judging, essays, level reports,
   \u201cWhy?\u201d explanations \u2014 comes from a fast hosted model (e.g. Llama
   3.1 8B) in about a second. No key, no internet, or a provider hiccup:
   it silently falls back to the on-phone model, and without that to the
   built-in checker.

**Privacy, stated plainly:** while the cloud AI is on, your written answers
and essays are sent to that provider's servers to be checked. Turn it off
and nothing ever leaves the phone.

### How answers are checked (v20)

Judging is layered so the small on-device model can never sink a correct
answer or float a wrong one:

1. **Exact/fuzzy match** — right answers are accepted instantly, no AI.
2. **Deterministic diagnosis** — pure word-by-word logic says *what* is
   wrong ("the blank needs different words", "your answer still has the
   original mistake", "all the words are right but the order is not").
   Clear-cut wrong answers are settled here; no AI can override them.
3. **AI judge (Laya)** — only for genuinely open answers (free writing,
   translations, alternative wordings).
4. **Safety nets** — a correct answer can never be marked wrong, and a
   garbled AI reply is reported honestly instead of guessed.

Wrong answers show the diagnosis immediately, and with a cloud AI key set
a one-sentence "why" explanation is fetched automatically. Every results
screen ends with a "Look at these again" list of missed items and a "What
this practice taught" recap.

### Made for grammar teachers and forgetters (v21)

- **Adaptive reviews.** A forgotten topic drops a box and comes back
  tomorrow instead of waiting out a fixed interval. Mastery is something
  you keep earning, not a badge you own forever.
- **Mistake patterns (📈 Progress).** The app logs every answer and shows
  your last-30-days accuracy plus the grammar families you slip on most
  (past tenses, articles, conditionals...), so practice targets the real
  problem.
- **Backup & restore.** One small JSON file in Settings carries your
  streak, level, boxes, and history. Reinstalling the app no longer means
  starting over.
