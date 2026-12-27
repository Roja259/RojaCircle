package com.roja.rojacircle.data

import kotlinx.coroutines.delay

/**
 * Local, rule-based replies for v1 of RojaCircle — a general friendly
 * chat app for everyday questions.
 *
 * Topics: weather, films and movies, traffic, news, places to visit,
 * food, music, sports, travel, and simple daily questions, plus
 * friendly small talk (greetings, jokes, good morning / good night).
 *
 * This version has no API key and no network, so it cannot show live
 * weather, traffic, news, or movie showtimes yet. For those topics it
 * gives a clear demo reply and says a live data service will be
 * connected later. It never makes up live information.
 *
 * A real AI model and live data services can later replace this class
 * behind the same [AiRepository] interface without touching the UI.
 */
class FakeAiRepository(
    private val replyDelayMillis: Long = 900L
) : AiRepository {

    private var jokeIndex = 0
    private var movieIndex = 0

    override suspend fun replyTo(userMessage: String): String {
        delay(replyDelayMillis) // simulate "thinking" so the typing indicator shows
        val original = userMessage.trim()
        val text = original.lowercase()

        return when {
            text.isEmpty() ->
                "I'm here 😊 Ask me about weather, movies, traffic, " +
                    "news, or places — or just say hi."

            text.isGreeting() ->
                "Hello! 👋 Nice to see you. We can chat about anything " +
                    "daily — weather, a good film, traffic, news, places " +
                    "to visit, food, or music. What would you like today?"

            text.containsAny("how are you", "how r you", "how's it going", "how is it going") ->
                "I'm doing well, thank you 😊 How is your day going? " +
                    "Tell me what you are up to, or ask me anything."

            text.containsAny("what can you do", "options", "menu", "help me") ->
                "Here are some things you can ask me:\n\n" +
                    "🌦️ Weather — \"What is the weather today?\"\n" +
                    "🎬 Films — \"Suggest a good movie\"\n" +
                    "🚗 Traffic — \"How is the traffic?\"\n" +
                    "📰 News — \"Tell me today's news\"\n" +
                    "📍 Places — \"Places to visit near me\"\n" +
                    "🍽️ Food, 🎵 music, ⚽ sports, ✈️ travel\n" +
                    "💬 Or just chat, like friends\n\n" +
                    "Tap a suggestion below or type your question."

            // ---- Weather (live data needs an API later) ----
            text.containsAny("weather", "rain", "sunny", "temperature", "forecast", "cold outside", "hot outside") ->
                "I can't check live weather yet 🌦️ This version works " +
                    "offline with demo replies, so I don't want to guess " +
                    "and give you wrong information.\n\n" +
                    "A weather service will be connected in a later " +
                    "version. Then you can ask \"Weather in Greer?\" and " +
                    "get the real temperature and rain chance.\n\n" +
                    "For now, tell me your city and what you are planning — " +
                    "I can help you think about what to wear or carry."

            // ---- Traffic (live data needs an API later) ----
            text.containsAny("traffic", "road", "route", "drive", "driving", "directions", "how long to reach") ->
                "I can't see live traffic yet 🚗 This version works " +
                    "offline, so I don't know about delays or road work " +
                    "right now.\n\n" +
                    "Live traffic and routes will come when a maps service " +
                    "is connected later.\n\n" +
                    "General tip: leave a little early in morning and " +
                    "evening peak hours, and check your maps app before " +
                    "a long drive. Where are you going today?"

            // ---- News (live data needs an API later) ----
            text.containsAny("news", "headline", "what happened today", "latest update") ->
                "I can't read today's news yet 📰 This version has no " +
                    "internet connection, so anything I said would be old " +
                    "or made up — and I don't want to do that.\n\n" +
                    "A news service will be connected in a later version. " +
                    "Until then, what kind of news do you like — local, " +
                    "India, USA, sports, or films?"

            // ---- Films / movies ----
            text.containsAny("movie", "film", "watch", "cinema", "showtime") ->
                nextMovieSuggestion()

            // ---- Places ----
            text.containsAny(
                "place", "places", "visit", "near me", "restaurant",
                "cafe", "coffee", "park", "shopping", "mall"
            ) ->
                "I would love to help you find a place 📍\n\n" +
                    "I can't search live places or opening hours yet — " +
                    "that needs a places service, coming in a later version.\n\n" +
                    "Tell me your city and what you feel like — a quiet " +
                    "park, coffee, shopping, or a nice dinner — and I'll " +
                    "help you plan what to look for."

            // ---- Food ----
            text.containsAny("food", "eat", "hungry", "recipe", "cook", "breakfast", "lunch", "dinner") ->
                "Food talk is my favourite 🍽️\n\n" +
                    "Easy ideas for today: vegetable upma or poha for " +
                    "breakfast, dal + rice + a simple curry for lunch, " +
                    "or dosa / idli for a light dinner.\n\n" +
                    "What do you have at home? Tell me 2–3 ingredients " +
                    "and I'll suggest something simple to make."

            // ---- Music ----
            text.containsAny("music", "song", "songs", "listen", "playlist") ->
                "Music makes every day better 🎵\n\n" +
                    "What mood are you in — happy and energetic, calm, " +
                    "old classics, or new film songs? Tell me the mood " +
                    "and the language, and I'll suggest what to listen to."

            // ---- Sports ----
            text.containsAny("sport", "cricket", "football", "soccer", "match", "score") ->
                "I can't check live scores yet ⚽ This version works " +
                    "offline, so I don't know today's match results.\n\n" +
                    "Live scores will come with a sports service later. " +
                    "Which team do you support?"

            // ---- Travel ----
            text.containsAny("travel", "trip", "vacation", "holiday", "flight", "hotel", "tour") ->
                "A trip sounds lovely ✈️\n\n" +
                    "I can't check live flights or hotel prices yet — " +
                    "that needs travel services in a later version.\n\n" +
                    "Tell me where you want to go and how many days you " +
                    "have, and I'll help you make a simple plan: places " +
                    "to see, food to try, and what to pack."

            // ---- Daily questions ----
            text.containsAny("what day", "what time", "date today", "today's date") ->
                "Good question 🕐 This demo version doesn't read your " +
                    "phone clock yet, so please check the time on your " +
                    "screen. In a later version I can answer this directly.\n\n" +
                    "Anything else I can help with — weather, movies, " +
                    "traffic, or places?"

            text.containsAny("who are you", "your name", "rojacircle") ->
                "I'm RojaCircle 💜 — a friendly chat app for everyday " +
                    "questions: weather, films, traffic, news, places, " +
                    "food, music, and simple daily talk.\n\n" +
                    "Right now I reply with built-in demo answers (no " +
                    "internet yet). Live information will be connected " +
                    "in a later version."

            text.containsAny("joke", "make me laugh", "funny") ->
                nextJoke()

            text.containsAny(
                "sad", "tired", "bored", "lonely", "stressed",
                "feeling low", "not feeling well", "sick"
            ) ->
                "I'm sorry you are feeling this way 💜 Please rest, " +
                    "drink some water, and take it slow today.\n\n" +
                    "We can just talk for a while, or I can tell you a " +
                    "small joke or suggest a feel-good movie. " +
                    "What sounds nice?"

            text.containsAny("thank", "thanks") ->
                "You're welcome 😊 Happy to help. Anything else — " +
                    "weather, a movie, traffic, or just chat?"

            text.containsAny("bye", "good night", "goodnight", "see you") ->
                "Good night 🌙 Rest well and take care. " +
                    "See you tomorrow!"

            text.containsAny("good morning") ->
                "Good morning ☀️ Hope you slept well. " +
                    "What is your plan for today?"

            else ->
                "I hear you 💬 You said: \"$original\"\n\n" +
                    "I'm still learning — this is a demo reply, with no " +
                    "internet or live information connected yet. " +
                    "Try asking about weather, films, traffic, news, " +
                    "places, food, or music — or tap a suggestion below."
        }
    }

    // ------------------------------------------------------------ suggestions

    private fun nextMovieSuggestion(): String {
        val suggestions = listOf(
            "Movie time 🎬\n\n" +
                "I can't check new releases or showtimes yet — that " +
                "needs a movies service in a later version.\n\n" +
                "For a feel-good evening, a light comedy or a warm " +
                "family film is always a safe pick. What kind do you " +
                "like — comedy, drama, action, or romance?",
            "Let's pick a film 🎬\n\n" +
                "Tell me your mood and language — Telugu, Hindi, or " +
                "English — and whether you want something new or an " +
                "old favourite. Live showtimes will come later when " +
                "a movies service is connected.",
            "Good choice, a film sounds perfect 🎬\n\n" +
                "Rainy or cold day? A slow, heart-warming drama with " +
                "hot tea. Happy mood? A comedy with good songs.\n\n" +
                "Which mood are you in today?"
        )
        val suggestion = suggestions[movieIndex % suggestions.size]
        movieIndex++
        return suggestion
    }

    private fun nextJoke(): String {
        val jokes = listOf(
            "Okay, one small joke 😄\n\n" +
                "Why did the phone go to the doctor?\n" +
                "Because it had a virus! 📱\n\n" +
                "Your turn — tell me something funny from your day.",
            "Here is one 😄\n\n" +
                "What do you call a fish without eyes?\n" +
                "A fsh! 🐟\n\n" +
                "Want another one, or shall we talk about movies?",
            "Small joke for you 😄\n\n" +
                "Why did the traffic light turn red?\n" +
                "Because it was embarrassed to change in front of " +
                "everyone! 🚦"
        )
        val joke = jokes[jokeIndex % jokes.size]
        jokeIndex++
        return joke
    }

    // ---------------------------------------------------------------- helpers

    private fun String.containsAny(vararg needles: String): Boolean =
        needles.any { contains(it) }

    /** Word-boundary greeting check, so "this" / "which" don't match "hi". */
    private fun String.isGreeting(): Boolean =
        Regex("^(hi|hello|hey|namaste)\\b").containsMatchIn(this)
}
