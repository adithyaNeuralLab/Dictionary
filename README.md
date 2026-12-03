# Dictionary Android App

An Android English dictionary application built with Java and Material Components, powered by the [Free Dictionary API](https://dictionaryapi.dev/).

## Features

- **Instant Word Lookup**: Search English words to view phonetic transcriptions, parts of speech, definitions, usage examples, synonyms, and antonyms.
- **Homograph Merging**: Automatically combines multiple API entries for the same word (e.g., noun and verb forms) and deduplicates phonetics.
- **Audio Pronunciation & TTS Fallback**: Streams native pronunciation audio asynchronously via `MediaPlayer` (handling protocol-relative and HTTPS URLs) and provides built-in Android `TextToSpeech` playback.
- **Clickable Synonyms & Antonyms**: Tap any synonym or antonym chip to look up that word immediately.
- **Search History & Bookmarks**: Automatically saves your recent searches (up to 15 words) as quick-access chips and lets you bookmark favorite words locally via `SharedPreferences`.
- **Copy & Share**: Copy formatted definitions to the clipboard or share them via Android's share sheet with one tap.
- **Random Word Discovery**: Explore curated sample words directly from the top bar.
- **Resilient Networking & Error States**: Cancels stale in-flight requests, gracefully handles 404/not-found responses, empty payloads, and offline errors, and provides a one-tap retry action.

## Tech Stack & Requirements

- **Language**: Java 8
- **Android SDK**: `minSdk 24` (Android 7.0) · `targetSdk 31` · `compileSdk 31`
- **Build Tool**: Gradle (Android Gradle Plugin `4.2.1`)
- **UI**: AndroidX AppCompat, Material Components, ConstraintLayout, CardView, RecyclerView, NestedScrollView
- **Networking**: Retrofit `2.9.0`, Gson Converter, OkHttp
- **Testing**: JUnit `4.13.2`, AndroidX Test, Espresso
- **API**: `https://api.dictionaryapi.dev/api/v2/entries/en/{word}`

## Project Structure

```text
app/src/
├── main/
│   ├── AndroidManifest.xml
│   ├── java/com/example/dictionary/
│   │   ├── MainActivity.java                 # Main screen, search, TTS, history & favorites UI
│   │   ├── RequestManager.java               # Retrofit/OkHttp client & API error handling
│   │   ├── OnFetchDataListener.java          # API response callback interface
│   │   ├── OnWordClickListener.java          # Synonym/antonym chip click callback
│   │   ├── Adapters/
│   │   │   ├── MeaningAdapter.java           # Parts of speech, definitions & synonym/antonym chips
│   │   │   ├── DefinitionAdapter.java        # Individual definitions & usage examples
│   │   │   └── PhoneticsAdapter.java         # Phonetic items & async MediaPlayer playback
│   │   ├── Models/                           # ApiResponse, Meanings, Definitions, Phonetics
│   │   ├── Storage/
│   │   │   └── WordPreferencesManager.java   # SharedPreferences storage for history & favorites
│   │   ├── Utils/
│   │   │   ├── DictionaryUtils.java          # Sanitization, response merging, formatting helpers
│   │   │   └── UiChipHelper.java             # Dynamic Material chip helper
│   │   └── ViewHolders/                      # RecyclerView ViewHolders
│   └── res/                                  # Layouts, drawables, colors, strings & themes
└── test/java/com/example/dictionary/
    ├── DictionaryUtilsTest.java              # Unit tests for utilities & formatting
    └── ExampleUnitTest.java
```

## Getting Started

1. Clone the repository and open the root folder in **Android Studio** (or create a `local.properties` file pointing to your Android SDK via `sdk.dir=...`).
2. Sync Gradle and run the `app` configuration on an emulator or physical Android device (API 24+).
3. Run the local unit tests:

   ```bash
   # macOS / Linux
   ./gradlew test

   # Windows
   gradlew.bat test
   ```

## Recent Updates

- Unpacked the full Android Studio project structure and removed the legacy archive (`DictionaryApp.zip`).
- Added `RequestManager` cancellation, HTTP status handling, homograph response merging, and network timeout configuration.
- Fixed phonetic audio playback lifecycle (`MediaPlayer` async preparation and proper release) and added Android `TextToSpeech` support.
- Added persistent search history chips, favorite word bookmarks, copy/share actions, random word lookup, and Material loading/error states.
- Added unit tests in `DictionaryUtilsTest` covering query sanitization, audio URL normalization, deduplication, response merging, and share formatting.
