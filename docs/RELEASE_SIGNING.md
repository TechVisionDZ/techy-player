# Production Signing & Release Architecture

Techy Player production releases are signed with the permanent, owner-controlled
Keystore. This document describes how that identity is stored, how CI uses it,
how to verify it, and how to keep it valid for future updates.

- **Application ID:** `com.techvisiondz.techyplayer`
- **Signing alias:** `techy-player`
- **Keystore file (owner offline copy only):** `techy-player-release.jks`
- **Certificate DN:** `CN=Younes, OU=Development, O=TECH VISION DZ, L=Algiers, ST=Algeria, C=DZ`
- **Certificate SHA-256:** `51:FB:02:C5:2A:A1:47:F5:4A:82:8E:C4:49:08:04:5E:34:72:F0:FC:3F:36:D4:50:65:18:19:3C:2D:D7:01:FF`
- **Certificate validity:** 2026-12-09 → 2054-04-26

The fingerprint above is public information. It is printed here for convenience
only: the release workflow always derives the expected fingerprint from the
Keystore supplied through secrets, and never trusts a hardcoded value.

> **Never commit the Keystore, a base64 copy of it, or any password.** `.gitignore`
> already excludes `*.jks`, `*.keystore`, `*.p12`, `*.pfx`, `keystore-base64.txt`
> and other signing artifacts.

---

## 1. Architecture

```
GitHub Secrets (4 values)
        │
        ▼
release.yml  ── validate secrets ──► decode base64 to $RUNNER_TEMP/signing/*.jks (0600)
        │                                   │
        │                                   ├─ keytool: open Keystore, read cert DN + SHA-256
        │                                   ▼
        │                            Gradle env contract
        │                            ANDROID_KEYSTORE_PATH
        │                            ANDROID_KEYSTORE_PASSWORD
        │                            ANDROID_KEY_ALIAS
        │                            ANDROID_KEY_PASSWORD
        │                                   │
        │                                   ▼
        │                        :app:assembleRelease + :app:bundleRelease
        │                                   │
        │                                   ▼
        │                  apksigner / aapt2 / jarsigner / keytool verification
        │                  (cert SHA-256, DN, package, version, schemes)
        │                                   │
        │                                   ▼
        │                  SHA-256 checksums → uploaded artifact
        │                                   │
        ▼                                   ▼
   publish job (needs: build) ── tag + commit check ──► GitHub Release
        (write permission only here, only after verification)
        │
        └─ always: delete temporary Keystore and reports
```

Key properties:

- The signing identity lives **only** in the owner's offline Keystore and in
  GitHub Actions secrets at rest. It is never written to the repository.
- Gradle reads credentials from the environment (or `-P` Gradle properties).
  `local.properties` is no longer used for release signing.
- A production build (`assembleRelease`, `bundleRelease`, `assemble`, `bundle`,
  `build`) fails immediately with a clear error when any credential is missing.
- Debug builds keep using the Android debug signing identity.
- The workflow that publishes a Release depends on the verification job, so a
  build with an invalid signature can never be published.

---

## 2. Required GitHub Secrets

Configure these under **Settings → Secrets and variables → Actions → Secrets**:

| Secret | Purpose |
| --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Base64-encoded copy of `techy-player-release.jks` |
| `ANDROID_KEYSTORE_PASSWORD` | Keystore password |
| `ANDROID_KEY_ALIAS` | `techy-player` |
| `ANDROID_KEY_PASSWORD` | Password for the `techy-player` key |
| `APPODEAL_APP_KEY` | Optional Appodeal application key passed to Gradle as a build-time `BuildConfig` field. It is never printed or committed. When absent or empty, the build still succeeds and advertising stays disabled. |

`APPODEAL_APP_KEY` is not a signing credential and is not required for a
successful build or release. Both `release.yml` and `adi-verification-apk.yml`
pass it to Gradle through the `APPODEAL_APP_KEY` environment variable and only
log whether it is configured, never its value.

Optional **repository variable** (Settings → Secrets and variables → Actions →
Variables):

| Variable | Purpose |
| --- | --- |
| `ANDROID_CERT_SHA256` | If set, the workflow refuses to build unless the supplied Keystore matches this SHA-256 (extra protection against a swapped secret) |

Secrets are masked by GitHub automatically and are never echoed by this
workflow. Do not add them to `gradle.properties`, `local.properties` committed
to Git, or any workflow file.

### Creating `ANDROID_KEYSTORE_BASE64` locally

Linux/macOS:

```bash
base64 -w0 techy-player-release.jks | tr -d '\n' > keystore-base64.txt
# copy the content into the GitHub secret, then delete the temporary file
rm keystore-base64.txt
```

Windows (PowerShell):

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("techy-player-release.jks")) |
  Set-Clipboard
