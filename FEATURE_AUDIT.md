# 🚀 Feature Audit & Enhancement Roadmap

> **App:** Adlam Word Search  
> **Package:** `com.adlam.wordsearch`  
> **Tech stack:** Jetpack Compose + Room + Navigation Compose + Google Play Billing  
> **Min/Target SDK:** 26 / 35  
> **Audit date:** 2026-04-30

---

## 1. 🗺️ App Overview

### Core Purpose
A word-search puzzle game built around the **Adlam script** (𞤀𞤣𞤤𞤢𞤥 — Unicode block U+1E900–U+1E95F), used for the Fula/Pulaar language across West Africa. Players find words on a letter grid by dragging across cells. The app doubles as an **educational tool**: a built-in dictionary tracks which Adlam words the player has unlocked, and the Lexique screen lets users browse/search the full vocabulary with translations.

### Target User
- Fula/Pulaar speakers learning to read/write Adlam script
- Language enthusiasts and linguists interested in African scripts
- Casual word-search puzzle players

### Screens & Routes

| Screen | Route | Description |
|--------|-------|-------------|
| **HomeScreen** | `home` | Launch screen with Play, Scores, Lexique, Shop buttons + best-score badge |
| **SelectionScreen** | `selection` | Theme picker (8 themes), difficulty (4 levels), game mode (classic/riddle/timed) |
| **GameScreen** | `game/{theme}/{difficulty}?mode={mode}` | The playable word-search grid with timer, hints, pause menu |
| **VictoryScreen** | `victory/{score}/{time}/{hints}/{wordsFound}/{theme}/{difficulty}` | Post-game summary, star rating, name entry, share, replay |
| **ScoresScreen** | `scores` | Tabbed high-score leaderboard per difficulty |
| **SettingsScreen** | `settings` | Sound, haptics, language (ff/en/fr/ar) |
| **LexiqueScreen** | `lexique` | Searchable dictionary of all Adlam words + translation + unlock progress |
| **ShopScreen** | `shop` | Coin balance, buy coins (IAP), remove ads (IAP) |

### ViewModels
| ViewModel | Manages |
|-----------|---------|
| **GameViewModel** (`viewmodel/GameViewModel.kt`) | Grid generation, timer, drag/selection logic, word matching, hints, scoring, game state |

> Only **one ViewModel** exists. HomeScreen, SelectionScreen, ScoresScreen, SettingsScreen, LexiqueScreen, ShopScreen all operate directly on repositories or SharedPreferences inside composables — no ViewModel abstraction.

### Data Models
| Model | Type | Location |
|-------|------|----------|
| `WordModel` | data class | `data/model/WordModel.kt` — word + theme |
| `ScoreEntity` | Room `@Entity` | `model/ScoreModel.kt` — id, playerName, score, time, theme, difficulty, hints, date |
| `GridCell` | data class | `model/GridModel.kt` — row, col, letter (String for Adlam surrogates) |
| `PlacedWord` | data class | `model/GridModel.kt` — word, cells list, direction |
| `GridResult` | data class | `model/GridModel.kt` — grid + placedWords |
| `Direction` | enum | `model/GridModel.kt` — HORIZONTAL_RTL, VERTICAL, DIAGONAL_DOWN_RIGHT, DIAGONAL_DOWN_LEFT |
| `GameState` | data class | In `GameViewModel.kt` — full UI state |
| `GameMode` | enum | In `GameViewModel.kt` — CLASSIC, RIDDLE, TIMED |

### Room Database
- **Database:** `WordDatabase` (`adlam_wordsearch.db`) — single entity `ScoreEntity`, version 1
- **DAO:** `ScoreDao` — insert, update name, top 10 by difficulty, best score, clear all

### Dependencies (from `app/build.gradle.kts`)
- Compose BOM, Material 3, Navigation Compose, Lifecycle ViewModel Compose
- Room (runtime + KSP compiler)
- Google Play Billing Client v6+
- No: Coil, Hilt/Koin, DataStore, WorkManager, Firebase, AdMob

---

