# Techy Player v1.1.0 Release Notes

**Version:** 1.1.0 (versionCode 2)
**Package:** `com.techvisiondz.techyplayer`
**Developer:** Tech Vision DZ
**Platform:** Android (Min SDK 23, Target/Compile SDK 37)

Techy Player v1.1.0 is a major music experience update. It adds full music-library navigation, embedded and online lyrics, synchronized lyric playback, home-screen widgets, additional themes and a dedicated privacy policy, while removing the in-app App Updates system.

## Highlights

### Music library
- Browse the library by **All**, **Artists**, **Albums** and **Folders**.
- Sort by title, artist, album, duration or recently added.
- Search across the current library view.
- Folder hierarchy with breadcrumbs and play-all.
- Automatic synchronization with MediaStore when the library changes.

### Lyrics
- Automatic detection of lyrics embedded in ID3, FLAC and MP4 tags.
- Manual online lyrics search powered by LRCLIB.
- Synchronized LRC lyrics with current-line highlighting and automatic scrolling.

### Home-screen widgets
- Album artwork with a graceful fallback when artwork is unavailable.
- Song title and artist.
- Previous, Play/Pause and Next controls.
- Playback control without opening the application.

### Themes and customization
- Dark, Light and AMOLED Black themes.
- Ocean and Sunset color schemes.
- Dynamic colors derived from the system wallpaper on supported devices.
- Theme selection persists across launches.

### Notifications and playback
- Dedicated media notification channel and provider.
- Reliable foreground, background and locked-screen playback controls.
- Android 13+ notification permission handling.
- Single notification system with no duplicate controls.

### Privacy
- Dedicated Privacy Policy screen available from Settings.
- Clear disclosure of internet access, online lyrics search, notifications and widgets.

### Simplification
- Completely removed the in-app App Updates system, including its providers, preferences, strings, tests and network logic.

### Languages
Improved multilingual support for Arabic, French, Russian and English.

## Release validation

- Production signing is configured and validated. The release APK is signed with the existing production upload certificate.
- APK signature verification is performed with `apksigner`.
- R8 minification is enabled, and the APK is non-debuggable.

## Release artifacts and publication

- The production-signed APK is the only artifact attached to the GitHub Release.
- The production-signed AAB is retained locally for future store submissions and is not uploaded to GitHub.
- Signing credentials and `local.properties` are never committed or uploaded.

## Installation

Download the APK attached to the v1.1.0 release and install it on your Android device. If version 1.0.0 is already installed, the new version should install as an update while preserving application data, provided the signing certificate matches.
