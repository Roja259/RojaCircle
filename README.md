# RojaCircle

**RojaCircle is a friendly chat app for everyday questions** — built
from scratch with **Kotlin** and **Jetpack Compose**. Ask about the
things you check every day, in one simple conversation:

| Topic | Example |
| --- | --- |
| 🌦️ Weather (**live**) | "Weather in Greer" |
| 🎬 Films | "Suggest a good movie" |
| 🚗 Traffic | "How is the traffic?" |
| 📰 News | "Tell me today's news" |
| 📍 Places | "Places to visit near me" |
| 🍽️ Food, 🎵 music, ⚽ sports, ✈️ travel | "What should I cook today?" |
| 💬 Friendly chat | Greetings, jokes, good morning / good night — just talk |

> **Status: v1.1 (in progress).** **Weather is live**: ask
> "Weather in Greer" (any city) and the app fetches real current
> weather from [Open-Meteo](https://open-meteo.com) — free, no API
> key needed. Other topics (films, traffic, news, places, …) still
> use local, rule-based demo replies from `FakeAiRepository` and say
> clearly that live data is not connected yet, instead of guessing.
> More live services and a real AI model will be connected in later
> versions behind the same `AiRepository` interface — no UI changes
> needed.

## Example conversation

> **User:** Weather in Greer
> **RojaCircle:** 🌦️ Weather in Greer, South Carolina, United States
> Now: 48°F, sunny and clear. Feels like 41°F.
> Today: high 49°F, low 35°F. Rain chance 1%.
> Humidity 65% • Wind 11 mph
> (Live weather from Open-Meteo)

_(Numbers above are an example — the app shows the real weather at
the moment you ask. If you ask "What is the weather today?" without
a city, RojaCircle asks which city, and remembers your last city
for next time.)_

> **User:** Suggest a good movie
> **RojaCircle:** Movie time 🎬 For a feel-good evening, a light
> comedy or a warm family film is always a safe pick. What kind do
> you like — comedy, drama, action, or romance?

## Features

- 💬 Friendly chat screen with a violet-to-pink gradient theme,
  rounded message bubbles, timestamps, and auto-scroll
- 👋 Welcome card with tappable example questions
- 🌦️ **Live weather** for any city, shown as a weather card
  (current temperature, feels-like, today's high/low, rain chance,
  humidity, wind) via Open-Meteo
- 🏷️ Topic chips — Weather, Movies, Traffic, News, Food, Music —
  one tap sends a starter question
- 🎬 Everyday topics: films, traffic, news, places, food, music,
  sports, travel, and simple daily questions (demo replies for now)
- ⌨️ "RojaCircle is typing…" indicator while a reply is generated
- 🗑️ Clear-chat action
- 🌗 Light and dark themes (Material 3)
- 🧪 Unit tests for chat replies, weather parsing/intent, and the
  chat ViewModel

## Tech stack

| Area | Choice |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM (Compose UI → ViewModel → Repository) |
| State | `StateFlow` + `collectAsState` |
| Async | Kotlin Coroutines |
| Network | `HttpURLConnection` + Gson (Open-Meteo weather API, no key) |
| Build | Gradle (Kotlin DSL) + version catalog (`gradle/libs.versions.toml`) |
| Min / target SDK | 26 / 33 |

## Project structure

```
app/src/main/java/com/roja/rojacircle/
├── MainActivity.kt              # entry point, sets the Compose content
├── data/
│   ├── ChatMessage.kt           # message model + Sender enum
│   ├── AiRepository.kt          # interface: where replies come from
│   ├── RojaCircleRepository.kt  # routes weather → live, others → demo
│   ├── WeatherService.kt        # Open-Meteo API + weather intent/parsing
│   └── FakeAiRepository.kt      # demo replies for everyday topics
└── ui/
    ├── chat/
    │   ├── ChatScreen.kt        # Compose chat UI
    │   └── ChatViewModel.kt     # MVVM state + send/clear logic
    └── theme/
        └── Theme.kt             # Material 3 light/dark color schemes
```

## Screenshots

<!-- TODO: after first run, add images to docs/screenshots/ and uncomment:
| Chat (light) | Chat (dark) |
| --- | --- |
| ![Chat light](docs/screenshots/chat-light.png) | ![Chat dark](docs/screenshots/chat-dark.png) |
-->

_Screenshots coming after the first device/emulator run — see
[`docs/screenshots/`](docs/screenshots/README.md)._

## How to run

1. Open this folder in **Android Studio** (Chipmunk 2021.2.1 or newer; AGP 7.2.2, Gradle 7.4.2, JDK 11).
2. Let Gradle sync (it will download dependencies).
3. Run the `app` configuration on an emulator or device (API 26+)
   with internet, then type **"Weather in Greer"**.

No API key or `local.properties` secrets are needed — Open-Meteo is
free and keyless. Weather data by
[Open-Meteo.com](https://open-meteo.com), licensed under CC BY 4.0.

## Roadmap

- [x] Connect live weather service (Open-Meteo)
- [ ] Connect traffic / maps and places service
- [ ] Connect news and movies (releases + showtimes) services
- [ ] Connect a real AI API behind `AiRepository`, key via `local.properties`
- [ ] Persist chat history with Room
- [ ] Voice input + text-to-speech
- [ ] Play Store release

## Author

**Roja Ramani Musham** — Android Developer (Kotlin, Jetpack Compose, MVVM)