## 2. ✅ Features Inventory

| Feature | Screen(s) | ViewModel | Status | Quality |
|---------|-----------|-----------|--------|---------|
| Word grid generation with Adlam characters | Game | GameViewModel | ✅ Complete | ⭐⭐⭐ |
| Drag-to-select word finding | Game | GameViewModel | ✅ Complete | ⭐⭐⭐ |
| Magnetic snap dragging (horizontal/vertical/diagonal) | Game | GridSolver | ✅ Complete | ⭐⭐⭐ |
| 8 word themes (animals, family, nature, body, food, colors, numbers, objects) | Selection, Game | — | ✅ Complete | ⭐⭐⭐ |
| 4 difficulty levels (8×8, 12×12, 15×15, 20×20) | Selection, Game | WordRepository | ✅ Complete | ⭐⭐⭐ |
| 3 game modes (Classic, Riddle, Timed) | Selection, Game | GameViewModel | ✅ Complete | ⭐⭐ |
| Timer (count-up for Classic/Riddle, countdown for Timed) | Game | GameViewModel | ✅ Complete | ⭐⭐⭐ |
| Lifecycle-aware timer pause/resume | Game | GameViewModel | ✅ Complete | ⭐⭐⭐ |
| Hint system (3 hints, costs 10 coins each) | Game | GameViewModel | ✅ Complete | ⭐⭐⭐ |
| Pause menu overlay | Game | — | ✅ Complete | ⭐⭐⭐ |
| Word-found success overlay with translation popup | Game | — | ✅ Complete | ⭐⭐⭐ |
| Victory confetti animation (Canvas particles) | Victory | — | ✅ Complete | ⭐⭐⭐ |
| Star rating (1–3) on victory | Victory | — | ✅ Complete | ⭐⭐ |
| Player name entry on victory | Victory | — | ✅ Complete | ⭐⭐ |
| Score persistence in Room DB | Victory, Scores | ScoreRepository | ✅ Complete | ⭐⭐⭐ |
| High-score leaderboard (top 10 per difficulty) | Scores | ScoreRepository | ✅ Complete | ⭐⭐⭐ |
| Share intent | Victory | — | ✅ Complete | ⭐⭐ |
| Sound effects (click, success, victory) via MediaPlayer | Game, Victory | SoundManager | ✅ Complete | ⭐⭐ |
| Haptic feedback during grid drag | Game | SoundManager | ✅ Complete | ⭐⭐⭐ |
| Multi-language support (ff/en/fr/ar) with per-app locale | All | LanguageManager | ✅ Complete | ⭐⭐⭐ |
| RTL-aware Adlam text composable | All | AdlamText | ✅ Complete | ⭐⭐⭐ |
| Settings: sound toggle, haptic toggle, language picker | Settings | SettingsRepository | ✅ Complete | ⭐⭐⭐ |
| Coin economy + SharedPreferences persistence | Game, Shop | SettingsRepository | ✅ Complete | ⭐⭐⭐ |
| Google Play Billing (coins purchase, no-ads purchase) | Shop | BillingManager | ✅ Complete | ⭐⭐⭐ |
| Word unlock system (words found are added to dictionary) | Game, Lexique | SettingsRepository | ✅ Complete | ⭐⭐⭐ |
| Searchable Adlam dictionary with unlock progress | Lexique | — | ✅ Complete | ⭐⭐ |
| Clear scores with confirmation dialog | Scores | ScoreRepository | ✅ Complete | ⭐⭐⭐ |
| Best-score badge on home screen | Home | ScoreRepository | ✅ Complete | ⭐⭐ |

### 🔄 Partial / 🪲 Buggy Features

#### 1. 🔄 Riddle Mode — implementation is minimal
**File:** `GameScreen.kt:226-228`
- The only difference from Classic mode is that word chips show **translations** instead of Adlam words. There are no actual riddles, clues, or puzzle descriptions. The name "Riddle" is misleading — it's really "Translation Mode."

