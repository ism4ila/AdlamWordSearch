<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.webp" width="120" alt="Adlam Word Search">
</p>

<h1 align="center">𞤐𞤑 — Adlam Word Search</h1>

<p align="center">
  A word-search puzzle game built around the <strong>Adlam script</strong> (𞤀𞤣𞤤𞤢𞤥), the writing system for the Fula/Pulaar language spoken across West Africa.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/minSdk-26-green" alt="Min SDK 26">
  <img src="https://img.shields.io/badge/targetSdk-35-blue" alt="Target SDK 35">
  <img src="https://img.shields.io/badge/Kotlin-2.1-purple" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-1.7.6-blue" alt="Compose">
</p>

---

## 🎮 Gameplay

Find Adlam words hidden in a letter grid by dragging across cells. Three game modes, four difficulties, and eight word themes.

| Mode | Description |
|------|-------------|
| **Classic** | Find the Adlam words shown in the word list |
| **Riddle** | Words are hidden — only the translation is shown as a clue |
| **Timed** | Race against the clock (2–8 minutes depending on difficulty) |

### Difficulties
| Level | Grid Size | Word Count |
|-------|-----------|------------|
| Easy | 8×8 | 6 words |
| Medium | 12×12 | 10 words |
| Hard | 15×15 | 14 words |
| Extreme | 20×20 | 18 words |

### Themes
🦁 Animals · 👨‍👩‍👧‍👦 Family · 🌿 Nature · 🫀 Body · 🍲 Food · 🎨 Colors · 🔢 Numbers · 📦 Objects

---

## ✨ Features

- **Native Adlam rendering** — bundled NotoSansAdlam font, proper RTL layout
- **8 word themes** with 15–25 vocabulary words each, loaded from JSON
- **Dictionnaire intégré** (built-in dictionary) — browse all words, track unlocked vocabulary
- **3 game modes** — Classic, Riddle (translation clues), Timed
- **Hints system** — 3 hints per game, costs in-game coins
- **Coin economy** — earn coins by playing, spend on hints
- **Leaderboard** — top 10 scores per difficulty, stored in Room database
- **Google Play Billing** — buy coins, remove ads (IAP ready)
- **Multi-language** — Adlam, Français, English, العربية
- **Sound effects & haptics** — click, success, victory sounds with vibration feedback
- **Confetti animation** — custom Canvas particle system on victory
- **Share your score** — native Android share intent

---

## 🛠 Tech Stack

- **100% Kotlin** — with Jetpack Compose for UI
- **Material 3** — dark color scheme
- **Room** — local high-score persistence
- **Navigation Compose** — type-safe routes with arguments
- **Google Play Billing v6** — in-app purchases
- **SharedPreferences** — settings & coin storage
- **Coroutines + StateFlow** — reactive state management

No Hilt/Dagger, no Firebase, no Coil — lightweight and dependency-minimal.

---

## 📱 Screenshots

| Home | Selection | Game | Victory |
|------|-----------|------|---------|
| Play, Scores, Lexique, Shop | Theme + Difficulty + Mode | Drag-to-select grid | Score, stars, share |

---

## 🏗 Build & Run

```bash
# Clone
git clone https://github.com/ism4ila/AdlamWordSearch.git

# Open in Android Studio, or build with Gradle:
./gradlew assembleDebug
```

Requires **Android Studio Hedgehog+** and **JDK 17+**.

---

## 📂 Project Structure

```
app/src/main/java/com/adlam/wordsearch/
├── MainActivity.kt
├── navigation/
│   ├── Screen.kt          # Route definitions
│   └── NavGraph.kt        # Navigation host + transitions
├── viewmodel/
│   └── GameViewModel.kt   # Game state, timer, drag logic
├── model/
│   ├── GridModel.kt       # GridCell, PlacedWord, Direction
│   └── ScoreModel.kt      # Room ScoreEntity
├── engine/
│   ├── GridGenerator.kt   # Word placement algorithm
│   ├── GridSolver.kt      # Selection validation + magnetic snap
│   └── GameScore.kt       # Scoring formula
├── data/
│   ├── WordDatabase.kt    # Room database
│   ├── ScoreDao.kt        # Score queries
│   ├── ScoreRepository.kt # Score data access
│   ├── WordRepository.kt  # Word loading from JSON assets
│   └── SettingsRepository.kt  # SharedPreferences wrapper
├── billing/
│   └── BillingManager.kt  # Google Play Billing
├── ui/
│   ├── screens/           # 8 composable screens
│   ├── components/        # AdlamText, WordGrid, GridCell
│   ├── theme/             # Colors, typography, MaterialTheme
│   ├── LexiqueData.kt     # Word → translation map
│   └── SoundManager.kt    # MediaPlayer + haptics
└── util/
    └── LanguageManager.kt # Per-app locale switching

app/src/main/assets/
├── fonts/NotoSansAdlam-Regular.ttf
└── words/                 # 8 JSON theme files (animals.json, etc.)
```

---

## 🧪 Tests

```bash
# Unit tests
./gradlew test

# Instrumented tests (requires device/emulator)
./gradlew connectedAndroidTest
```

---

## 📋 Roadmap

See [FEATURE_AUDIT.md](FEATURE_AUDIT.md) for the full audit and prioritized to-do list.

Highlights planned for v1.1:
- Cell-level selection highlighting
- Onboarding tutorial
- Daily challenge
- Localized lexicon translations (currently French-only)
- Time's Up differentiated screen
- Dark/light theme toggle

---

## 📄 License

MIT — see [LICENSE](LICENSE) for details.

---

<p align="center">
  Made for the Adlam-speaking community · 𞤊𞤵𞤤𞤩𞤫 𞤳𞤢 𞤲𞤫𞤯𞥆𞤮
</p>
