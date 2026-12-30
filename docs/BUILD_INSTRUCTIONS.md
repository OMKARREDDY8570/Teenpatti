# Build instructions

Requirements: JDK 17, Android SDK platform 36, Gradle wrapper or compatible Gradle 8.14.3.

Run:
```bash
gradle --no-daemon testDebugUnitTest
gradle --no-daemon assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`. Release signing must be configured using protected CI secrets; never commit a keystore or passwords.
