# Dictionary Android App

An Android English dictionary application powered by the [Free Dictionary API](https://dictionaryapi.dev/).

## Features
- **Instant Word Lookup**: Search English words with phonetic transcriptions, parts of speech, definitions, examples, synonyms, and antonyms.
- **Audio Pronunciation & TTS Fallback**: Plays native audio pronunciations cleanly via asynchronous `MediaPlayer` with Android `TextToSpeech` fallback when no audio URL is available.
- **Clickable Synonyms & Antonyms**: Tap any synonym or antonym to immediately look up that word.
- **Search History & Bookmarks**: Automatically tracks recent searches and lets you save/manage favorite words locally via `SharedPreferences`.
- **Copy & Share**: Copy or share a word and its definitions with a single tap.
- **Word of the Day / Random Lookup**: Explore sample words from the home bar.
- **Resilient Networking & Error States**: Handles 404/not-found words, empty payloads, offline errors, and retry actions gracefully without blocking the UI.

## Tech Stack
- **Language**: Java 8
- **UI**: AndroidX AppCompat, Material Components, RecyclerView, CardView, NestedScrollView
- **Networking**: Retrofit 2 + Gson + OkHttp
- **API**: `https://api.dictionaryapi.dev/api/v2/entries/en/{word}`

## Getting Started
1. Open the repository root in **Android Studio** (or set `sdk.dir` in `local.properties`).
2. Sync Gradle and run the `app` configuration on an emulator or Android device (`minSdk 24`).
3. Run unit tests:
   ```bash
   ./gradlew test
   ```
