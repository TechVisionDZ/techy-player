# AI Developer Guidelines (AGENTS.md)

Copyright © 2026 TECH VISION DZ. All Rights Reserved.  
Owned by Younes Meliani.

This document establishes mandatory rules and technical specifications for AI assistants and automated development tools working within the Techy Player codebase.

---

## 1. Verified Project Technical Specifications

All specifications below have been verified directly against the project configuration:

- **Project Name:** Techy Player
- **Project Owner:** TECH VISION DZ (Younes Meliani)
- **Application ID / Namespace:** `com.techvisiondz.techyplayer`
- **Kotlin Version:** `2.5.0`
- **Android Gradle Plugin (AGP):** `9.5.3`
- **Gradle Version:** `9.9.4`
- **Compose BOM Version:** `2026.12.00`
- **AndroidX Media3 Version:** `1.11.2`
- **Appodeal SDK Version:** `4.4.1` (with BidMachine adapter `3.8.0.1`)
- **Minimum SDK (`minSdk`):** `24` (Android 7.0 Nougat)
- **Compile SDK (`compileSdk`):** `37.2`
- **Target SDK (`targetSdk`):** `36` (Android 16)
- **Version Code (`versionCode`):** `11`
- **Version Name (`versionName`):** `"1.3.0"`
- **Architecture:** MVVM with Kotlin Coroutines & StateFlow
- **UI Framework:** Jetpack Compose and Material 3
- **Media Engine:** AndroidX Media3 (ExoPlayer & MediaSession)
- **Background Playback:** `PlaybackService` configured with `foregroundServiceType="mediaPlayback"`
- **Online Synchronized Lyrics:** Integrated via LRCLIB (`lrclib.net`)
- **Supported Languages:** English, Arabic (with RTL support), French, Russian

---

## 2. Mandatory Agent Rules & Constraints

### Architecture & Code Quality
- **Preserve Architecture:** Maintain the established MVVM architecture, Jetpack Compose UI patterns, and StateFlow reactive pipelines.
- **Dependency Management:** Do not introduce new library dependencies or upgrade existing dependency versions without explicit authorization.
- **Localization & RTL:** Preserve full multilingual support and Arabic RTL layout presentation across all UI changes.

### Media & Storage Integrity
- **Playback & Foreground Services:** Never alter or remove `PlaybackService`, media session handling, or foreground service declarations without explicit authorization.
- **Storage & Permissions:** Respect Android runtime permissions and scoped storage (`READ_MEDIA_AUDIO`, `READ_MEDIA_VIDEO`).
- **Data Privacy:** Do not implement telemetry, tracking, analytics, or remote transmission of user media metadata. Maintain the strict local-first privacy standard.

### Security & Secrets Management
- **Protect Credentials:** Never expose, hardcode, or log release signing credentials, keystore passwords, or API secrets.
- **Local Properties:** Never modify or expose `local.properties`.
- **Release Signing:** Do not alter release signing configurations or build type optimizations without authorization.

### Git & File Operations
- **No Git Operations:** Do not perform Git write operations (commit, push, branch switching, rebasing). Never run `git add .` or `git add -A`.
- **Preserve Protected Paths:** Never modify or delete protected system files, `.artifacts/`, `.idea/codeStyles/`, or `.idea/inspectionProfiles/`.
- **Targeted Edits:** Make surgical, precise edits using built-in tools rather than wholesale file overwrites whenever possible.