#### 2. 🪲 VictoryScreen — wrong label on time stat row
**File:** `VictoryScreen.kt:222`
```kotlin
StatRow(emoji = "⏱", label = stringResource(R.string.label_difficulty), value = timeFormatted)
```
The time row uses `R.string.label_difficulty` ("Difficulty") as its label instead of a time label. This is a copy-paste mistake.

#### 3. 🪲 LexiqueData — `_TABLE` placeholder
**File:** `LexiqueData.kt:66`
```kotlin
"𞤃𞤵𞤱𞤢𞤣𞤫" to "_TABLE"
```
The translation for "𞤃𞤵𞤱𞤢𞤣𞤫" is `_TABLE` — a developer placeholder, not a real translation.

#### 4. 🪲 ScoresScreen — missing "Extreme" difficulty tab
**File:** `ScoresScreen.kt:64-68`
```kotlin
val diffTabs = listOf(
    DiffTab("easy", R.string.diff_easy),
    DiffTab("medium", R.string.diff_medium),
    DiffTab("hard", R.string.diff_hard)
)
```
"Extreme" difficulty scores are never shown in the leaderboard. The tab is simply not listed.

#### 5. 🪲 SettingsScreen — language selector may not highlight correctly
**File:** `SettingsScreen.kt:59-60`
```kotlin
val currentLocales = AppCompatDelegate.getApplicationLocales()
val currentLang = if (currentLocales.isEmpty) "ff" else currentLocales.toLanguageTags()
```
`toLanguageTags()` returns BCP-47 tags (e.g. `"ff-Adlm"`, `"fr"`, `"en"`). The comparison `currentLang == code` compares against bare codes `"ff"`, `"en"`, `"fr"`, `"ar"`. For `"ff-Adlm"` vs `"ff"`, this will be `false`, so the Adlam button may never appear selected after being chosen.

#### 6. 🪲 GridCellItem — `isSelected` and `foundColorIndex` parameters are ignored
**File:** `GridCellItem.kt:36-42`
```kotlin
isSelected: Boolean,      // Kept for signature compatibility but ignored
foundColorIndex: Int?,    // Kept for signature compatibility but ignored
```
Individual cells don't visually highlight when selected or when part of a found word. Found-word highlighting only happens via the canvas overlay lines in `WordGrid`. Individual cell backgrounds in the selection path remain transparent (no visual feedback per-cell during drag).

#### 7. 🔄 VictoryScreen share text is hardcoded English
**File:** `VictoryScreen.kt:274-279`
```kotlin
putExtra(Intent.EXTRA_TEXT, "Adlam Word Search: I found $wordsFound words in $timeFormatted with a score of $score! \n\nDownload Adlam Word Search now!")
```
Not localized — French, Arabic, and Adlam users get an English share message.

#### 8. 🔄 LexiqueData translations are French-only
**File:** `LexiqueData.kt:4-78`
All 75+ translations are in French regardless of the app's selected language. English/Arabic/Adlam users see French translations.

#### 9. 🪲 SoundManager — CoroutineScope leak
**File:** `SoundManager.kt:90`
```kotlin
CoroutineScope(Dispatchers.Main).launch { ... }
```
A new coroutine scope is created on every sound play and never cancelled. Should use a single scope cancelled in `release()`.

#### 10. 🔄 GameScreen back press handling
**File:** `GameScreen.kt` — no `BackHandler`
Pressing the system back button behaves differently from the pause button (⏸). The pause button shows a menu; system back pops the nav stack immediately with no confirmation, losing game progress.

#### 11. 🪲 SelectionScreen — disabled "Start" button visually indistinguishable from secondary buttons
**File:** `SelectionScreen.kt:168-192`
When no theme is selected, the Start button uses `Brush.horizontalGradient(listOf(AdlamSurface, AdlamSurface))` — same background as `SecondaryButton` on the Home screen. Users may tap it repeatedly, confused about why nothing happens.

#### 12. 🔄 HomeScreen — no ViewModel; DB calls in composable
**File:** `HomeScreen.kt:56-58`
```kotlin
val bestScore by produceState(initialValue = 0) {
    scoreRepository.getBestGlobalScoreFlow().collect { value = it }
}
```
Works but defaults to 0 before the DB responds. No loading indicator. If the best score is genuinely 0 (new user), there's no distinction between "loading" and "no data."

