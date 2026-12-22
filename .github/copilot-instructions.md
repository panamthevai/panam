# Copilot repository instructions

## Project shape

- Single-module Android application. The Gradle module is `:app`; the package namespace and application ID are `com.panamthevai.panam`.
- The app targets SDK 34, uses Java/Kotlin 17, AndroidX, and only has `androidx.core:core-ktx` and `androidx.appcompat:appcompat` dependencies.
- The repository has no Gradle wrapper, no checked-in test sources, and no test framework dependency.
- The primary source of truth is the repository root. Do not treat the untracked `panam/` directory as project source.

## Build and validation

**Strict rule: NEVER run `gradle`, `./gradlew`, or any local Android compilation, build, or lint command on this device.** Do not download dependencies or otherwise perform local build work; this is to save mobile data. Push source changes to GitHub and let GitHub Actions build them.

The main CI entry point is `.github/workflows/build_apk.yml`. It creates `panam.keystore` from `KEYSTORE_BASE64`, applies workflow inputs, runs `gradle assembleDebug` in GitHub Actions, bundles the APK, and publishes `panam-advanced.tar.xz` as a release. The APK is written to `app/build/outputs/apk/debug/` in the workflow environment.

## Architecture

- `app/src/main/java/com/panamthevai/panam/MainActivity.kt` owns the launcher UI. The current implementation is a programmatic `LinearLayout` + `WebView` UI; most UI code lives in this one file rather than XML layouts.
- `PublicBackgroundService.kt` starts a foreground service and polls `https://raw.githubusercontent.com/panamthevai/panam/main/app_config.json` every 60 seconds. It uses the `notice_id` value to avoid repeating notifications and stores the last ID in the `panam_prefs` SharedPreferences file.
- `app_config.json` is a remote runtime configuration and contains app metadata, notice text, version fields, and a button list. The Android service currently reads only `notice_*` and `notice_id`; workflow customization also edits this file for app name and web URL.
- `app/src/main/AndroidManifest.xml` declares the launcher activity, disabled alternate launcher aliases, required permissions, and `PublicBackgroundService`.
- `apps_templates/` contains standalone Kotlin app samples. `app/src/main/assets/02_Web_Browser_Pro.kt` is a working asset copy, not the main implementation source.
- `create_10.sh` is an interactive Termux/Android Studio-style generator: it copies a selected source file into the app asset directory, replaces `MainActivity.kt` for Kotlin/HTML/script inputs, updates `strings.xml`, commits and pushes `app/`, and dispatches the APK build workflow with a generated package ID.

## Repository conventions

- Keep Android UI implementation changes in `MainActivity.kt` unless adding proper layout resources is intentional; the existing templates and generated apps are predominantly programmatic.
- Kotlin source uses the Android `com.panamthevai/panam` namespace and `.kt` files directly under `com/panamthevai/panam`.
- The application name comes from `app/src/main/res/values/strings.xml`; keep the `app_name` string synchronized with `app_config.json["app_name"]` when changing it manually.
- Package ID changes must update `app/build.gradle` and normally remain a valid Java-style dotted ID. The workflow converts an unqualified package suffix to `com.panam.<suffix>` and strips unsupported characters.
- Preserve the disabled activity aliases in the manifest unless icon-switching behavior is intentionally removed.
- When modifying remote notice behavior, preserve `notice_id` as the deduplication key and update the default JSON with all fallback fields used by `PublicBackgroundService`.
- When adding or replacing templates, ensure `create_10.sh` can copy the selected file and that generated `.kt` sources remain in the `com.panamthevai.panam` package.
- The workflow publishes releases on GitHub and assumes `KEYSTORE_BASE64`, `KEYSTORE_PASS`, and `GITHUB_TOKEN` are available in Actions.
