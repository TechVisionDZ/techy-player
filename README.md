# Techy Player

[![GitHub Release](https://img.shields.io/github/v/release/TechVisionDZ/techy-player?include_prereleases&style=flat-square&color=blue)](https://github.com/TechVisionDZ/techy-player/releases/tag/v1.4.0)
[![Platform](https://img.shields.io/badge/Platform-Android_7.0%2B_%28API_24%2B%29-brightgreen?style=flat-square)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-purple?style=flat-square)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-blue?style=flat-square)](https://developer.android.com/jetpack/compose)

Techy Player is a native Android music and video player for browsing and playing media stored on your device. It brings local media libraries, playback tools, and personal settings together in a modern Material 3 interface — 100% ad-free.

---

## What’s New in v1.4.0 — Complete Ad-Free Restoration

- **100% Ad-Free:** Permanently removed Appodeal, BidMachine, and all advertising network dependencies.
- **Clean Privacy Policy:** Removed advertising disclosures and advertising consent prompts across all supported languages.
- **Pure Local Media Player:** Fast, responsive, ad-free media player with no ad network initialization at startup.
- **Version:** 1.4.0 (versionCode 12). Minimum Android version: Android 7.0 (API 24).

---

## What’s New in v1.3.0 — Android 16 Modernization

- **Android 16 Ready:** Target SDK 36 (Android 16) with compile SDK 37.2, AGP 9.5.3, Gradle 9.9.4 and Kotlin 2.5.0. Minimum SDK stays 24.
- **Modern Dependencies:** AndroidX Core 1.20.0, Lifecycle 2.11.1, Activity Compose 1.13.1, Compose BOM 2026.12.00 and Media3 1.11.2.
- **Version:** 1.3.0 (versionCode 11). Minimum Android version: Android 7.0 (API 24).

---

## What’s New in v1.2.1 — Modern UI Release

- **Techy Blue Visual Identity:** Electric-blue brand palette, refined typography, rounded surfaces, and cohesive light/dark appearance derived from the app logo.
- **Redesigned App Shell:** Floating tab bar with mini player, streamlined navigation, and full-screen layers for player, search, playlists, lyrics, and settings.
- **Unified Search:** Dedicated search across songs and videos with instant filtering.
- **Refined Library & Playback:** Updated Home dashboard, Music/Video library screens, Now Playing, queue, lyrics, playlists, and settings with the modern component system.
- **Same Trusted Core:** Local-first playback, Media3 background service, playlists/favorites/queue, lyrics, equalizer, sleep timer, and multilingual support preserved.

---

## Features

- **Local Music Library:** Browse and play audio by All songs, Artists, Albums, or Folders, with sorting, search, and folder-level play-all.
- **Playlists, Favorites, and Queue:** Create playlists, save favorite tracks, and manage the playback queue.
- **Background Playback:** Continue listening with playback controls in Android notifications and media controls via AndroidX Media3.
- **Home-Screen Widget:** Show album art, title, artist, and playback controls without opening the app.
- **Lyrics Support:** Read embedded lyrics, follow synchronized LRC lyrics with automatic highlighting, or search online manually via LRCLIB.
- **Video Library and Player:** Browse local videos and play them with full-screen controls, custom playback speed, aspect ratio adjustment, touch gestures (seeking, brightness, volume), subtitle support, and remembered playback positions.
- **Audio Tools:** Built-in equalizer (where supported by the device) and sleep timer to pause playback automatically.
- **Material 3 Interface:** Declarative Jetpack Compose UI with mini player and smooth animations.
- **Custom Themes:** Choose between Light, Dark, or System mode matching system preferences.
- **Multilingual Support:** Fully localized in English, Arabic, French, and Russian, with system language matching and runtime selection.

---

## Supported Languages

- **Arabic (العربية)** (with full RTL support)
- **English**
- **French (Français)**
- **Russian (Русский)**

---

## Privacy and Security

Techy Player is designed around secure local media playback:

- **Local Access:** Audio and video libraries are accessed on-device using standard Android storage and media permissions.
- **No Cloud Dependency:** There is no account sign-in, cloud media library, or media upload feature.
- **Local Persistence:** Playlists, favorites, recent tracks, and settings remain on your device.
- **No Advertising:** Techy Player is completely ad-free. No advertising SDKs, ad trackers, or mediation adapters are included.
- **Explicit Network Usage:** Internet access is used exclusively for optional online lyrics search via LRCLIB (lrclib.net). Online lyrics search sends only the song title and artist query you explicitly enter. No playback history or media library data is transmitted.
- **Privacy Policy:** Accessible within the app under **Settings → Privacy Policy**.

---

## Compatibility and App Information

| Item | Details |
| --- | --- |
| Latest Release | **v1.4.0** (versionCode 12) |
| Platform | Android |
| Minimum Android Version | Android 7.0 (API 24) |
| Target SDK | Android 16 (API 36) |
| Compile SDK | Android 37.2 |
| Package ID | `com.techvisiondz.techyplayer` |
| Release Artifact | `techy-player-1.4.0.apk` |

---

## Download and Install

Download **`techy-player-1.4.0.apk`** from the official [Techy Player v1.4.0 Release](https://github.com/TechVisionDZ/techy-player/releases/tag/v1.4.0). You can also [download the APK directly](https://github.com/TechVisionDZ/techy-player/releases/download/v1.4.0/techy-player-1.4.0.apk). Each release also includes the signed AAB and a `SHA256SUMS.txt` checksum file.

### Installation Steps:
1. Download `techy-player-1.4.0.apk` to your Android device.
2. Open the downloaded file via your file manager or browser.
3. When prompted, allow installation from unknown sources in your Android security settings.
4. Complete the installation and launch Techy Player.

---

## Technical Stack

- **Language:** Kotlin 2.x
- **UI Framework:** Jetpack Compose & Material 3
- **Media Engine:** AndroidX Media3 (ExoPlayer & MediaSession)
- **Build System:** Gradle with Kotlin DSL
- **Architecture:** MVVM with Kotlin Coroutines & StateFlow

---

## Development

To build and test Techy Player locally:

```bash
# Clone the repository
git clone https://github.com/TechVisionDZ/techy-player.git
cd techy-player

# Build debug APK
./gradlew assembleDebug

# Run unit and localization regression tests
./gradlew test
```

---

## Developer

Developed by **Tech Vision DZ**. The [official GitHub repository](https://github.com/TechVisionDZ/techy-player) serves as the primary project page and release source.

---

## Documentation & Legal

- **[License](LICENSE):** Proprietary and closed-source software terms (Copyright © 2026 TECH VISION DZ. All Rights Reserved. Owned by Younes Meliani).
- **[Copyright Notice](COPYRIGHT.md):** Detailed intellectual property ownership and exclusions.
- **[Third-Party Notices](THIRD_PARTY_NOTICES.md):** Attributions and open-source licenses for AndroidX, Jetpack Compose, Media3, and external services.

---

## License

Techy Player is proprietary, closed-source software. Its source code is not licensed for public use, reuse, modification, redistribution, or the creation of derivative works. All rights are reserved by the copyright holder (Copyright © 2026 TECH VISION DZ. All Rights Reserved. Owned by Younes Meliani).

No permission is granted to copy, modify, distribute, sublicense, or reuse any part of this project without prior explicit written permission from the copyright holder. Please refer to [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for further details.
