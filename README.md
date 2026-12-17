# IKY CORE

Android project for Redmi 9A / Android 10 and newer.

## Build with GitHub
1. Upload the **contents** of this ZIP to the root of a GitHub repository (keep `.github`).
2. Open **Actions**.
3. Run **Build IKY CORE APK**.
4. Download artifact `IKY-CORE-debug-apk`; it contains `app-debug.apk`.

## Implemented functions
- Lists launchable apps and launches the selected app.
- Requests Android's real overlay permission and starts a draggable floating panel.
- Saves the selected game's package as a local profile.
- Provides Android settings access and a brightness restore entry point.

## Important technical limits
This is a real Android app, not a visual mockup. Android 10 does not allow an ordinary app to inject into other games, force their FPS, change their internal graphics settings, or apply kernel-level CPU/GPU tuning. Those require game-specific support, privileged/root access, or supported external APIs. This project does not pretend those unsupported controls work. The brightness restore action only restores a value if an initial value has been saved; no system setting is silently changed by this app.