# paste into the GitHub secret; nothing is written to disk
```

Verify that a base64 file decodes back byte-for-byte:

```bash
base64 -d keystore-base64.txt | sha256sum
sha256sum techy-player-release.jks
```

---

## 3. Gradle contract

Implemented in `app/build.gradle.kts`:

```kotlin
val signingPropertyNames = listOf(
    "ANDROID_KEYSTORE_PATH",
    "ANDROID_KEYSTORE_PASSWORD",
    "ANDROID_KEY_ALIAS",
    "ANDROID_KEY_PASSWORD",
)
```

Each value is resolved from `providers.environmentVariable(...)` first and then
from `providers.gradleProperty(...)`. The release `signingConfig` is attached
only when all four values are present. When a production task is requested
without them, configuration fails with:

```
Production signing is not configured. Missing: ANDROID_KEYSTORE_PATH, ...
```

No fallback key is generated and no debug signing is applied to release builds.

### GitHub Actions-only production signing

Production APK and AAB artifacts are built and signed **exclusively** by the
`Release` and `Google ADI Verification APK` workflows in GitHub Actions. Do not
sign production releases locally. The GitHub Actions runners receive the four
signing secrets described above; no workflow or documented procedure relies on
a local release build or a locally stored signing credential.

For local development, use debug builds only (`./gradlew :app:assembleDebug`) or
run unit tests (`./gradlew :app:testDebugUnitTest`). These do not require the
production Keystore.

### Appodeal application key

The Gradle build resolves `APPODEAL_APP_KEY` from the environment first and then
from a `-PAPPODEAL_APP_KEY=...` Gradle property (useful for debug testing with an
Appodeal test key). It is written into `BuildConfig.APPODEAL_APP_KEY` at build
time. When the value is missing or blank, the value is empty and Appodeal is not
initialized; no advertising is shown and the build does not fail.

---

## 4. Running the release workflow

The workflow is `.github/workflows/release.yml`.

### Manual validation (build-only, no publishing)

1. Actions → **Release** → **Run workflow**.
2. Check **`build_only`** (`true`), leave `tag` empty and `publish` unchecked.
3. The workflow builds, verifies and uploads the signed APK, AAB and
   `SHA256SUMS.txt` as Actions artifacts only.

When `build_only` is enabled, `tag` and `publish` are ignored, the source is
always checked out from `github.ref` (never a tag), and the publish job is
skipped by its job-level condition. Use this to confirm that secrets, signing
and verification work before creating a tag.

### Tag-based publication

Publication only happens when **all** of these are true:

1. A tag matching `vMAJOR.MINOR.PATCH` is pushed (e.g. `v1.2.3`).
2. Every secret is present and the Keystore opens with the supplied passwords.
3. Unit tests pass.
4. The release APK and AAB are signed by the expected certificate.
5. APK package, `versionCode` and `versionName` match the build configuration.
6. SHA-256 checksums of both artifacts are produced.
7. The tag exists, is valid, and points to the verified commit.
8. No GitHub Release exists yet for that tag.

```bash
# Only after the owner approves the version and tag:
git tag -a v1.2.3 -m "Techy Player v1.2.3"
git push origin v1.2.3
```

### Manual publication of an existing tag

Run **Release** with `tag = v1.2.3`, `publish = true` and `build_only` unchecked.
The tag must already exist and must point to the commit that was built;
otherwise the publish job fails. Existing releases are never overwritten
automatically.

---

## 5. Verifying the certificate fingerprint

### From GitHub Actions

The job summary of **Build and verify signed artifacts** shows the certificate
DN and SHA-256 read from the supplied Keystore, plus the same values read from
the built APK. The APK verification step fails if they differ.

### From your own Keystore

```bash
keytool -list -v \
  -keystore techy-player-release.jks \
  -alias techy-player | grep -E 'Owner:|SHA256:'
```

Expected SHA-256:

```
51:FB:02:C5:2A:A1:47:F5:4A:82:8E:C4:49:08:04:5E:34:72:F0:FC:3F:36:D4:50:65:18:19:3C:2D:D7:01:FF
```

### From a downloaded APK

```bash
# build-tools 37.0.0 (or the newest installed version)
apksigner verify --print-certs techy-player-1.2.3.apk
```

Compare `Signer #1 certificate SHA-256 digest` with the value above. Optionally
also check the package and version:

```bash
aapt2 dump badging techy-player-1.2.3.apk | head -n 1
```

### From a downloaded AAB

```bash
keytool -printcert -jarfile techy-player-1.2.3.aab
```

### Verifying the published checksums

```bash
sha256sum -c SHA256SUMS.txt
```

---

## 6. Backing up and restoring the signing identity

The Keystore is the permanent identity of the application. If it is lost, no
future update can be installed over an existing installation, and store
listings that use it cannot be updated.

