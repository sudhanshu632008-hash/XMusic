# X Music — Native Android rebuild

X Music is a new, standalone Android music player project. This project is intentionally isolated under `xmusic/`; it does not import or depend on the legacy application source.

## Product foundation
- Native Android application using Kotlin and Jetpack Compose (no WebView).
- Independent application ID: `com.xmusic.app`.
- AMOLED-first visual system with a true black canvas and restrained lime accent.
- Local audio discovery through Android MediaStore.
- Media3 ExoPlayer + MediaSessionService foundation for system media controls and background playback.
- Java and Kotlin compilation both target JVM 17.

## Build
Run from the repository root with JDK 17 and Android SDK Platform 35 installed:

```bash
./gradlew -p xmusic :app:assembleDebug
./gradlew -p xmusic :app:testDebugUnitTest
```

APK output: `xmusic/app/build/outputs/apk/debug/app-debug.apk`.

## Current milestone
This is the first independent foundation milestone: new Gradle project, new package/application ID, theme tokens, MediaStore repository, MediaSessionService, Compose navigation shell, local track list and search filtering. It is not yet a feature-complete music player.

## Planned implementation sequence
1. Verify clean build and tests; fix all compile/runtime issues.
2. Complete playback state, queue, seek, shuffle/repeat and robust service lifecycle.
3. Add full-screen player, artwork loading, album and artist libraries.
4. Add playlists, sorting, favourites and persistent library state.
5. Add synchronized lyrics, audio options, accessibility and settings.
6. Add UI/instrumentation tests, device verification, screenshots and signed release workflow.

A feature is not marked complete until its implementation and relevant tests are present.
