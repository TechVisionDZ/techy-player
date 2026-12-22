# Third-Party Notices & Attributions

Techy Player incorporates or relies upon various open-source software libraries, frameworks, and external services. Their respective copyrights and licenses are detailed below.

---

## 1. Open Source Libraries & Frameworks

### AndroidX & Jetpack Compose Libraries
- **Libraries:** `core-ktx`, `lifecycle-runtime-ktx`, `lifecycle-viewmodel-compose`, `activity-compose`, `compose-bom`, `animation`, `ui`, `ui-graphics`, `ui-tooling`, `ui-tooling-preview`, `ui-test-manifest`, `ui-test-junit4`, `material3`, `material-icons-core`
- **Copyright:** Copyright © The Android Open Source Project / Google LLC.
- **License:** Apache License 2.0

### AndroidX Media3
- **Libraries:** `media3-exoplayer`, `media3-session`, `media3-common`, `media3-ui`
- **Copyright:** Copyright © The Android Open Source Project / Google LLC.
- **License:** Apache License 2.0

### Kotlin & Coroutines
- **Copyright:** Copyright © JetBrains s.r.o. and Kotlin Foundation.
- **License:** Apache License 2.0

### Testing Frameworks
- **Libraries:** JUnit (`junit:junit`), AndroidX JUnit (`androidx.test.ext:junit`), Espresso (`androidx.test.espresso:espresso-core`)
- **Copyright:** Copyright © JUnit contributors, Google LLC.
- **Licenses:** Eclipse Public License 1.0 (JUnit 4), Apache License 2.0 (AndroidX Test & Espresso)

---

## 2. Third-Party Services & SDKs

### Appodeal Advertising SDK
- **SDK:** Appodeal Android SDK Core (`com.appodeal.ads.sdk:core:4.4.0`, interstitial ads only; internal `advertising`, `analytics`, `consent`, `ext`, and `network` modules at `4.4.0`)
- **Provider:** Appodeal
- **Mediation & Adapters:** Appodeal mediation with the following approved adapters and resolved network SDKs:

| Adapter | Adapter version | Resolved network SDK |
| --- | --- | --- |
| IAB | `1.8.1.1` | `com.explorestack:iab:1.8.1` |
| AppLovin | `13.6.3.0` | `com.applovin:applovin-sdk:13.6.3` |
| Bigo Ads | `5.9.0.0` | `com.bigossp:bigo-ads:5.9.0` |
| DT Exchange | `8.4.6.0` | `com.fyber:marketplace-sdk:8.4.6`, `com.fyber.omsdk:om-sdk:1.5.4` |
| Mintegral | `17.1.61.0` | `com.mbridge.msdk.oversea:mbridge_android_sdk:17.1.61` |
| MobileFuse | `1.11.0.0` | `com.mobilefuse.sdk:mobilefuse-sdk-core:1.11.0` (plus `common`, `mraid`, `omsdk`, `telemetry`, `vast`, and `mobilefuse-video-player` `1.11.0`) |
| Unity Ads | `4.17.0.0` | `com.unity3d.ads:unity-ads:4.17.0` |
| Vungle | `7.7.4.0` | `com.vungle:vungle-ads:7.7.4` |

- **Transitive Google Components:** Google Play services `play-services-ads-identifier:18.3.0`, `play-services-appset:16.0.2`, `play-services-base:18.5.0`, `play-services-basement:18.9.0`, `play-services-tasks:18.2.0`, and `play-services-cronet:18.0.1`; Google User Messaging Platform (`com.google.android.ump:user-messaging-platform:4.0.0`).
- **Other Transitive Support Libraries:** `androidx.work:work-runtime:2.7.0` (via Unity Ads), `org.chromium.net:cronet-api:72.3626.96`, `com.explorestack:protobuf-java:3.16.0`, `com.appodeal:protobuf-models:1.4.4`.
- **Excluded Dependencies:** AdMob, Meta Audience Network, Amazon, Google Ad Manager, Yandex, alternative mediation engines, and analytics/attribution adapters are not included. The AppLovin adapter’s legacy `com.google.android.exoplayer:exoplayer:2.17.1` transitive dependency is excluded; the app uses Media3 `1.5.0` instead.
- **Analytics & Crash Reporting:** Appodeal includes its own internal `analytics:4.4.0` module, and the AppLovin SDK contains a native crash reporter. The app does not add separate third-party analytics or crash-reporting SDKs.
- **Purpose:** Displays occasional interstitial advertisements after the user explicitly closes a video session or pauses playback and exits the Now Playing screen. Consent is handled through Appodeal’s consent management (including Google UMP components), and the app checks `ConsentManager.canShowAds()` before every ad request. When required by the active CMP configuration, **Settings → Privacy** provides a Privacy Options entry.
- **License:** Appodeal SDK License Agreement — https://appodeal.com/sdk-license-agreement/. Each mediated ad network SDK is governed by its own license terms.
- **Privacy Policy:** https://www.appodeal.com/privacy-policy

### LRCLIB (`lrclib.net`)
- **Purpose:** Used optionally to search and retrieve synchronized lyrics for music playback upon explicit user request.
- **Attribution & Ownership:** LRCLIB is an independent third-party web service. TECH VISION DZ claims no ownership over LRCLIB, its API, or any lyrics retrieved through the service. Lyrics content remains the property of their respective copyright holders.

---

## 3. Media and Assets

Techy Player is a local media player designed to play audio and video files stored locally on the user's device. 
- **User Media:** TECH VISION DZ claims no ownership over music, video files, playlists, album artwork, or lyrics imported, stored, or played by users on their devices.
- **App Assets:** Application icons and interface assets are original designs owned by TECH VISION DZ or standard Material Design components.
