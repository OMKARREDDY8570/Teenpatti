# Royal Cards

A native Kotlin + Jetpack Compose offline Indian card-game project.

## Current implementation

- Premium dark emerald/gold lobby and table UI.
- Offline Classic Teen Patti prototype with five seats (human + four AI opponents).
- Securely shuffled 52-card deck.
- Teen Patti hand evaluator: trail, pure sequence, sequence, color, pair and high card.
- Initial rule unit tests.
- GitHub Actions debug APK build.

## Development status

This is the first implementation milestone. Indian Rummy, additional Teen Patti variations, persistent profiles, production-grade turn/betting rules, audio assets, accessibility and release signing are not yet complete. The lobby marks Rummy as a preview rather than pretending it is playable.

## Build

Run `gradle assembleDebug` and `gradle testDebugUnitTest` with JDK 17 and Android SDK 36, or use the GitHub Actions workflow.

## Fair play

Offline opponents are AI and are not represented as real people. The project is designed for non-redeemable entertainment points only. Review current Google Play policies and applicable law before publication.
