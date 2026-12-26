# Techy Player

[![GitHub Release](https://img.shields.io/github/v/release/TechVisionDZ/techy-player?include_prereleases&style=flat-square&color=blue)](https://github.com/TechVisionDZ/techy-player/releases/tag/v1.3.0)
[![Platform](https://img.shields.io/badge/Platform-Android_7.0%2B_%28API_24%2B%29-brightgreen?style=flat-square)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-purple?style=flat-square)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-blue?style=flat-square)](https://developer.android.com/jetpack/compose)

Techy Player is a native Android music and video player for browsing and playing media stored on your device. It brings local media libraries, playback tools, and personal settings together in a modern Material 3 interface.

---

## What’s New in v1.3.0 — Android 16 Modernization

- **Android 16 Ready:** Target SDK 36 (Android 16) with compile SDK 37.2, AGP 9.5.3, Gradle 9.9.4 and Kotlin 2.5.0. Minimum SDK stays 24.
- **Modern Dependencies:** AndroidX Core 1.20.0, Lifecycle 2.11.1, Activity Compose 1.13.1, Compose BOM 2026.12.00 and Media3 1.11.2.
- **Appodeal 4.4.1 with BidMachine:** Appodeal Core is upgraded to 4.4.1 and all eight existing adapters are updated. The official BidMachine adapter 3.8.0.1 is added with its Mintegral and Vungle network modules.
- **Privacy Disclosures Updated:** The in-app Privacy Policy now names BidMachine and Appodeal 4.4.1 in all four languages.
- **Version:** 1.3.0 (versionCode 11). Minimum Android version: Android 7.0 (API 24).

---

## What’s New in v1.2.3 — Ads and Privacy Update

- **Consent-Gated Interstitial Ads:** Adds Appodeal mediation with interstitial ads only. Ads can appear after you explicitly close a video or leave Now Playing. Playback remains ad-free.
- **Privacy Disclosures:** Adds Appodeal advertising and consent details to the in-app Privacy Policy and documentation.
- **Privacy Options:** Adds a Privacy Options entry under **Settings → Privacy** when the active consent configuration requires it.
- **Version:** 1.2.3 (versionCode 9). Minimum Android version: Android 7.0 (API 24).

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
- **Advertising:** Occasional interstitial ads are provided by the Appodeal SDK (Core `4.4.1`, interstitial only) with Appodeal mediation and nine approved network adapters: IAB `1.8.1.1`, AppLovin `13.7.1.0`, BidMachine `3.8.0.1`, Bigo Ads `6.3.0.0`, DT Exchange `8.5.2.0`, Mintegral `17.2.31.0`, MobileFuse `1.13.1.0`, Unity Ads `4.22.0.0`, and Vungle `7.8.1.0`. Appodeal and its mediated advertising partners may process device and advertising data, including the advertising ID, IP address, and app-set data, as described in the in-app Privacy Policy and Appodeal’s policy at https://www.appodeal.com/privacy-policy. Ads are only considered after you explicitly close a video or pause playback and leave the Now Playing screen; they never appear during music or video playback.
- **Consent:** Appodeal’s consent management uses consent components including Google User Messaging Platform (UMP) and requests consent where required before ads are shown. When the active CMP configuration requires it, **Settings → Privacy** exposes a Privacy Options entry to review or change choices. Every ad request also checks `ConsentManager.canShowAds()`.
- **Ad Network Scope:** The app does not include the standalone AdMob SDK, Meta Audience Network, Amazon, Yandex, other mediation engines, or analytics/attribution adapters. BidMachine brings its own Google Ad Manager bidding modules (`io.bidmachine:ads.networks.gam*`). Appodeal’s internal analytics module, BidMachine’s analytics module and AppLovin’s built-in native crash reporter are included transitively with their SDKs; the app does not add separate third-party analytics or crash-reporting SDKs.
- **Resolved Advertising Components:**

| Component | Resolved dependency |
| --- | --- |
| Appodeal Core | `com.appodeal.ads.sdk:core:4.4.1` (internal `advertising`, `analytics`, `consent`, `ext`, `network` modules `4.4.1`) |
| IAB | adapter `1.8.1.1` → `com.explorestack:iab:1.8.1` |
| AppLovin | adapter `13.7.1.0` → `com.applovin:applovin-sdk:13.7.1` |
| BidMachine | adapter `3.8.0.1` → `io.bidmachine:ads:3.8.0` (with `io.bidmachine:ads.networks.mintegral:17.2.31.0`, `io.bidmachine:ads.networks.vungle:7.8.1.0`, `io.bidmachine:ads.networks.gam:3.8.0.3`, and BidMachine Media3 artifacts `1.7.1.0`) |
| Bigo Ads | adapter `6.3.0.0` → `com.bigossp:bigo-ads:6.3.0` |
| DT Exchange | adapter `8.5.2.0` → `com.fyber:marketplace-sdk:8.5.2`, `com.fyber.omsdk:om-sdk:1.5.4` |
| Mintegral | adapter `17.2.31.0` → `com.mbridge.msdk.oversea:mbridge_android_sdk:17.2.31` |
| MobileFuse | adapter `1.13.1.0` → `com.mobilefuse.sdk:mobilefuse-sdk-core:1.13.1` (plus `common`, `mraid`, `omsdk`, `telemetry`, `vast`, and `mobilefuse-video-player` `1.13.1`) |
| Unity Ads | adapter `4.22.0.0` → `com.unity3d.ads:unity-ads:4.22.0` |
| Vungle | adapter `7.8.1.0` → `com.vungle:vungle-ads:7.8.1` |
| Google Play services (transitive) | `play-services-ads-identifier:18.3.0`, `play-services-appset:16.0.2`, `play-services-base:18.5.0`, `play-services-basement:18.9.0`, `play-services-tasks:18.2.0`, `play-services-cronet:18.0.1` |
| Google UMP (transitive) | `com.google.android.ump:user-messaging-platform:4.0.0` |

  Media3 is at `1.11.2`; the AppLovin adapter’s legacy `com.google.android.exoplayer:exoplayer:2.17.1` transitive dependency is excluded and is not packaged.
- **Explicit Network Usage:** Internet access is used for optional online lyrics search via LRCLIB (lrclib.net) and for Appodeal ad requests. Online lyrics search sends only the song title and artist you provide. No playback history or media library data is transmitted by Techy Player.
- **Privacy Policy:** Accessible within the app under **Settings → Privacy**.

---

## Compatibility and App Information

| Item | Details |
| --- | --- |
| Latest Release | **v1.3.0** (versionCode 11) |
| Platform | Android |
| Minimum Android Version | Android 7.0 (API 24) |
| Target SDK | Android 16 (API 36) |
| Compile SDK | Android 37.2 |
| Package ID | `com.techvisiondz.techyplayer` |
| Release Artifact | `techy-player-1.3.0.apk` |

---

## Download and Install

Download **`techy-player-1.3.0.apk`** from the official [Techy Player v1.3.0 Release](https://github.com/TechVisionDZ/techy-player/releases/tag/v1.3.0). You can also [download the APK directly](https://github.com/TechVisionDZ/techy-player/releases/download/v1.3.0/techy-player-1.3.0.apk). Each release also includes the signed AAB and a `SHA256SUMS.txt` checksum file.

**Upgrade note:** v1.2.0 was the first release signed with the new permanent production identity. If you are upgrading from a pre-v1.2.0 version, uninstall the old version first. Later releases, including v1.3.0, install as normal updates over v1.2.0 or later (same package and same signing certificate).

### Installation Steps:
1. Download `techy-player-1.3.0.apk` to your Android device.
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
