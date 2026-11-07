# Techy Player

Techy Player is a native Android player for browsing and playing music and videos stored on your device. It brings local media libraries, playback tools, and personal settings together in a Material 3 interface.

## Features

- **Local music library:** Browse and play audio by All songs, Artists, Albums, or Folders, with sorting, search, and folder-level play-all.
- **Playlists, favorites, and queue:** Create playlists, save favorite tracks, and manage the playback queue.
- **Background playback:** Continue listening with playback controls in the Android notification and media controls.
- **Home-screen widget:** Show album art, title, artist, and previous/play-pause/next controls without opening the app.
- **Lyrics:** Read lyrics embedded in your files, follow synchronized LRC lyrics with automatic highlighting, or search online manually.
- **Video library and player:** Browse local videos and play them with fullscreen controls.
- **Video playback tools:** Adjust playback speed and aspect ratio, use touch gestures for seeking, brightness, and volume, load subtitle files, and select available audio or subtitle tracks. Video playback position is remembered.
- **Audio tools:** Use the built-in equalizer where supported by the device, and set a sleep timer to pause music playback.
- **Material 3 interface:** A Compose-based interface with a mini player.
- **Themes:** Choose System, Light, Dark, AMOLED black, Ocean, Sunset, or dynamic wallpaper colors.
- **Languages:** English, Arabic, French, and Russian, with an option to follow the system language.

## Privacy and security

Techy Player is designed around local media playback:

- Audio and video libraries are accessed on-device using Android's media permissions, which the app requests when needed.
- There is no account sign-in, cloud media library, or media upload feature.
- Playlists, favorites, recent tracks, and settings are stored on the device. Android system backup behavior may depend on the device's backup settings.
- The app has no advertising, analytics, or tracking integration.
- Internet access is used only when you explicitly search for lyrics online. The song title and artist you enter are sent to LRCLIB (lrclib.net) to retrieve matching lyrics. No library data or listening history is sent.
- Playback notifications show the current track and controls while media is playing. They can be disabled in Android settings.
- The privacy policy is available in the app under Settings → Privacy.

Only download the APK from the official release linked below.

## Compatibility and app information

| Item | Details |
| --- | --- |
| Latest release | v1.1.0 |
| Platform | Android |
| Minimum Android version | Android 6.0 (API 23) |
| Package ID | `com.techvisiondz.techyplayer` |
| Release artifact | `Techy-Player-v1.1.0.apk` |

## Download and install

Download **`Techy-Player-v1.1.0.apk`** from the official [Techy Player v1.1.0 release](https://github.com/nnou64396/techy-player/releases/tag/v1.1.0). You can also [download the APK directly](https://github.com/nnou64396/techy-player/releases/download/v1.1.0/Techy-Player-v1.1.0.apk).

**Access note:** The repository is currently private. You must have authorized GitHub access to view the release and download its APK.

To install:

1. Download `Techy-Player-v1.1.0.apk` to your Android device.
2. Open the downloaded file.
3. If prompted, allow your browser or file manager to install apps from that source in Android settings.
4. Confirm installation, then open Techy Player.

Android may show a security prompt when installing an APK downloaded outside an app store. The v1.1.0 GitHub Release provides the APK; it does not provide an AAB.

## Technologies

- Kotlin and the Android SDK
- Jetpack Compose and Material 3
- AndroidX Media3, including ExoPlayer and media sessions
- Gradle with Kotlin DSL

## Roadmap

The following are potential future steps, not features or release commitments:

- Continue improving playback reliability, accessibility, and automated test coverage.

## Developer and official website

Developed by **Tech Vision DZ**. The [official GitHub repository](https://github.com/nnou64396/techy-player) is the project page and source for releases. No separate official website is listed in the repository or v1.0.0 release information.

## License

Techy Player is proprietary, closed-source software. Its source code is not licensed for public use, reuse, modification, redistribution, or the creation of derivative works. All rights are reserved by the developer.

No permission is granted to copy, modify, distribute, sublicense, or reuse any part of this project without prior explicit written permission from the copyright holder.