---

## 3. 🧩 UI Completeness (Jetpack Compose)

### State Handling Audit

| Screen | Empty | Loading | Error | Edge Cases |
|--------|-------|---------|-------|------------|
| **HomeScreen** | N/A | ❌ No spinner/shimmer while DB loads best score | ❌ No error if DB fails | ✅ OK |
| **SelectionScreen** | ✅ Start button disabled when no theme | ❌ No theme data loading indicator | ❌ No error if JSON assets fail | ✅ OK |
| **GameScreen** | ✅ Grid shows only when `grid.isNotEmpty()` | ❌ No loading state while grid generates | ❌ No error if grid generation fails | ❌ No back-press confirmation |
| **VictoryScreen** | N/A (always has data from nav args) | ✅ Auto-saves score | ❌ No error if DB insert fails | ✅ OK |
| **ScoresScreen** | ❌ Empty LazyColumn shows nothing — no "no scores" message | ❌ No loading indicator while querying | ❌ No error state | ❌ Missing "extreme" tab |
| **SettingsScreen** | N/A | ✅ Settings load instantly (SharedPreferences) | ❌ No error handling | ❌ Language selector bug |
| **LexiqueScreen** | ❌ Empty search results show blank list | ❌ No loading while parsing JSON assets | ❌ No error if assets fail | ✅ OK |
| **ShopScreen** | ✅ Shows "Loading..." fallback for products | ❌ No loading indicator for billing connection | ❌ No error if billing unavailable | ✅ OK |

### Navigation Audit
- ✅ All 8 screens wired in `NavGraph.kt`
- ✅ RTL-aware slide transitions
- ✅ `popUpTo` used correctly on Victory → Home/Selection/Game
- ✅ Game route uses `inclusive = true` pop to prevent back-to-game after victory
- ❌ No `BackHandler` on GameScreen to intercept system back (game progress can be lost)
- ❌ No deep-link support
- ✅ Argument types correct (IntType, StringType) with defaults

### Scaffold & TopAppBar
- ❌ **No `Scaffold` used anywhere** — every screen manually builds its own Box/Column layout
- ❌ **No `TopAppBar`** — each screen hand-rolls its own header row
- ❌ **No `BottomNavigation`** — navigation is button-based, not tab-based
- This is acceptable for a game app but means there's no consistent navigation chrome

### Animations & Transitions
- ✅ NavHost RTL slide + fade transitions
- ✅ Victory confetti Canvas animation (48 particles + orbiting sparkles)
- ✅ Home logo pulse animation
- ✅ Word-found success overlay with scale+fade
- ✅ Pause menu fade in/out
- ✅ Grid cell background color animation (`animateColorAsState`)
- ❌ No page enter/exit content transitions beyond nav level
- ❌ No animated visibility for score rows appearing

### TODO / Placeholder Composables
- `LexiqueData.kt:66` — `"_TABLE"` placeholder
- `LexiqueData.kt:81` — `return translations[word] ?: "Mot"` (French "Word" fallback, not localized)

---

## 4. 💎 Feature Enrichment Suggestions

### Must-Have Before Publishing 🚫

| # | Feature | Screen(s) | Complexity | Why |
|---|---------|-----------|------------|-----|
| 1 | **Fix VictoryScreen time stat label** | Victory | XS | Shows "Difficulty" instead of "Time" — looks broken |
| 2 | **Fix `_TABLE` placeholder in LexiqueData** | Lexique | XS | Placeholder text visible to users |
| 3 | **Add "Extreme" tab to ScoresScreen** | Scores | XS | Missing leaderboard for existing difficulty |
| 4 | **Fix SettingsScreen language selector highlight** | Settings | S | Adlam button may never show as selected |
| 5 | **Add empty state to ScoresScreen** | Scores | XS | Blank screen looks like a bug |
| 6 | **Add empty state to LexiqueScreen search** | Lexique | XS | No-search-results shows blank |
| 7 | **Add system BackHandler to GameScreen** | Game | S | Pressing back loses game with no confirmation |
| 8 | **Make disabled Start button visually distinct** | Selection | XS | Users will be confused |
| 9 | **Add loading state to HomeScreen best score** | Home | XS | Initial 0 looks like no data, not loading |

