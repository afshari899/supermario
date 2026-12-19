# Super Mario Coin Catch

A native Android 2D coin-catching game built with Kotlin and a custom Canvas renderer.

## Gameplay
- Touch anywhere on the left or right side to move the player in that direction; drag to steer continuously.
- Catch falling coins for 1 point each.
- Every 10 coins increases the level and coin fall speed.
- Score and level are shown in the HUD. Tap Exit to leave the game.

## Build
The GitHub Actions workflow builds a release APK on pushes to `main` and on tag `v*`. The APK is uploaded as a workflow artifact retained for 7 days and attached to the GitHub Release for version `v1.0.0`.

Open the project in Android Studio, or download the APK from Actions / Releases.

## Requirements
Android 7.0 (API 24) or newer.