Recommended backup policy:

1. Keep at least two offline copies of `techy-player-release.jks` (for example,
   an encrypted USB drive and an encrypted cloud vault).
2. Store the Keystore password and key password in a password manager, separate
   from the Keystore file.
3. Keep the alias documented: `techy-player`.
4. Do **not** rely on GitHub Secrets as a backup — they cannot be downloaded.
5. Record the certificate SHA-256 fingerprint so any restored copy can be
   verified.
6. Restore test: copy the backup to a temporary directory, run the fingerprint
   check in section 5, then validate through a manual, build-only run of the
   `Release` GitHub Actions workflow. Do not sign or build production releases
   locally.

If GitHub secrets must be recreated after a loss, use the backup Keystore and
its passwords; never generate a new key to "fix" the pipeline.

---

## 7. Future updates and identity continuity

- Every future release must be signed with the **same** Keystore and alias.
- Increment `versionCode` by at least 1 for every published build. Current
  repository history: v1.0.0 → 1, v1.1.0 → 2, v1.1.1 → 3, v1.1.2 → 4,
  v1.2.0 → 6 (versionCode 5 was consumed by an earlier, unpublished v1.2.0
  build tag), v1.2.1 → 7, v1.2.2 → 8, v1.2.3 → 9, v1.2.4 → 10, v1.3.0 → 11.
- Do not recreate the Keystore, change the alias, or re-key unless you
  deliberately accept a signing-identity rotation.
- If the app is ever distributed through Google Play, the same identity must be
  used for the upload key, or Play App Signing must be configured consistently.

> **Important — identity change for v1.2.0:** releases up to v1.1.2 were signed
> with a different certificate (`SHA-256 ad3c2280…fee743`). v1.2.0 uses the
> owner's new permanent Keystore (`SHA-256 51fb02c5…01ff`). Android will reject
> an in-place update from v1.1.2 to v1.2.0; users must uninstall the old build
> before installing v1.2.0. This is a one-time consequence of the identity
> rotation and cannot be avoided without the previous Keystore.

---

## 8. Troubleshooting

| Symptom | Cause | Fix |
| --- | --- | --- |
| `Missing required repository secret(s)` | One or more secrets are absent or empty | Add all four under Settings → Secrets and variables → Actions |
| `Decoded Keystore is empty` | `ANDROID_KEYSTORE_BASE64` is not valid base64 | Re-encode the `.jks` file (section 2) |
| `Could not open the Keystore with ANDROID_KEYSTORE_PASSWORD / ANDROID_KEY_ALIAS` | Wrong Keystore password, wrong alias, or corrupted upload | Compare the backup Keystore fingerprint with the documented value using `keytool -list` on your offline copy; re-upload the correct secret |
| `APPODEAL_APP_KEY is not configured` warning | Optional Appodeal secret is absent or empty | Add `APPODEAL_APP_KEY` under Settings → Secrets and variables → Actions → Secrets. The build still succeeds with advertising disabled |
| APK SHA-256 does not match Keystore | A different Keystore signed the build | Confirm the decoded Keystore is the owner's file; never substitute a new key |
| `A GitHub Release for 'vX.Y.Z' already exists` | Release already published | Do not overwrite historical releases; bump the version or get owner approval to handle the old release manually |
| `Tag ... points to ... but the verified build is ...` | Manual dispatch of a tag that is not the current commit | Run from the tagged commit or push the tag |
| `Tag 'vX.Y.Z' does not exist` | Tag not created/pushed | Create the tag after owner approval |
| `Production signing is not configured` in CI | Secrets were not passed to Gradle | Check the workflow env block and the secret names |
| Release job skipped | `publish` unchecked or `build_only` enabled on a manual run | Enable `publish`, uncheck `build_only`, and provide an existing tag |

---

## 9. Security safeguards in this setup

- No credentials in source control; `.gitignore` blocks Keystore and encoded
  copies.
- Secret validation happens before any build.
- Decoded Keystore uses `umask 077`, a `0700` directory and `0600` file, only
  under `$RUNNER_TEMP`.
- The Keystore is removed in an `if: always()` cleanup step, including on
  failure.
- The Keystore and signing reports are never uploaded as artifacts; only the
  APK, AAB and `SHA256SUMS.txt` are.
- Workflow permissions default to `contents: read`; only the publish job gets
  `contents: write`.
- The publish job is the only job that can create a GitHub Release or use
  `contents: write`. Setting `build_only = true` skips that job entirely, forces
  checkout from `github.ref` (not a tag), and never creates, pushes or modifies
  tags or releases.
- Actions are pinned to immutable commit SHAs.
- Signing verification is a hard gate before publication; there is no
  "publish anyway" path.
- No analytics or telemetry is added by this automation.
