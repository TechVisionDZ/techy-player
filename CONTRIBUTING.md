# Contributing to Techy Player

Copyright © 2026 TECH VISION DZ. All Rights Reserved.  
Owned by Younes Meliani.

## Closed-Source Policy

Techy Player is a proprietary, closed-source project developed and maintained by **TECH VISION DZ**. Public contributions, pull requests, and unauthorized code submissions are **not accepted**. 

## Internal Development & Review Guidelines

For authorized internal contributors and team members working on Techy Player:

### 1. Code Standards & Architecture
- **Language:** Idiomatic Kotlin (currently targeting Kotlin 2.2.10).
- **UI Framework:** Declarative Jetpack Compose and Material 3 design principles, adhering to the established Premium Modern visual guidelines.
- **Architecture:** MVVM (Model-View-ViewModel) architecture utilizing Kotlin Coroutines and StateFlow for reactive state management.
- **Modularity & Maintainability:** Keep composables modular, reusable, and cleanly separated from business logic and repository layers.

### 2. Media Playback & Performance
- **Media Engine:** Preserve the robustness of AndroidX Media3 (ExoPlayer and MediaSession) for audio and video playback.
- **Background Playback:** Maintain stable foreground service behavior (`PlaybackService` with `mediaPlayback` service type) and media notification controls.
- **Resource Management:** Ensure efficient memory utilization, smooth scrolling, and optimized UI recomposition.

### 3. User Privacy & Security
- **Local-First Architecture:** Respect Android media permissions (`READ_MEDIA_AUDIO`, `READ_MEDIA_VIDEO`) and scoped storage. Do not introduce unauthorized telemetry, analytics, or tracking SDKs.
- **External Network Usage:** Network access is strictly restricted to optional lyrics fetching via LRCLIB. Do not transmit user library metadata or playback history.
- **Secrets Protection:** Never commit signing keys, keystores, or sensitive credentials. Protect `local.properties`.

### 4. Security Vulnerability Reporting
If you discover a security vulnerability within Techy Player, please report it directly to the project ownership rather than opening public issues.
