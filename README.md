<div align="center">

<img src="docs/xmusic-wordmark.svg" alt="X Music" width="520" />

<br />
<br />

[![CI](https://github.com/sudhanshu632008-hash/XMusic/actions/workflows/ci-xmusic.yml/badge.svg)](https://github.com/sudhanshu632008-hash/XMusic/actions/workflows/ci-xmusic.yml)
[![Release](https://github.com/sudhanshu632008-hash/XMusic/actions/workflows/release-xmusic.yml/badge.svg)](https://github.com/sudhanshu632008-hash/XMusic/actions/workflows/release-xmusic.yml)
![Android](https://img.shields.io/badge/Android-8.0%2B%20(API%2026)-1E2330?style=flat-square&logo=android&logoColor=3DDC84)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-1E2330?style=flat-square&logo=kotlin&logoColor=7F52FF)
![License](https://img.shields.io/badge/License-GPL--3.0-1E2330?style=flat-square)

A native Android and Kotlin Multiplatform music player built with Jetpack Compose, Media3, and a custom C++17 audio DSP pipeline.

</div>

---

## Features

- **Audio Playback & Output**: Dual-player Media3 / ExoPlayer crossfade engine, custom C++ DSP chain, FFmpeg decoding (`librempeg`: ALAC, AC-4, E-AC-3, TrueHD, DTS), 1-bit DSD/DST playback, exclusive AAudio via Oboe, and userspace USB DAC transport via `libusb`.
- **On-Device Automix & LoopMix**: Beat and downbeat tracking via ONNX Runtime (`BeatThis!`) paired with real-time tempo-matched bar looping using Signalsmith Stretch.
- **Synchronized Lyrics**: Concurrent multi-provider lyrics lookup with TTML word/syllable synchronization, background vocals, and cached translations.
- **Sources & Library**: Local audio library, YouTube Music (InnerTubeX + NewPipe), JioSaavn, Monochrome, Jellyfin, Plex, SMB, WebDAV, QuickJS source modules, and HTTP addons.
- **Integrations**: Google Cast, Android Auto, Listen Together party sessions, Discord Rich Presence, and Last.fm / ListenBrainz scrobbling.

## Screenshots

> Verified device screenshots from X Music will be added here after the first signed release APK is captured on physical Android hardware.

## Architecture

| Module | Description |
| :--- | :--- |
| `:app` | Android application (`com.sudhanshu.xmusic`), `PlaybackService`, `DownloadService`, widgets, native JNI bridges, and Android UI. |
| `:shared` | Kotlin Multiplatform domain layer: networking (`Http.client`), stream resolution, `LyricsRepository`, and ONNX `BeatTracker` / `VocalTracker`. |
| `:sharedUi` | Compose Multiplatform UI components (`NowPlayingScreen`, `PlayerLyrics`, `PlayerQueue`, `XMusicDesignSystem`). |
| `:desktopApp` | Compose Desktop application using JavaCPP FFmpeg and JavaFX WebEngine. |
| `native/` | C++17 audio analysis, `LoopMixRenderer`, DSD/DST decoders, Oboe exclusive output, and `libusb` USB DAC transport. |
| `backend/` | Go WebSocket server for Listen Together sessions. |

## Build Instructions

### Prerequisites

- **JDK**: 17 (`:app`, `:shared`, `:sharedUi`) / 21 (`:desktopApp`)
- **Gradle**: 8.11.1 (via `./gradlew`)
- **Android SDK**: `compileSdk = 37`, `minSdk = 26`, `targetSdk = 36`
- **Android NDK**: `27.0.12077973`
- **CMake**: `3.22.1`

### Commands

```bash
# Run shared and Android unit tests
./gradlew :shared:jvmTest :sharedUi:jvmTest :app:testProdDebugUnitTest --max-workers=4

# Build arm64-v8a debug APK (includes native C++ libraries)
./gradlew :app:assembleProdDebug -Parm64Only --max-workers=4
```

To sign release builds locally, copy `keystore.properties.example` to `keystore.properties` (gitignored) and provide your `xmusic-release.jks` credentials.

## Contributing

Contributions are welcome. Please open an issue using the provided templates before submitting large architectural or UI changes, and verify that unit tests and native builds pass locally or via CI.

## License & Attribution

X Music is licensed under the **GNU General Public License v3.0** ([LICENSE](LICENSE)).

Built as an independent application (`com.sudhanshu.xmusic`) on top of the [Music Paglu](https://github.com/sudhanshu632008-hash/MusicpagluNew) audio and playback foundation. See [NOTICE.md](NOTICE.md) for third-party attributions.
