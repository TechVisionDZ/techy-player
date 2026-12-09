# Techy Player

[![GitHub Release](https://img.shields.io/github/v/release/TechVisionDZ/techy-player?include_prereleases&style=flat-square&color=blue)](https://github.com/TechVisionDZ/techy-player/releases/tag/v1.2.1)
[![Platform](https://img.shields.io/badge/Platform-Android_6.0%2B_%28API_23%2B%29-brightgreen?style=flat-square)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-purple?style=flat-square)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-blue?style=flat-square)](https://developer.android.com/jetpack/compose)

Techy Player is a native Android music and video player for browsing and playing media stored on your device. It brings local media libraries, playback tools, and personal settings together in a modern Material 3 interface.

---

## What’s New in v1.2.1 — Modern UI Release

- **Correct Modern UI Shipped:** v1.2.1 repackages the intended modern Techy Blue redesign that was missing from the v1.2.0 published artifacts.
- **Techy Blue Visual Identity:** Electric-blue brand palette, refined typography, rounded surfaces, and cohesive light/dark appearance derived from the app logo.
- **Redesigned App Shell:** Floating tab bar with mini player, streamlined navigation, and full-screen layers for player, search, playlists, lyrics, and settings.
- **Unified Search:** Dedicated search across songs and videos with instant filtering.
- **Refined Library & Playback:** Updated Home dashboard, Music/Video library screens, Now Playing, queue, lyrics, playlists, and settings with the modern component system.
- **Same Trusted Core:** Local-first playback, Media3 background service, playlists/favorites/queue, lyrics, equalizer, sleep timer, and multilingual support preserved.

---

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
- **Custom Themes:** Choose between System, Light, Dark, AMOLED Black, Ocean, Sunset, or dynamic wallpaper colors.
- **Multilingual Support:** Fully localized in English, Arabic, French, and Russian, with system language matching and runtime selection.

---

## Localization Improvements — v1.1.1

Version 1.1.1 introduces comprehensive localization enhancements and fixes across supported languages:
- **Encoding Repair:** Fixed corrupted/double-encoded UTF-8 string resources in Arabic, French, and Russian.
- **Unicode Rendering:** Ensured correct Unicode text rendering for complex scripts across UI components.
- **RTL & LTR Layouts:** Implemented proper Arabic RTL presentation and correct LTR alignment for English, French, and Russian.
- **State Persistence:** Added reliable runtime language selection persistence.
- **Regression Testing:** Added automated JVM regression tests covering string encoding validity, resource key parity, format argument matching, and script correctness.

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
- **No Tracking:** The app contains no advertising, analytics, or tracking SDKs.
- **Explicit Network Usage:** Internet access is used exclusively when searching for online lyrics via LRCLIB (lrclib.net) with user-provided song titles and artists. No playback history or library metadata is transmitted.
- **Privacy Policy:** Accessible within the app under **Settings → Privacy**.

---

## Compatibility and App Information

| Item | Details |
| --- | --- |
| Latest Release | **v1.2.1** |
| Platform | Android |
| Minimum Android Version | Android 6.0 (API 23) |
| Target / Compile SDK | Android 37 |
| Package ID | `com.techvisiondz.techyplayer` |
| Release Artifact | `techy-player-1.2.1.apk` |

---

## Download and Install

Download **`techy-player-1.2.1.apk`** from the official [Techy Player v1.2.1 Release](https://github.com/TechVisionDZ/techy-player/releases/tag/v1.2.1). You can also [download the APK directly](https://github.com/TechVisionDZ/techy-player/releases/download/v1.2.1/techy-player-1.2.1.apk). Each release also includes the signed AAB and a `SHA256SUMS.txt` checksum file.

**Upgrade note:** v1.2.0 was the first release signed with the new permanent production identity. If you are upgrading from a pre-v1.2.0 version, uninstall the old version first. If you are on v1.2.0, v1.2.1 installs as a normal update (same package and same signing certificate).

### Installation Steps:
1. Download `techy-player-1.2.1.apk` to your Android device.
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
