# Techy Player

Techy Player is a native Android player for browsing and playing music and videos stored on your device. It brings local media libraries, playback tools, and personal settings together in a Material 3 interface.

## Features

- **Local music library:** Browse and play audio available on your device.
- **Playlists, favorites, and queue:** Create playlists, save favorite tracks, and manage the playback queue.
- **Background playback:** Continue listening with playback controls in the Android notification and media controls.
- **Video library and player:** Browse local videos and play them with fullscreen controls.
- **Video playback tools:** Adjust playback speed and aspect ratio, use touch gestures for seeking, brightness, and volume, load subtitle files, and select available audio or subtitle tracks. Video playback position is remembered.
- **Audio tools:** Use the built-in equalizer where supported by the device, and set a sleep timer to pause music playback.
- **Material 3 interface:** A Compose-based interface with a mini player.
- **Themes:** Choose Light, Dark, or System appearance.
- **Languages:** English, Arabic, French, and Russian, with an option to follow the system language.

## Privacy and security

Techy Player is designed around local media playback:

- The v1.0.0 app manifest does not request the Android `INTERNET` permission.
- There is no account sign-in, cloud media library, or media upload feature in this release.
- Audio and video libraries are accessed on-device using Android's media permissions, which the app requests when needed.
- The app has no app-level advertising or analytics integration.
- App settings are stored on the device. Android system backup behavior may depend on the device's backup settings.

Only download the APK from the official release linked below.

## Compatibility and app information

| Item | Details |
| --- | --- |
| Latest release | v1.0.0 |
| Platform | Android |
| Minimum Android version | Android 6.0 (API 23) |
| Package ID | `com.techvisiondz.techyplayer` |
| Release artifact | `app-release.apk` |

## Download and install

Download **`app-release.apk`** from the official [Techy Player v1.0.0 release](https://github.com/nnou64396/techy-player/releases/tag/v1.0.0). You can also [download the APK directly](https://github.com/nnou64396/techy-player/releases/download/v1.0.0/app-release.apk).

**Access note:** The repository is currently private. You must have authorized GitHub access to view the release and download its APK.

To install:

1. Download `app-release.apk` to your Android device.
2. Open the downloaded file.
3. If prompted, allow your browser or file manager to install apps from that source in Android settings.
4. Confirm installation, then open Techy Player.

Android may show a security prompt when installing an APK downloaded outside an app store. The v1.0.0 GitHub Release provides the APK; it does not provide an AAB.

## Technologies

- Kotlin and the Android SDK
- Jetpack Compose and Material 3
- AndroidX Media3, including ExoPlayer and media sessions
- Gradle with Kotlin DSL

## Multi-store update framework

The app contains a **foundation** for store-aware updates: it can represent Google Play, RuStore, and APKPure as update sources, keep a preferred source, detect some installer sources, and route update requests through provider interfaces.

That framework is **not a working automatic updater in v1.0.0**. The Google Play and RuStore providers report that their in-app update SDKs are not integrated. APKPure's provider also does not implement in-app updates; updates there would need to be handled through APKPure. Consequently, this release does not check for, download, or install updates through those stores. The framework is groundwork for possible future integrations, not evidence that store distribution or updating is operational.

## Roadmap

The following are potential future steps, not features or release commitments:

- Implement and validate store-specific update flows where supported by each store.
- Provide a clear external update path for stores that do not support in-app updates.
- Continue improving playback reliability, accessibility, and automated test coverage.

## Developer and official website

Developed by **Tech Vision DZ**. The [official GitHub repository](https://github.com/nnou64396/techy-player) is the project page and source for releases. No separate official website is listed in the repository or v1.0.0 release information.

## License

Techy Player is proprietary, closed-source software. Its source code is not licensed for public use, reuse, modification, redistribution, or the creation of derivative works. All rights are reserved by the developer.

No permission is granted to copy, modify, distribute, sublicense, or reuse any part of this project without prior explicit written permission from the copyright holder.
