# Wi-Fi Lab Android

A native Android Wi-Fi scanner companion app. It displays nearby access point SSIDs, BSSIDs, signal levels, frequency bands and advertised security capabilities.

## Build
1. Install Android Studio (Hedgehog or newer) and Android SDK 35.
2. Open this folder in Android Studio.
3. Let Gradle sync.
4. Connect an Android phone with USB debugging enabled, or use an emulator (a real phone is required for real nearby Wi-Fi scans).
5. Press Run.

## Android permissions / scan behavior
- The app requests `ACCESS_FINE_LOCATION`; Android requires this for Wi-Fi scan results.
- On Android 13+, it also requests `NEARBY_WIFI_DEVICES`.
- Location services and Wi-Fi must be enabled.
- Android may throttle scan requests. The app shows the most recent cached scan if a fresh scan cannot start.

## Scope
This app performs discovery only. It does not attempt passwords, connect to networks, bypass security, or transmit credentials. A normal website cannot access the phone's Wi-Fi radio; this native app is the scanning component.
