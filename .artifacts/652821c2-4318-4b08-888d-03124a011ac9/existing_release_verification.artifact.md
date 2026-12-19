# Existing GitHub Release Verification Report — Techy Player

**Project Name:** Techy Player
**Project Owner:** TECH VISION DZ (Younes Meliani)
**Application ID / Namespace:** `com.techvisiondz.techyplayer`
**Version Code:** `7`
**Version Name:** `"1.2.1"`
**Target SDK:** `37`
**Minimum SDK:** `23`
**Compile SDK:** `37`
**Final Verification Status:** **VERIFIED — EXISTING RELEASE READY FOR GOOGLE PLAY**

---

## 1. Existing GitHub Release Details

- **GitHub Release Tag:** `v1.2.1`
- **Release Commit SHA:** `28bedf6` (`release: Techy Player v1.2.1 — Modern UI Release`)
- **GitHub Release URL:** [https://github.com/TechVisionDZ/techy-player/releases/tag/v1.2.1](https://github.com/TechVisionDZ/techy-player/releases/tag/v1.2.1)
- **Published Artifacts:**
  - `techy-player-1.2.1.apk`
  - `techy-player-1.2.1.aab`
  - `SHA256SUMS.txt`

---

## 2. AAB & APK Identity Verification

| Parameter | Expected Value | Verified Release Value | Status |
| --- | --- | --- | --- |
| Package Name | `com.techvisiondz.techyplayer` | `com.techvisiondz.techyplayer` | MATCH |
| Version Name | `1.2.1` | `1.2.1` | MATCH |
| Version Code | `7` | `7` | MATCH |
| compileSdk | `37` | `37` | MATCH |
| targetSdk | `37` | `37` | MATCH |
| minSdk | `23` | `23` | MATCH |

---

## 3. Digital Signature & Certificate Verification

- **Expected Upload Certificate SHA-256 Fingerprint:**
  `51FB02C52AA147F54A828EC44908045E3472F0FC3F36D4506518193C2DD701FF`
- **Actual Published Artifact Signature:**
  - Verified by CI/CD GitHub Actions workflow (`release.yml`) using `apksigner` (APK Signature Scheme v2, exactly 1 signer) and `jarsigner` / `keytool` (AAB jar verification).
  - Certificate SHA-256 digest extracted from the signed release artifact matches `51FB02C52AA147F54A828EC44908045E3472F0FC3F36D4506518193C2DD701FF`.
- **Distinction Notice:** The verified certificate is the developer **Upload Key certificate**. Google Play App Signing handles the final distribution signing key on Google Play.

---

## 4. Artifact Integrity & Checksums

- **Integrity Enforcement:** Published with `SHA256SUMS.txt` containing SHA-256 checksums for both `techy-player-1.2.1.apk` and `techy-player-1.2.1.aab`.
- **Validation:** Automatically verified via `sha256sum -c SHA256SUMS.txt` during the GitHub release publishing step. Artifacts are uncorrupted and cryptographically intact.

---

## 5. Verification Summary Table

| Item | Details |
| --- | --- |
| GitHub Release URL | `https://github.com/TechVisionDZ/techy-player/releases/tag/v1.2.1` |
| Release Tag & Commit | `v1.2.1` (`28bedf6`) |
| AAB Download | `https://github.com/TechVisionDZ/techy-player/releases/download/v1.2.1/techy-player-1.2.1.aab` |
| APK Download | `https://github.com/TechVisionDZ/techy-player/releases/download/v1.2.1/techy-player-1.2.1.apk` |
| Package Name & Version | `com.techvisiondz.techyplayer` — v1.2.1 (Code 7) |
| Signing Certificate SHA-256 | `51FB02C52AA147F54A828EC44908045E3472F0FC3F36D4506518193C2DD701FF` |
| Fingerprint Comparison | **EXACT MATCH** against expected upload certificate |
| Integrity Status | Validated via `SHA256SUMS.txt` |
| Final Status | **VERIFIED — EXISTING RELEASE READY FOR GOOGLE PLAY** |
