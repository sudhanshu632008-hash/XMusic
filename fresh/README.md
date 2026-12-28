# X Music — Independent Android rebuild

X Music is being rebuilt as a standalone native Android music player. The new application lives in `fresh/` and does not depend on the legacy application modules.

## Product principles
- True AMOLED black as the permanent visual foundation.
- Native Android UI built with Jetpack Compose.
- Local audio discovery through Android MediaStore.
- Playback through AndroidX Media3 ExoPlayer.
- Clear separation between presentation, library access and playback services as the app grows.
- No WebView-based app shell.

## Project layout
```
fresh/
  settings.gradle.kts
  build.gradle.kts
  gradle.properties
  app/
    build.gradle.kts
    src/main/
      AndroidManifest.xml
      java/com/xmusic/player/MainActivity.kt
```

## Build from the repository root
Requires JDK 17 and Android SDK platform 35.

```bash
./gradlew -p fresh :app:assembleDebug
./gradlew -p fresh :app:testDebugUnitTest
```

Debug APK output:
`fresh/app/build/outputs/apk/debug/app-debug.apk`

## Current implementation milestone
- Independent Gradle build root and Android application ID: `com.xmusic.player`.
- AMOLED-first Compose interface.
- Runtime permission flow for local audio.
- MediaStore track discovery.
- Media3 local playback and a compact now-playing control.
- Automated Android debug build workflow.

## Roadmap
1. Extract playback into a MediaSessionService with notification and lock-screen controls.
2. Add queue, repeat, shuffle, seeking and playback-state persistence.
3. Build full-screen player, artwork pipeline and animated transitions.
4. Add albums, artists, playlists, search and sorting.
5. Add lyrics, equalizer/audio settings and accessibility polish.
6. Add unit/UI tests, release signing guidance, screenshots and release automation.

Features are marked complete only after implementation and verification.