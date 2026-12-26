# Techy Player v1.3.0 — Android 16 Modernization

**Version:** 1.3.0 (versionCode 11)
**Package:** `com.techvisiondz.techyplayer`  
**Developer:** Tech Vision DZ  
**Platform:** Android (Min SDK 24, Target SDK 36, Compile SDK 37.2)

Techy Player v1.3.0 modernizes the build toolchain, libraries and advertising stack for Android 16 while keeping the existing playback, privacy and localization behavior.

## What's New in v1.3.0

- **Android 16 Target:** `targetSdk` is 36 (Android 16); `compileSdk` is 37.2. `minSdk` stays 24.
- **Toolchain:** AGP 9.5.3, Gradle 9.9.4, Kotlin 2.5.0.
- **AndroidX and Media3:** Core 1.20.0, Lifecycle 2.11.1, Activity Compose 1.13.1, Compose BOM 2026.12.00, Media3 1.11.2.
- **Appodeal 4.4.1:** Core and all internal modules are 4.4.1. All eight existing mediation adapters are updated.
- **BidMachine:** Official Appodeal BidMachine adapter 3.8.0.1 is added, with `io.bidmachine:ads.networks.mintegral:17.2.31.0` and `io.bidmachine:ads.networks.vungle:7.8.1.0` to match the Mintegral and Vungle SDK versions.
- **Privacy Disclosures:** The in-app Privacy Policy and `THIRD_PARTY_NOTICES.md` list BidMachine and Appodeal 4.4.1 in English, Arabic, French and Russian.
- **Diagnostics:** Debug builds log the exact interstitial gate blocker, consent state and network state. The existing placements, consent flow and privacy behavior are unchanged.

## Verification

- Version: `1.3.0` (`versionCode 11`)
- Min SDK: `24` (Android 7.0 Nougat)
- Target SDK: `36` (Android 16)
- Compile SDK: `37.2`
- Application ID: `com.techvisiondz.techyplayer`
- APK/AAB: built and signed by the GitHub Actions `Release` workflow only.

See `SHA256SUMS.txt` in the release for APK/AAB checksums.

---

# Techy Player v1.2.2 — Play Automatic Protection & MinSDK Update

**Version:** 1.2.2 (versionCode 8)
**Package:** `com.techvisiondz.techyplayer`  
**Developer:** Tech Vision DZ  
**Platform:** Android (Min SDK 24, Target/Compile SDK 37)

Techy Player v1.2.2 is a release update addressing Google Play Automatic Protection minimum SDK requirements.

## What's New & Fixed in v1.2.2

- **Minimum SDK Updated to 24:** Raised `minSdk` from 23 to 24 (Android 7.0 Nougat) to fully comply with Google Play Automatic Protection compatibility policies.
- **Same App Identity:** Package name remains `com.techvisiondz.techyplayer`; the app updates in place for existing users.
- **Same Signing Identity:** Signed with the owner-provided permanent production keystore via GitHub Actions.
- **Performance & Stability:** All local playback, Media3 background services, lyrics, equalizer, and multilingual features fully optimized and verified.

## Verification

- Version: `1.2.2` (`versionCode 8`)
- Min SDK: `24` (Android 7.0 Nougat)
- Target SDK: `37`
- Application ID: `com.techvisiondz.techyplayer`
- Release tag: `v1.2.2`

See `SHA256SUMS.txt` in this release for APK/AAB checksums.