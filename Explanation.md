# How Your Pictionary App Is Built (Simple Terms)

This is a **native Android app** written in **Kotlin**. It is a **party-game helper**: one person draws on paper (or elsewhere) while others guess, and the phone handles **teams, word picking, timer, and scoring**. There is no drawing canvas in the app itself — you pass the phone to the drawer.

---

## The Big Picture

Think of the app in four layers, like a sandwich:

```mermaid
flowchart TB
    subgraph UI["What you see (Screens)"]
        Home --> Setup --> Game --> Results
    end
    subgraph Logic["Brain (GameViewModel)"]
        VM[Rules, timer, scores, phases]
    end
    subgraph Data["Word list (WordRepository)"]
        JSON[words.json in app assets]
    end
    UI -->|"user taps"| VM
    VM -->|"reads words"| Data
    VM -->|"updates state"| UI
```

1. **Screens** — what the user sees and taps
2. **ViewModel** — game rules, timer, scores
3. **Repository** — loads words from a JSON file
4. **Android system** — runs the app on a phone

Everything runs **on the device only**. No internet, no server, no database.

---

## Core Concepts

### 1. Kotlin

The programming language. All logic and UI are written in Kotlin (`.kt` files).

### 2. Jetpack Compose

The UI toolkit. Instead of XML layouts, you describe screens as **Composable functions** — small building blocks that Compose redraws when data changes.

Example flow: `HomeScreen`, `SetupScreen`, `GameScreen`, `ResultsScreen`.

### 3. MVVM-style architecture (Model – View – ViewModel)

A common Android pattern:

| Piece | Role in your app |
|--------|-------------------|
| **Model** | Data shapes: `Team`, `GameConfig`, `GameState`, `Difficulty` |
| **View** | Compose screens that display UI and forward button clicks |
| **ViewModel** | `GameViewModel` — holds state and game logic |

The UI **observes** the ViewModel. When state changes, the screen updates automatically.

### 4. StateFlow (reactive state)

The ViewModel exposes two streams of data:

- `setupDraft` — form data while configuring a game
- `gameState` — live game: current team, word, timer, scores, phase

Screens use `collectAsState()` to subscribe and recompose when values change.

### 5. Game phases (state machine)

The game is not one screen — it is **phases** inside `GameScreen`:

```
Setup → WaitingToStart → ChoosingWord → Playing → TurnEnded → (repeat)
                              ↓
                    Bonus round (optional, after each full team cycle)
                              ↓
                         Finished → Results
```

The ViewModel moves between phases (`GamePhase` enum) based on user actions and the timer.

### 6. Navigation

`NavGraph.kt` wires four routes:

- **Home** — title and “Start”
- **Setup** — teams, difficulty, timer, rounds
- **Game** — all in-game phases
- **Results** — winner and scores

Navigation Compose handles moving between screens and back stack (e.g. quit → Home).

### 7. Word repository (local data)

`WordRepository` reads `assets/words.json` once at startup. Words are grouped by **Easy**, **Medium**, and **Difficult**. The app picks random words, avoids repeats, and resets the pool when words run out.

### 8. Application class

`PictionaryApplication` creates `WordRepository` when the app starts so it is shared for the whole session.

### 9. Timer with coroutines

The countdown uses Kotlin **coroutines** (`viewModelScope.launch` + `delay(1000)`). Each second it decrements `remainingSeconds` until time runs out or the user pauses.

### 10. Theme and styling

`ui/theme/` defines colors, typography, and Material 3 theme. Shared pieces like `GradientBackground` live in `ui/components/`.

---

## Project Structure (What Lives Where)

```
Pictionary/
├── app/
│   ├── src/main/
│   │   ├── java/com/pictionary/app/
│   │   │   ├── MainActivity.kt          ← App entry point
│   │   │   ├── PictionaryApplication.kt ← Loads word list
│   │   │   ├── model/GameModels.kt      ← Data types & game state
│   │   │   ├── viewmodel/GameViewModel.kt ← All game logic
│   │   │   ├── data/WordRepository.kt   ← JSON word loading
│   │   │   ├── navigation/NavGraph.kt   ← Screen routing
│   │   │   └── ui/
│   │   │       ├── screens/             ← Home, Setup, Game, Results
│   │   │       ├── components/          ← Reusable UI bits
│   │   │       └── theme/               ← Colors, fonts, theme
│   │   ├── assets/words.json            ← Word bank
│   │   └── res/                         ← Icons, strings, launcher
│   └── build.gradle.kts                 ← App dependencies
├── gradle/libs.versions.toml            ← Library versions
└── build.gradle.kts                     ← Root build config
```

