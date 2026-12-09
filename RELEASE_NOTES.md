# Techy Player v1.2.1 — Modern UI Release

**Version:** 1.2.1 (versionCode 7)  
**Package:** `com.techvisiondz.techyplayer`  
**Developer:** Tech Vision DZ  
**Platform:** Android (Min SDK 23, Target/Compile SDK 37)

Techy Player v1.2.1 is a corrected release that ships the intended modern Techy Blue UI redesign. The v1.2.0 GitHub release was built and signed correctly, but its published artifacts were produced from a source state that did not contain the intended modern UI. v1.2.1 fixes that packaging issue while keeping the same package identity and the same permanent production signing certificate.

## What's Fixed in v1.2.1

- **Correct Modern UI Packaged:** The release artifacts now include the intended modern Techy Blue interface.
- **Same App Identity:** Package name remains `com.techvisiondz.techyplayer`; the app updates in place for existing users.
- **Same Signing Identity:** APK and AAB are signed with the same permanent owner-provided production certificate used for v1.2.0.
- **No Feature Regression Intended:** Local playback, Media3 background service, playlists, favorites, queue, lyrics, equalizer, sleep timer, video playback, and multilingual support remain intact.

## Modern UI Highlights

- **Techy Blue Visual Identity:** Electric-blue accent, refined typography, rounded surfaces, and consistent light/dark appearance.
- **Redesigned App Shell:** Floating tab bar with mini player and full-screen layers for Now Playing, Search, Playlists, Favorites, Lyrics, Equalizer, and Privacy.
- **Unified Search:** Search songs and videos from one screen with instant filtering.
- **Refined Screens:** Updated Home, Music Library, Videos, Now Playing, Queue, Lyrics, Playlists, and Settings screens.
- **Modern Components:** New shared UI system (`TechyUI`) for surfaces, headers, rows, sheets, buttons, and state panels.

## Included Since v1.2.0

- Owner-provided release signing wired through GitHub Actions secrets (no key material in the repo).
- Pinned GitHub Actions release workflow with APK/AAB build, signature verification, checksum generation, and gated publishing.
- README/release documentation updates for official artifact download and verification.

## Verification

- Version: `1.2.1` (`versionCode 7`)
- Application ID: `com.techvisiondz.techyplayer`
- Release tag: `v1.2.1`
- Signing: verified against the same pinned production certificate SHA-256 used for v1.2.0

See `SHA256SUMS.txt` in this release for APK/AAB checksums.