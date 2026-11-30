# Wi-Fi Lab Android — build APK online from your phone

This package is ready for a free GitHub Actions build. No Android Studio or local computer is needed.

## Build it from an Android phone

1. Download and extract this ZIP using your phone's Files app.
2. In your phone browser, sign in to https://github.com and create a **Public** repository named `WifiLabAndroid`.
3. Upload the contents of this extracted folder to the repository, preserving folder paths:
   - `app/`
   - `.github/workflows/build-apk.yml`
   - `build.gradle.kts`
   - `settings.gradle.kts`
   - `gradle.properties`
   - `README.md`
   If GitHub's mobile upload screen does not preserve folders, use GitHub's web editor to create the workflow file at `.github/workflows/build-apk.yml`, and upload the remaining project files while preserving their paths. You can also use GitHub's browser-based Codespaces if enabled, but it is not required.
4. Open the repository's **Actions** tab. Select **Build Wi-Fi Lab APK** and tap **Run workflow** (or wait for the first push build).
5. When the run turns green, open it, scroll to **Artifacts**, and download `WiFi-Lab-debug-APK`.
6. Extract the downloaded artifact ZIP. Tap `app-debug.apk` to install it. Android may ask you to allow installs from your browser or Files app.

## Cost

GitHub states that standard GitHub-hosted runners are free and unlimited for public repositories. Keep the repository public to use that free allowance. The build artifact is retained for 7 days.

## App behavior and safety

The APK scans actual nearby Wi-Fi access points and displays SSID, BSSID, signal level, frequency band, and advertised security type. It requests Android permissions needed for Wi-Fi scan results. Android may throttle scans and may return cached results.

The app is a discovery-only scanner. It does not attempt common passwords or try to access nearby protected networks. You can test access only through normal Android connection flows using credentials you are authorized to use.