---

## Tools You Need (To Build & Run This)

| Tool | Purpose |
|------|---------|
| **Android Studio** | IDE, emulator, debugger, APK builder |
| **JDK 17** | Java/Kotlin runtime for builds |
| **Gradle** | Build system (included via `gradlew`) |
| **Android SDK 35** | APIs the app targets (`compileSdk` / `targetSdk`) |
| **Kotlin 2.0** | Language compiler |
| **Android Gradle Plugin 8.7** | Packages the app into an APK |

### Main libraries (from `build.gradle.kts`)

- **Jetpack Compose + Material 3** — UI
- **Navigation Compose** — screen navigation
- **Lifecycle ViewModel Compose** — connect ViewModel to UI
- **Kotlin Coroutines** — timer (via lifecycle scope)
- **Material Icons Extended** — brush, timer, check, etc.

No Retrofit, Room, Firebase, or networking — intentionally simple.

---

## How a User Session Flows Through the Code

1. User opens app → `MainActivity` starts → `PictionaryTheme` + `PictionaryNavGraph`
2. ViewModel is created with `WordRepository` injected via a custom `Factory`
3. **Home** → tap Start → navigate to **Setup**
4. User configures teams/colors/difficulties/timer/rounds → `setupDraft` updates
5. Tap Start Game → `startGame()` builds `GameConfig` → navigate to **Game**
6. Each turn: team ready → pick 1 of 4 words → timer runs → Correct / Skip / Timeout
7. After all teams in a cycle → optional **bonus round** (one word, any team can win)
8. After all rounds → `GamePhase.Finished` → auto-navigate to **Results**
9. Play Again (same settings) or New Game (back to Setup) or Home

---

## Plan to Build Something Like This From Scratch

If you were building this (or a similar app) step by step:

### Phase 1 — Foundation

- Install Android Studio + SDK
- Create empty **Compose** project (min SDK 26+)
- Set up theme, colors, app icon

### Phase 2 — Data & models

- Define `Team`, `Difficulty`, `GameConfig`, `GameState`
- Add `words.json` under `assets/`
- Build `WordRepository` to load and pick random words

### Phase 3 — Game logic

- Create `GameViewModel` with `StateFlow`
- Implement: start game, word selection, scoring, turn rotation
- Add timer with coroutines (pause/resume)
- Add bonus round and “words exhausted” handling

### Phase 4 — UI screens

- **Home** — branding + start button
- **Setup** — team count/names/colors, difficulty toggles, timer & rounds sliders
- **Game** — one screen, multiple sub-views based on `GamePhase`
- **Results** — ranked teams, winner, play again

### Phase 5 — Navigation & wiring

- `NavGraph` with four routes
- Pass ViewModel callbacks into screens (no business logic in UI)
- Handle quit, back stack, and finished-game navigation

### Phase 6 — Polish

- Animations (home scale, timer pulse)
- Haptic feedback on important taps
- Pause/quit dialogs
- Portrait lock, edge-to-edge layout
- Test on emulator and real device

### Phase 7 — Release (optional)

- Generate signed release APK/AAB
- Play Store listing, screenshots, privacy policy (minimal for offline app)

---

## What This App Does *Not* Include

- **No drawing feature** — physical drawing, not digital
- **No multiplayer over network** — single phone passed around
- **No persistence** — scores reset when you quit; “Play Again” keeps last setup in memory only
- **No tests** in the repo (you could add unit tests for ViewModel logic later)

---

## One-Sentence Summary

**Kotlin + Jetpack Compose Android app** where a **ViewModel** runs the game as a **phase-based state machine**, **screens** react to that state, and a **JSON word file** supplies offline content — built with **Android Studio** and **Gradle**, with no backend.
