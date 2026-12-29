# Launcherfay

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.2.10-purple?logo=kotlin" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Compose-2026.08.00-blue?logo=jetpackcompose" alt="Compose"/>
  <img src="https://img.shields.io/badge/API-26%2B-brightgreen" alt="Min SDK"/>
  <img src="https://img.shields.io/github/license/kaskolive/launcherfay" alt="License"/>
  <img src="https://img.shields.io/github/v/release/kaskolive/launcherfay" alt="Release"/>
</p>

A minimalistic Android launcher that organizes apps into named **spaces** — separate workspaces for work, games, finance, or any other category.

> ⚠️ **Disclaimer:** This launcher is designed to replace your home screen. It does not collect any data, has no ads, and requires no Google Play Services.

## ✨ Features

| Feature | Description |
|---------|-------------|
| 🗂️ **Spaces** | Create named spaces, add apps, reorder and delete. Each space is isolated. |
| 🔄 **Quick switch** | Tap a space to see its apps. Tap an app to launch it. Press back to exit the space. |
| 🎯 **Floating button** | Semi-transparent "Launcherfay" overlay button (left-middle, draggable). Tap to instantly return to the active space from any app. |
| 🔔 **Notification** | Persistent notification shows the active space name. Tap to open the launcher. |
| 📋 **Recent stack** | Recently launched apps appear below the active space for quick relaunch. |
| ⚙️ **Settings** | Toggle floating button on/off, view permission status. |
| 🔍 **Search** | Filter spaces by name from the home screen. |

## 📸 Screenshots

| Home | Active Space | Settings | Floating Button |
|------|-------------|----------|----------------|
| ![](screenshots/home.png) | ![](screenshots/active_space.png) | ![](screenshots/settings.png) | ![](screenshots/floating_button.png) |

## 📱 Try it

[Download the latest APK](https://github.com/kaskolive/launcherfay/releases/latest) and install it on your device.

```bash
# Or build from source
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## 🔒 Permissions

| Permission | Why |
|------------|-----|
| `POST_NOTIFICATIONS` | Required on Android 13+ to show the active space notification. |
| `SYSTEM_ALERT_WINDOW` | Required to draw the floating overlay button on top of other apps. |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_DATA_SYNC` | Required to keep the floating button alive while another app is in the foreground. |

## 🛠 Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material3
- **Architecture:** MVVM (AndroidViewModel + StateFlow)
- **Database:** Room (with KSP)
- **Build:** Gradle 9.4.1, AGP 9.2.0
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 37

## 📁 Project Structure

```
app/
├── src/main/
│   ├── java/com/launcherfay/app/
│   │   ├── data/          # Room database, DAO, converters
│   │   ├── model/         # Data classes (Space, InstalledApp, RecentApp)
│   │   ├── repository/    # SpaceRepository
│   │   ├── ui/            # Compose screens (ActiveSpace, SpaceList, Settings, Dialogs)
│   │   ├── viewmodel/     # MainViewModel
│   │   ├── FloatingButtonService.kt  # Overlay button service
│   │   ├── NotificationHelper.kt     # Notification management
│   │   └── MainActivity.kt           # Single activity
│   └── res/               # Resources (icons, strings, colors)
└── build.gradle.kts
```

## 📄 License

This project is licensed under the Apache License 2.0 — see the [LICENSE](LICENSE) file for details.

## 🤝 Contributing

Contributions are welcome! Feel free to open issues or submit pull requests.
