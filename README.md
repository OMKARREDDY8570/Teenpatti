# Royal Cards

**Royal Cards** is a native Kotlin Android project for offline Indian card games. It is under active development; the repository is not yet a production release and no APK should be treated as the finished Play Store build.

## Product direction

- Native Android UI with Jetpack Compose.
- Offline-first gameplay; no login or network is required for the current core.
- Teen Patti and Indian 13-card Rummy.
- AI opponents clearly identified as bots.
- Virtual entertainment points only; no deposits, withdrawals or cash prizes.
- Local profile, match history and settings persistence.

## Implemented development components

- Kotlin + Compose Android app foundation (min SDK 26).
- Secure Fisher–Yates deck shuffle using `SecureRandom`.
- Classic Teen Patti hand evaluator and table controller with blind/seen, chaal, pack, show, sideshow and pot settlement.
- Monte Carlo Teen Patti AI decision policy with eight named personality profiles and five difficulty levels.
- Indian Rummy 13-card deal, pure/impure sequence and set validation, wild/printed jokers, draw/discard, declaration checks and initial scoring.
- Rummy bot card-retention and draw-source heuristics.
- Room local profile/history/cosmetic storage and DataStore preferences.
- Procedural offline audio cues and ambient themes, plus haptic feedback helper.
- GitHub Actions test/lint/debug APK pipeline.

## Known remaining release work

This list is intentionally explicit; a successful compile is not the same as a complete game.

- Finish Teen Patti variation engines and validate each published variant against its exact ruleset.
- Complete Rummy round lifecycle, discard-pile recycling, opponent scoring, multi-opponent play and robust edge cases.
- Improve AI adaptation, action-history modelling, Rummy planning and difficulty calibration.
- Add complete tutorials, profile/achievement/cosmetic screens and match-history UI.
- Complete visual assets, card backs, avatars, animations, accessibility and responsive landscape/portrait layouts.
- Integrate haptics and every sound cue consistently; commission or create polished original music and effects.
- Add migration, backup/restore and crash-recovery tests for local data.
- Run unit, instrumentation, device, performance, battery and offline QA.
- Configure protected release signing and generate a verified AAB.
- Review current Google Play simulated-gambling, age-rating, privacy and Indian legal requirements before submission.

## Build

Requirements: JDK 17 and Android SDK Platform 36.

```bash
gradle --no-daemon testDebugUnitTest
gradle --no-daemon lintDebug
gradle --no-daemon assembleDebug
```

GitHub Actions runs these checks and uploads a debug APK artifact only after successful completion. Release signing secrets must be configured securely before a signed release APK/AAB can be produced.

## Fairness

AI opponents use only their own cards and public table state. The game must not rig card distributions or secretly manipulate outcomes. Bot opponents are not represented as real people. All virtual points are non-redeemable entertainment points.
