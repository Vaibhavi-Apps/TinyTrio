# Prompt for Claude Code (paste this in Android Studio)

Create a new empty Android Studio project folder, put `tiny_trio.html` in it, then paste this to Claude Code:

---

Convert `tiny_trio.html` into a native Android app. The HTML file is the spec: copy its screens, rules, wording, colours and behaviour exactly. Open it in a browser to see how it works.

**Project**
- App name "Tiny Trio" (Play Store title "Tiny Trio: Mini Games"), package `com.tinytrio.games` (change if you like; it can never change after publishing). Kotlin + Jetpack Compose + Material 3 only, no XML layouts.
- minSdk 24, targetSdk 36, compileSdk 36 (Google Play requires target API 36 for new apps).
- Version catalog, latest stable libraries. Hilt, DataStore Preferences, Navigation Compose, ViewModel + StateFlow.
- No INTERNET permission, no ads, no analytics, no login.

**Architecture (clean, testable)**
- `ui/` screens + ViewModels, `domain/` pure Kotlin game logic, `data/` DataStore repositories.
- Put all game rules in pure Kotlin classes with unit tests:
  - `MemoryGame` (deck, flip, match, moves, win), `TicTacToeGame` + `TicTacToeAi` (easy and unbeatable minimax), `Game2048` (slide, merge, score, spawn, canMove, undo).
- Write JUnit tests for each (merging rows in 2048, minimax never loses, win/draw detection, memory pairs).

**Look and feel: standard Material 3, like Google's own Android apps**
- Use `MaterialTheme` with dynamic colour on Android 12+ and the blue light/dark colour scheme from the HTML `:root` variables as the fallback. Follow the system theme, with a Settings override (Auto / Light / Dark).
- Home: `LargeTopAppBar` "Tiny Trio" with subtitle "3 mini games for everyone" with a settings icon; three rounded game cards (surfaceContainerLow, 24dp corners) with icon tile, title, one-line description and an `AssistChip` showing the best score.
- Game screens: `TopAppBar` with back, help (?), restart (and undo for 2048). `SingleChoiceSegmentedButtonRow` for levels/modes. Stat cards in a row. Dismissible "How to play" tip card the first time each game opens.
- Dialogs: M3 `AlertDialog` for win / game over / help / settings. Snackbar for small messages.
- Animations: card flip (graphicsLayer rotationY), ✕ and ○ drawn with animated stroke, 2048 tiles pop on spawn and merge, confetti on win.
- Haptics on moves and wins (setting can turn it off). Edge-to-edge, predictive back support.
- Works in portrait and landscape and on tablets (board stays square and centred).

**Games** (same rules as the HTML)
1. Memory Match: Easy 3×4, Medium 4×4, Hard 4×5 animal cards; moves, pairs, timer, best moves per level.
2. Tic-Tac-Toe: vs Phone Easy, vs Phone Hard (unbeatable), 2 Players; starting player alternates; score for wins/draws/losses saved for vs-phone.
3. 2048: swipe (and arrow keys), score, best, one-step undo, "You made 2048" with keep going, "No more moves" dialog; save the current board so the game continues after the app is closed.

**Launcher icon**: adaptive icon, a simple 2×2 grid of rounded squares in blue, red, yellow, green on white.

After coding, run `./gradlew test assembleDebug` and fix all errors. Then set up a release build with R8 minify and resource shrinking, and explain how to create an upload keystore and run `./gradlew bundleRelease`.

---

## Play Store listing (draft)

**App name (30 max):** Tiny Trio: Mini Games
**Short description (80 max):** Memory Match, Tic-Tac-Toe & 2048 in one tiny app. Offline fun for all ages!

**Full description:**
Tiny Trio puts three classic games in one small, clean app — easy enough for kids, fun enough for grown-ups.

🃏 MEMORY MATCH
Flip two cards and find the matching pairs. Three levels: Easy, Medium and Hard. Can you beat your best score?

✕○ TIC-TAC-TOE
Play against the phone on Easy or Hard, or pass the phone and play with a friend.

🔢 2048
Swipe to slide the tiles. Join the same numbers to make bigger ones. Reach 2048!

WHY YOU'LL LIKE IT
• Clean, simple design with light and dark mode
• Works offline — play anywhere
• No ads, no sign-in, no data collected
• Saves your best scores and your 2048 game
• Made for phones and tablets

**Category:** Games → Puzzle (or Board). **Tags:** Puzzle, Brain games, Family.
**Content rating:** no violence, no user chat, no purchases → expect "Everyone / 3+".
**Target audience:** choose ages that fit (e.g. 6–8, 9–12, 13–15, 16–17, 18+). If you include under-13 ages the Families policy applies — this app already fits it (no ads, no data, no internet).
**Data safety:** "This app does not collect or share any user data."
**Privacy policy:** still required — a short page saying the app collects no data.

**Design note:** the app uses standard Material Design 3, so it looks like a modern Android app. Don't use Google's name, logo or "Google" in the app title or listing.
