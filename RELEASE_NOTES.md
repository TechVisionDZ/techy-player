# Techy Player v1.0.0 Release Notes

**Version:** 1.0.0 (versionCode 1)
**Package:** `com.techvisiondz.techyplayer`
**Developer:** Tech Vision DZ
**Platform:** Android (Min SDK 23, Target/Compile SDK 37)

Techy Player provides local audio and video playback, background media controls, playlists and queue management, equalizer and sleep timer, video playback controls and subtitles, and localized interfaces with theme options. The release includes an update framework for Google Play, RuStore, and APKPure.

## Release validation

- Production signing is configured and validated. The release APK and AAB are signed with the same production upload certificate; their signer certificate SHA-256 fingerprints match.
- APK signature verification succeeded using `apksigner`.
- R8 minification is enabled, and the APK is non-debuggable.

## Release artifacts and publication

- The production-signed APK is the only artifact to be attached to the GitHub Release.
- The production-signed AAB is retained locally for future store submissions and will not be uploaded to GitHub.
- Signing credentials and `local.properties` are never committed or uploaded.