### High-Value Additions ⭐

| # | Feature | Screen(s) | Complexity | Why |
|---|---------|-----------|------------|-----|
| 1 | **Cell-level selection highlighting** | Game (GridCellItem) | S | During drag, cells should light up. Currently selection is canvas-only — cells don't change. |
| 2 | **Per-theme progress on LexiqueScreen** | Lexique | M | Show "% unlocked per theme" instead of just global count. Drives replay. |
| 3 | **Localize LexiqueData translations** | Lexique | M | French translations hardcoded. Move to JSON assets per locale so English/Arabic speakers get their own language. |
| 4 | **Localize share text** | Victory | S | Share message is English-only |
| 5 | **Onboarding / tutorial overlay** | Game | M | First launch: show "Drag across letters to find words" with a guided example. Critical for retention. |
| 6 | **Daily Challenge** | Selection → Game | L | One pre-seeded theme+difficulty per day, global leaderboard via Firebase. Massive engagement driver. |
| 7 | **Time's Up differentiated screen** | Game → Victory | S | When timer expires in Timed mode, show "Time's Up!" instead of generic "Victory!" |
| 8 | **Word pronunciation (TTS)** | Lexique, Game | M | Tap a word to hear it spoken. Adlam TTS may not exist, but recording audio clips is feasible. |
| 9 | **Fix SoundManager coroutine scope leak** | Game | XS | Technical debt — every play creates a leaked scope |
| 10 | **AdMob integration** | All | M | Without ads, the "No Ads" IAP has no value proposition. Integrate banner/interstitial and gate behind the purchase. |

### Delighters (Post-Launch) 💡

| # | Feature | Screen(s) | Complexity | Why |
|---|---------|-----------|------------|-----|
| 1 | **Achievement badges system** | Home, Lexique | L | "Found 50 words", "Completed all themes", "Speed demon" etc. — gamification. |
| 2 | **Dark/Light theme toggle** | Settings | M | Current is dark-only. Some users prefer light mode. |
| 3 | **Streak tracking** | Home | M | "Played 7 days in a row" with fire icons. Drives daily engagement. |
| 4 | **Animated grid cell reveal (shimmer/wave)** | Game | M | When grid first appears, cells animate in with a staggered reveal. |
| 5 | **Leaderboard filter by theme** | Scores | M | Currently only filters by difficulty. Adding theme filter would let users compete per category. |
| 6 | **Word of the Day widget** | Home, AppWidget | L | Android widget showing an Adlam word + translation. Ambient learning. |
| 7 | **Grid replay (post-game)** | Victory | M | Show an animation of words being found one by one on the grid after victory. |
| 8 | **Multiplayer / pass-and-play** | Game | L | Two players alternate finding words on the same grid. |

---

## 5. 🎨 Design & UX Gaps

### Material 3 Usage
- ✅ `MaterialTheme` is used as root wrapper in `AdlamTheme`
- ✅ `darkColorScheme()` is used with custom colors
- ✅ Some M3 components used: `Switch`, `SegmentedButton`, `AlertDialog`, `OutlinedTextField`, `PrimaryTabRow`
- ❌ Custom buttons (`GradientButton`, `SecondaryButton`, `VictoryButton`) use bare `Box + clickable` instead of `Button` composable — no touch ripple, no accessibility description, no default padding
- ❌ `IconButton` used but contains `Text("⚙️")` emoji instead of an `Icon` — no content description for accessibility
- ❌ `Text("←")` and `Text("⏸")` used as back/pause buttons — no content description for TalkBack

