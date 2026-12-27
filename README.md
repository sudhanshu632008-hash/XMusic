# X Music

**X Music** is a next-generation native Android & Kotlin Multiplatform music player built with Jetpack Compose, Media3/ExoPlayer, and custom C++ audio DSP pipelines.

> Built as an independent application (`com.sudhanshu.xmusic`) on top of the [Music Paglu](https://github.com/sudhanshu632008-hash/MusicpagluNew) playback and audio foundation.

---

## Architecture

| Module | Role |
| :--- | :--- |
| `:app` | Android application (`com.sudhanshu.xmusic`), `PlaybackService`, Media3/ExoPlayer dual-deck crossfade, `DownloadService`, widgets, native JNI bridges |
| `:shared` | Kotlin Multiplatform domain layer, `Http.client`, InnerTubeX / StreamResolver, TTML/LRC `LyricsRepository`, ONNX BeatThis! & VocalTracker |
| `:sharedUi` | Compose Multiplatform UI components (`NowPlayingScreen`, `PlayerLyrics`, `PlayerQueue`, `PlaybackPosition`) |
| `:desktopApp` | Compose Desktop target with JavaCPP FFmpeg & JavaFX WebEngine |
| `native/` | C++17 audio DSP (`musicpaglu_analysis`, `musicpaglu_loopmix`, `musicpaglu_dsd`, `musicpaglu_dst`, `musicpaglu_exclusive` via Oboe, `musicpaglu_usb` via `libusb`) |
| `backend/` | Go WebSocket party sync server (*Listen Together*) |

---

## Build Requirements

- **JDK**: 17 (`:app`, `:shared`, `:sharedUi`) / 21 (`:desktopApp`)
- **Gradle**: `8.11.1` (via `./gradlew`)
- **Android Gradle Plugin**: `8.10.1`
- **Android SDK**: `compileSdk = 37`, `minSdk = 26`, `targetSdk = 36`
- **NDK**: `27.0.12077973`
- **CMake**: `3.22.1`

### Local Build

```bash
# Run shared & Android unit tests
./gradlew :shared:jvmTest :sharedUi:jvmTest :app:testProdDebugUnitTest

# Build arm64-v8a debug APK (including native C++ libraries)
./gradlew :app:assembleProdDebug -Parm64Only
```

### Signing Configuration

Copy `keystore.properties.example` to `keystore.properties` (gitignored) and provide your `xmusic-release.jks` credentials.

---

## CI/CD Pipelines

- **CI (`.github/workflows/ci-xmusic.yml`)**: Runs on every push/PR to `main` — executes JVM & Android unit tests, compiles all 6 native C++ `.so` libraries + `prodDebug` APK, and runs an API 35 Android Emulator install & launch smoke test.
- **Release (`.github/workflows/release-xmusic.yml`)**: Triggered on `v*` tags or manual dispatch — gates on unit tests, runs `lintVital`, and packages `prod` + `prodLite` APKs.
