<div align="center">

<img src="docs/xmusic-banner.jpg" alt="X Music Hero Banner" width="100%" />

<br />

# X Music

**Next-Generation Native Android & Kotlin Multiplatform Music Player**

*Liquid Glass UI • Bit-Perfect USB DAC • On-Device AI Automix • Word-Synced Lyrics*

<br />

[![X Music CI](https://github.com/sudhanshu632008-hash/XMusic/actions/workflows/ci-xmusic.yml/badge.svg)](https://github.com/sudhanshu632008-hash/XMusic/actions/workflows/ci-xmusic.yml)
[![Release X Music](https://github.com/sudhanshu632008-hash/XMusic/actions/workflows/release-xmusic.yml/badge.svg)](https://github.com/sudhanshu632008-hash/XMusic/actions/workflows/release-xmusic.yml)
![Android](https://img.shields.io/badge/Android-API%2026%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3.20-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Media3](https://img.shields.io/badge/Media3-1.11.0-00BCD4?style=flat-square)
![License](https://img.shields.io/badge/License-GPL--3.0-blue?style=flat-square)

</div>

---

<div align="center">
  <img src="docs/xmusic-showcase.jpg" alt="X Music Experience Showcase" width="100%" />
</div>

---

## ✨ Key Capabilities

| Category | Highlights |
| :--- | :--- |
| **Audio Engine** | Dual-deck Media3 / ExoPlayer crossfade, custom C++17 DSP chain, FFmpeg `librempeg` (ALAC, AC-4, E-AC-3, TrueHD, DTS), 1-bit DSD/DST decoding |
| **Bit-Perfect Output** | Exclusive AAudio via **Oboe 1.11.0** + userspace USB Audio Class DAC transport via **libusb 1.0.27** |
| **AI Automix & LoopMix** | On-device **ONNX BeatThis!** beat/downbeat detection + **Signalsmith Stretch** real-time tempo-matched bar looping |
| **Lyrics Engine** | Concurrent multi-provider race, TTML word/syllable sync, background vocals, and cached translation |
| **Multi-Source & Addons** | YouTube Music (InnerTubeX + NewPipe), JioSaavn, Monochrome, Jellyfin, Plex, SMB, WebDAV, QuickJS source modules, HTTP addons |
| **Social & Sync** | Listen Together real-time party sync (Go WebSocket server), Discord Rich Presence, Last.fm & ListenBrainz scrobbling, Google Cast |

---

## 🏗 Architecture Overview

```mermaid
flowchart LR
    UI["X Music UI (:app + :sharedUi)"] --> Service["PlaybackService (Media3 + Dual ExoPlayer)"]
    Service --> Crossfade["CrossfadeController + LoopMix"]
    Crossfade --> DSP["PrecisionAudioSink + DspChain + Native C++"]
    Service --> Sources["SourceResolver + Addons + QuickJS"]
    Sources --> Shared[":shared (InnerTubeX, Http.client, LyricsRepository, ONNX)"]
```

| Module | Responsibility |
| :--- | :--- |
| **`:app`** | Android app (`com.sudhanshu.xmusic`), `PlaybackService`, `DownloadService`, widgets, native JNI bridges |
| **`:shared`** | Kotlin Multiplatform core: networking (`Http.client`), `StreamResolver`, `LyricsRepository`, ONNX `BeatTracker` & `VocalTracker` |
| **`:sharedUi`** | Compose Multiplatform UI components (`NowPlayingScreen`, `PlayerLyrics`, `PlayerQueue`, `PlaybackPosition`) |
| **`:desktopApp`** | Compose Desktop target with JavaCPP FFmpeg & JavaFX WebEngine |
| **`native/`** | C++17 audio analysis, `LoopMixRenderer`, DSD/DST, Oboe exclusive output, `libusb` DAC transport |
| **`backend/`** | Go WebSocket server for Listen Together sessions |

---

## 🛠 Build & Toolchain

- **JDK**: `17` (`:app`, `:shared`, `:sharedUi`) / `21` (`:desktopApp`)
- **Gradle**: `8.11.1` (via `./gradlew`)
- **Android Gradle Plugin**: `8.10.1` (with R8 `8.13.23`)
- **SDK / NDK / CMake**: `compileSdk = 37`, `targetSdk = 36`, `minSdk = 26`, `ndkVersion = 27.0.12077973`, `cmake = 3.22.1`

```bash
# Run shared & Android unit tests
./gradlew :shared:jvmTest :sharedUi:jvmTest :app:testProdDebugUnitTest --max-workers=4

# Build arm64-v8a debug APK (including all 6 native C++ .so libraries)
./gradlew :app:assembleProdDebug -Parm64Only --max-workers=4
```

### Signing

Copy `keystore.properties.example` to `keystore.properties` (gitignored) and configure your `xmusic-release.jks` credentials.

---

## 🤖 CI/CD Pipelines

- **[`ci-xmusic.yml`](.github/workflows/ci-xmusic.yml)**: Runs on every push and PR to `main` — executes JVM & Android unit tests, compiles all 6 native C++ libraries + `prodDebug` APK, and runs an API 35 Android Emulator install & launch smoke test.
- **[`release-xmusic.yml`](.github/workflows/release-xmusic.yml)**: Triggered on `v*` tags or manual dispatch — gates on unit tests, runs `lintVital`, and packages `prod` + `prodLite` APKs.

---

## 🙏 Credits & Foundation

Built as an independent application (`com.sudhanshu.xmusic`) on top of the [Music Paglu](https://github.com/sudhanshu632008-hash/MusicpagluNew) audio & playback foundation.