### Typography
- ✅ Custom `Typography` with NotoSansAdlam font family
- ✅ `AdlamTypography.kt` provides proper font setup with asset fallback
- ⚠️ `getNotoSansAdlamFamily` returns `FontFamily.Default` on API ≥ 28 — this falls back to system font, not NotoSansAdlam. On newer devices without system Adlam support, characters may render as tofu (□).
- ⚠️ Typography scale is sparse — only `bodyLarge`, `bodyMedium`, `titleLarge`, `headlineMedium`, `labelSmall` are defined. Missing: `displayLarge/Medium/Small`, `headlineLarge/Small`, `titleSmall/Medium`, `bodySmall`, `labelLarge/Medium`.

### Color Scheme
- ✅ `Color.kt` defines a clean 4-color palette (Background, Surface, Accent, Accent2)
- ✅ Applied consistently throughout all screens
- ⚠️ `colors.xml` has legacy purple/teal colors from the project template — unused in Compose, should be cleaned up
- ⚠️ Many hardcoded `Color(0xFF...)` values in composables (e.g., `Color(0xFF0F172A)` matches `AdlamBackground` but is hardcoded). Should use theme references.
- ✅ Dark mode only — consistent, but no light mode option

### Hardcoded Values to Fix
- `GameScreen.kt:251` — `Color(0xFFfbbf24)` for hint button (should reference theme or a constant)
- `GameScreen.kt:415` — `Color(0xFFEF4444)` for timer warning (should be in Color.kt)
- `ScoresScreen.kt:160` — `Color(0xFF7f1d1d)` for clear button background
- `ScoresScreen.kt:166` — `Color(0xFFfecaca)` for clear button text
- `AdlamText.kt:27` — `TextDirection.Content` fallback is not locale-aware for all cases
- `ShopScreen.kt:74` — `Color.White` for back arrow
- `LexiqueScreen.kt:129` — `Color.White.copy(alpha = 0.4f)` for placeholder text — should use `MaterialTheme.colorScheme.onSurface`

### Missing UI Elements
- ❌ No `Snackbar` usage anywhere — errors are silently swallowed
- ❌ No network-status handling (billing errors show nothing to user)
- ❌ No progress indicators (`CircularProgressIndicator` or `LinearProgressIndicator`) on any screen
- ❌ No shimmer/placeholder while content loads
- ❌ No pull-to-refresh on Scores or Lexique screens

### Screens That Feel "Unfinished"
1. **ShopScreen** — Basic layout with raw product details. No coin-pack variants, no special offers, no purchase confirmation dialog.
2. **LexiqueScreen** — Functional but plain. No per-theme filtering tabs, no sort options, no word-of-the-day highlight.
3. **HomeScreen** — Clean but bare. The logo + 4 buttons layout works but feels like a debug menu. No "Continue last game" or "Daily challenge" card.

---

## 6. ⚡ Performance & Compose Best Practices

