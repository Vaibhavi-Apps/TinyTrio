# Tiny Trio — Claude Code build guide (Night Arcade design)

Put `tiny_trio.html` in the root of a new Android Studio project (Empty Activity · Compose, package `com.tinytrio.games`).
Open the HTML in Chrome first and play it — that is exactly what we are building.

Send the steps below to Claude Code **one at a time**. Wait for each to build and run before sending the next, and `git commit` after each.

---

## Step 1 — Project setup, theme and Home

```
Read tiny_trio.html in this folder. It is the complete spec for an Android game called "Tiny Trio":
copy its screens, rules, wording, colours, sizes and behaviour exactly. Do NOT build everything now — only this step.

Project rules (for all steps):
- Kotlin + Jetpack Compose + Material 3 only, no XML layouts. Package com.tinytrio.games, app name "Tiny Trio".
- minSdk 24, targetSdk 36, compileSdk 36. Gradle version catalog, latest stable libraries.
- MVVM + clean layers: ui/ (screens, ViewModels with StateFlow), domain/ (pure Kotlin game logic), data/ (DataStore repositories). Hilt for DI. Navigation Compose.
- NO internet permission, NO ads, NO analytics/crash SDKs (no Firebase), NO login. Everything is saved on the device only (DataStore).
  This matters: the Play Store declarations say the app collects no data and complies with children's privacy laws.
- Edge-to-edge, predictive back, portrait + landscape + tablets (content max width 440dp, centred).

This step:
1. Theme "Night Arcade" (always dark, no dynamic colour): copy the CSS :root colours into a Compose colour object
   (bg #15163A, bgDeep #0E0F2A, surface #24265A, surface2 #2F3172, bar #1C1D47, muted #A9ACE0,
   indigo #5B5FEF/#3B3FC0/#8E91FF, coral #FF6B5B/#D2483A, teal #14B89A/#0C8A73, amber #FFB938/#D9921A/ink #2A1E00).
   Fonts: bundle Fredoka (500/600/700) and Nunito (600/700/800) from Google Fonts in res/font; Fredoka for headings and numbers, Nunito for body.
2. Reusable components:
   - ChunkyButton / ChunkyCard: rounded shape with a solid darker "shadow" block 4–6dp below (not a blur shadow);
     when pressed it moves down 4dp and the shadow shrinks to 1dp (like the CSS .chunk:active). Haptic on press.
   - Buddy: rounded square with two white rounded "eyes" (the mascot), any size/colour.
   - StatCard, SegmentedSelector (pill with a coloured selected segment), ProgressBar (rounded), TopBar (square back + help buttons).
3. Home screen exactly like the HTML: greeting + Player, star pill and streak pill, 3 overlapping buddies + "Tiny Trio" title,
   amber Daily challenge card with progress, "Pick a game" with the three coloured game cards (with their mini previews and best-score lines),
   bottom tab bar (Play, Trophies, Settings dialog). Trophies screen too.
4. ProgressRepository (DataStore): stars, day streak (+1 if played yesterday, reset otherwise), daily challenge (5 rotating challenges by day, +5 stars when done),
   settings (sound, vibration, how-to tips), best scores.
Run ./gradlew assembleDebug and fix all errors.
```

## Step 2 — Memory Match

```
Build Memory Match exactly like tiny_trio.html:
- domain/MemoryGame.kt (pure Kotlin): levels Easy 3x4 (6 pairs, par 10), Medium 4x4 (8 pairs, par 14), Hard 4x5 (10 pairs, par 18);
  shuffle, flip, match, moves, win, stars (≤par = 3, ≤1.5×par = 2, else 1), hint (2 per game: briefly shows one matching pair).
- The 10 card pictures are the vector shapes in the HTML (star, heart, moon, bolt, drop, diamond, circle, triangle, square, plus) with their colours — make them ImageVector/Path, not emoji.
- Card flip with graphicsLayer rotationY (back = indigo with a rounded outline square; front = white; matched = mint #DDF7F1 with teal outline + pop).
- Top stats (Moves, Time, Best), "Pairs found" progress bar, Restart + amber Hint buttons, dismissible how-to tip card.
- Win → ResultDialog (see step 5 — build a simple version now).
- JUnit tests for MemoryGame. Run ./gradlew test assembleDebug and fix errors.
```

## Step 3 — Tic-Tac-Toe

```
Build Tic-Tac-Toe exactly like tiny_trio.html:
- domain/TicTacToeGame.kt + TicTacToeAi.kt: Easy (wins if it can, blocks 50% of the time, else random), Hard (unbeatable minimax, prefers faster wins), 2 Players.
  Starting player alternates each round. Undo (vs bot undoes your move + bot's reply).
- UI: coral segmented selector, VS scoreboard with buddy avatars (border highlights whose turn it is), turn message, 3x3 chunky board,
  X (indigo) and O (coral) drawn with an animated stroke, winning line cells turn amber. Draws counter.
- Stars: win vs Easy +1, vs Hard +3. Daily challenge "beat the bot 3 times on Easy".
- JUnit tests (win/draw detection, minimax never loses). Run tests and build.
```

## Step 4 — 2048

```
Build 2048 exactly like tiny_trio.html:
- domain/Game2048.kt: slide/merge, score, spawn (90% 2, 10% 4), canMove, one-step undo, save/restore board in DataStore so the game continues after closing.
- UI: score + teal best card, "Goal" progress bar (log2 of biggest tile / 11), 4x4 board, tile colours from the HTML table, pop animation on new/merged tiles,
  swipe detection (also arrow keys), Undo + New game (confirm if score > 0).
- "You made 2048!" (+5 stars, keep going) and "No more moves" dialogs; stars at game over: 256 → 1, 512 → 2, 1024+ → 3.
- JUnit tests (row merges like [2,2,2,2] → [4,4,0,0], [2,2,4,0] → [4,4,0,0], no double merge). Run tests and build.
```

## Step 5 — Polish and release build

```
Polish to match tiny_trio.html:
- ResultDialog: mascot buddy on top (happy / sad mouth), 3 stars (earned ones amber, others dim), title, text, stat cards, big main button + two small buttons.
- Confetti on wins (Canvas particles), short sounds with SoundPool (tap, flip, match, miss, win, lose — tiny .ogg files you generate or I add), haptics; both can be turned off in Settings.
- Screen transitions (fade + slide up), how-to tips remembered once dismissed.
- Adaptive launcher icon: three buddies (indigo big, coral medium, teal small) on #15163A background, like the Home header.
- Accessibility: content descriptions on icon buttons and cards, 48dp touch targets, text contrast as in the HTML.
- Release: R8 minify + shrinkResources, versionCode 1 / versionName 1.0.0.
Then explain how to create an upload keystore and run ./gradlew bundleRelease to get the .aab.
```

---

## Before you upload — quick checklist
- [ ] AndroidManifest has **no** `INTERNET` permission (only `VIBRATE`).
- [ ] No Firebase / analytics / ads libraries in `build.gradle`.
- [ ] targetSdk 36, versionCode 1.
- [ ] Take 4–8 phone screenshots in the emulator: Home, Memory, Tic-Tac-Toe, 2048, a win screen.

## Play Store listing (already filled in Play Console)
**Name:** Tiny Trio: Mini Games
**Short description:** Memory Match, Tic-Tac-Toe & 2048 in one tiny app. Offline fun for all ages!
**Category:** Puzzle · **Contact:** vppanchal15@gmail.com · **Privacy:** https://vaibhavi-apps.github.io/TinyTrio/privacy.html
