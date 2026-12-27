# RojaCircle

**RojaCircle is a friendly chat app for everyday questions** — built
from scratch with **Kotlin** and **Jetpack Compose**. Ask about the
things you check every day, in one simple conversation:

| Topic | Example |
| --- | --- |
| 🌦️ Weather | "What is the weather today?" |
| 🎬 Films | "Suggest a good movie" |
| 🚗 Traffic | "How is the traffic?" |
| 📰 News | "Tell me today's news" |
| 📍 Places | "Places to visit near me" |
| 🍽️ Food, 🎵 music, ⚽ sports, ✈️ travel | "What should I cook today?" |
| 💬 Friendly chat | Greetings, jokes, good morning / good night — just talk |

> **Status: v1 (in progress).** Replies currently come from a local,
> rule-based `FakeAiRepository`. The app runs with **no API key and no
> network**, so it cannot show live weather, traffic, news, or movie
> showtimes yet — for those topics it gives a clear demo reply instead
> of guessing. Live data services (weather, traffic/maps, news,
> movies) and a real AI model will be connected in later versions
> behind the same `AiRepository` interface — no UI changes needed.

## Example conversation

> **User:** What is the weather today?
> **RojaCircle:** I can't check live weather yet 🌦️ This version works
> offline with demo replies, so I don't want to guess and give you
> wrong information. A weather service will be connected in a later
> version…

> **User:** Suggest a good movie
> **RojaCircle:** Movie time 🎬 For a feel-good evening, a light
> comedy or a warm family film is always a safe pick. What kind do
> you like — comedy, drama, action, or romance?

## Features

- 💬 Friendly chat screen with message bubbles and auto-scroll
- 🌦️ Everyday topics: weather, films, traffic, news, places, food,
  music, sports, travel, and simple daily questions
- ⌨️ "RojaCircle is typing…" indicator while a reply is generated
- ✨ One-tap suggestion chips for common questions
- 🗑️ Clear-chat action
- 🌗 Light and dark themes (Material 3)
- 🧪 Unit tests for the chat replies and the chat ViewModel

## Tech stack

| Area | Choice |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM (Compose UI → ViewModel → Repository) |
| State | `StateFlow` + `collectAsState` |
| Async | Kotlin Coroutines |
| Build | Gradle (Kotlin DSL) + version catalog (`gradle/libs.versions.toml`) |
| Min / target SDK | 26 / 35 |

## Project structure

```
app/src/main/java/com/roja/rojacircle/
├── MainActivity.kt          # entry point, sets the Compose content
├── data/
│   ├── ChatMessage.kt       # message model + Sender enum
│   ├── AiRepository.kt      # interface: where replies come from
│   └── FakeAiRepository.kt  # v1 demo replies for everyday topics (no API key)
└── ui/
    ├── chat/
    │   ├── ChatScreen.kt    # Compose chat UI
    │   └── ChatViewModel.kt # MVVM state + send/clear logic
    └── theme/
        └── Theme.kt         # Material 3 light/dark color schemes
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

1. Open this folder in **Android Studio** (Ladybug or newer).
2. Let Gradle sync (it will download dependencies and generate the wrapper
   jar if missing: **File → Sync Project with Gradle Files**, or run
   `gradle wrapper` once if you have Gradle installed).
3. Run the `app` configuration on an emulator or device (API 26+).

No API key or `local.properties` secrets are needed for v1.

## Roadmap

- [ ] Connect live weather service
- [ ] Connect traffic / maps and places service
- [ ] Connect news and movies (releases + showtimes) services
- [ ] Connect a real AI API behind `AiRepository`, key via `local.properties`
- [ ] Persist chat history with Room
- [ ] Voice input + text-to-speech
- [ ] Play Store release

## Author

**Roja Ramani Musham** — Android Developer (Kotlin, Jetpack Compose, MVVM)