### Recompositions
- ✅ `remember` used appropriately for repositories and managers
- ✅ `derivedStateOf` — not needed yet (state is simple enough)
- ✅ `collectAsState()` used for Flow collection
- ⚠️ `HomeScreen.kt:56-58` — `produceState` recreates the collector lambda on each recomposition. Should wrap in `remember`.
- ⚠️ `LexiqueScreen.kt:60-77` — `allWords` is computed inside `remember {}` but depends on asset files, not state. OK for now but will not update if assets change at runtime (which they won't).

### Lists
- ✅ `LazyVerticalGrid` for theme cards on SelectionScreen
- ✅ `LazyColumn` for scores and lexique
- ✅ `items()`, `itemsIndexed()` used properly with keys from data
- ⚠️ `WordGrid.kt:139-154` — Grid cells use a `Column { Row { } }` nested loop — this is **not lazy**. For an 8×8 grid (64 cells) it's fine, but for 20×20 extreme (400 cells), it renders all cells upfront. No scrolling needed for the grid though, so it's acceptable.

### Images
- ❌ **No image loading library** (Coil is not in dependencies)
- ✅ No images used — only emoji text and Canvas drawing. Not an issue for this app.

### Main Thread Work
- ✅ `GridGenerator.generateGrid()` runs on the calling thread — called from `viewModelScope.launch` in GameViewModel, which is `Dispatchers.Main`. For 20×20 grids with 18 words, generation is fast enough (<50ms typically).
- ✅ `ScoreRepository` uses `withContext(Dispatchers.IO)` for DB calls
- ⚠️ `LexiqueScreen.kt:60-77` — JSON file reads happen on the main thread inside `remember`. For 8 small JSON files this is fast, but should ideally use a coroutine.
- ⚠️ `WordRepository.getWords()` reads and parses JSON on the calling thread (invoked from `viewModelScope.launch` on Main). Fast enough in practice but no error handling if the file is missing.

### StateFlow / UiState Pattern
- ✅ `GameViewModel` uses a `MutableStateFlow<GameState>` data class — clean sealed-state pattern
- ✅ `SettingsRepository` exposes individual `StateFlow` for each setting
- ❌ No `UiState` sealed interface (Loading/Success/Error) used anywhere — all screens assume success

### Stability
- ✅ Data classes used for state (`GameState`, `ScoreEntity`, `GridCell`, etc.)
- ✅ `GameState.grid` is `Array<Array<String>>` — unstable for Compose (array equality is referential). The `copy()` in `_state.update {}` creates a new `GameState` with the same array reference, so Compose may skip recomposition. **This is a potential bug** — changes to grid content may not trigger recomposition unless a different field also changes.

---

## 7. 📋 Prioritized To-Do List

### 🚫 Must Do Before Publish

1. **[VictoryScreen]** Fix time stat label from `R.string.label_difficulty` to a time-specific string
2. **[LexiqueData]** Replace `"_TABLE"` placeholder with real translation (French: "Table")
3. **[ScoresScreen]** Add "Extreme" tab to difficulty tabs
4. **[SettingsScreen]** Fix language selector `currentLang` comparison — compare only the language part (`locale.split("-")[0]`) instead of full BCP-47 tag
5. **[GameScreen]** Add `BackHandler` to intercept system back press and show pause menu
6. **[SelectionScreen]** Make disabled Start button visually distinct (significantly lower opacity, or gray it out)
7. **[LexiqueScreen]** Add "No results found" empty state when search returns nothing
8. **[ScoresScreen]** Add "No scores yet — play a game!" empty state
9. **[GridCellItem]** Wire up `isSelected` and `foundColorIndex` so cells highlight during drag and when found

### ⭐ Strongly Recommended

1. **[LexiqueData]** Externalize translations to locale-specific JSON files (lexique-en.json, lexique-fr.json, lexique-ar.json) instead of hardcoded French map
2. **[VictoryScreen]** Localize share text
3. **[SoundManager]** Replace per-call `CoroutineScope` with a single lifecycle-scoped coroutine
4. **[HomeScreen]** Wrap `produceState` in `remember` to avoid collector recreation
5. **[GameScreen]** Differentiate "Time's Up" loss from normal victory
6. **[LexiqueScreen]** Add per-theme filter tabs + progress bar per theme
7. **[GameScreen→WordGrid]** Ensure `GameState.copy()` produces a distinct grid array reference for Compose recomposition
8. **[AdlamTheme]** Fix `getNotoSansAdlamFamily` to always load the bundled NotoSansAdlam font regardless of API level, instead of falling back to `FontFamily.Default`
9. **[ShopScreen]** Add loading/error states for billing product query
10. **[All Buttons]** Replace emoji-in-`Text` back/pause buttons with proper `Icon` or `IconButton` + contentDescription for accessibility

### 💡 Nice to Have

1. Onboarding/tutorial overlay on first Game launch
2. Dark/light theme toggle in Settings
3. Daily challenge with seeded grid
4. Achievement system
5. Word pronunciation (audio clips or TTS)
6. AdMob integration (gates the no-ads IAP behind real value)
7. Pull-to-refresh on Scores and Lexique
8. Snackbar error handling throughout
9. Per-theme leaderboard filter on ScoresScreen
10. "Continue last game" card on HomeScreen
11. Grid reveal animation on GameScreen load

---

## 8. 🗓️ Effort Estimate (Solo Dev)

| Task | Est. Time |
|------|-----------|
| Fix VictoryScreen stat label | 5 min |
| Fix _TABLE placeholder | 5 min |
| Add Extreme tab to ScoresScreen | 15 min |
| Fix SettingsScreen language selector | 30 min |
| GameScreen BackHandler | 30 min |
| SelectionScreen disabled button distinction | 15 min |
| LexiqueScreen "no results" empty state | 15 min |
| ScoresScreen "no scores" empty state | 15 min |
| Wire GridCellItem selection/found highlighting | 1–2 hours |
| **Total blockers** | **~4 hours** |
| | |
| Externalize LexiqueData translations | 3–4 hours |
| Localize share text | 15 min |
| Fix SoundManager coroutine leak | 15 min |
| Fix HomeScreen produceState wrap | 10 min |
| Time's Up differentiated victory | 1 hour |
| Lexique per-theme filter + progress | 2–3 hours |
| Grid recomposition safety fix | 1 hour |
| Always load NotoSansAdlam font | 30 min |
| ShopScreen loading/error states | 1 hour |
| Accessibility (Icon descriptions) | 1 hour |
| **Total strongly recommended** | **~12 hours** |
| | |
| Onboarding tutorial | 4–6 hours |
| Dark/light theme | 3–4 hours |
| Daily challenge system | 8–12 hours |
| Achievement system | 6–8 hours |
| Word pronunciation | 4–8 hours |
| AdMob integration | 3–4 hours |
| Pull-to-refresh | 1 hour |
| Snackbar error handling throughout | 2 hours |
| **Total nice-to-have** | **~30–40 hours** |

| **Summary** | |
|-------------|---|
| **Must-do before publish** | ~4 hours |
| **Strongly recommended** | ~12 hours |
| **Nice to have** | ~30–40 hours |
| **Total to production-ready** | **~1.5–2 weeks** (solo, part-time) |

---

## Appendix: File Index

| Layer | File | Lines |
|-------|------|-------|
| **Entry** | `MainActivity.kt` | 37 |
| **Navigation** | `nav/Screen.kt` | 24 |
| | `nav/NavGraph.kt` | 93 |
| **Screens** | `HomeScreen.kt` | 252 |
| | `SelectionScreen.kt` | 301 |
| | `GameScreen.kt` | 479 |
| | `VictoryScreen.kt` | 417 |
| | `ScoresScreen.kt` | 255 |
| | `SettingsScreen.kt` | 234 |
| | `LexiqueScreen.kt` | 204 |
| | `ShopScreen.kt` | 211 |
| **ViewModels** | `GameViewModel.kt` | 197 |
| **Components** | `WordGrid.kt` | 158 |
| | `GridCell.kt` | 68 |
| | `AdlamText.kt` | 31 |
| **Theme** | `AdlamTheme.kt` | 34 |
| | `Color.kt` | 16 |
| | `AdlamTypography.kt` | 52 |
| | `Type.kt` | 3 |
| **Data** | `WordDatabase.kt` | 27 |
| | `ScoreDao.kt` | 36 |
| | `ScoreRepository.kt` | 34 |
| | `WordRepository.kt` | 85 |
| | `SettingsRepository.kt` | 84 |
| | `WordModel.kt` | 3 |
| **Models** | `GridModel.kt` | 28 |
| | `ScoreModel.kt` | 16 |
| **Engine** | `GridGenerator.kt` | 110 |
| | `GridSolver.kt` | 82 |
| | `GameScore.kt` | 15 |
| **Billing** | `BillingManager.kt` | 141 |
| **Utilities** | `LanguageManager.kt` | 11 |
| | `SoundManager.kt` | 118 |
| | `LexiqueData.kt` | 83 |
| **Resources** | `strings.xml` (en/ff/fr) | — |
| | 8 × `words/*.json` | — |
| | 3 × `raw/*.wav` | — |
| **Tests** | `GridGeneratorTest.kt` | 103 |
| | 3 × instrumented tests | — |
