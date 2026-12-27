# KARAL TERMINAL OS

**Karal Terminal OS** is a professional, terminal-style **Android HOME launcher** built with **Kotlin + Jetpack Compose**.

It gives your phone a Linux-terminal *visual* experience while keeping normal touch interaction (tap, scroll, swipe).  
**This is not a command-line shell and it does not execute terminal commands.**

## Highlights

- App shortcuts (long-press icon: Apps, System, Config)

- Real Android launcher (HOME intent) — can be set as default Home app
- Terminal-inspired UI: dark background, monospace typography, green/amber/white/blue themes
- Boot-style animated intro (display-only)
- Home dashboard: hostname, live clock/date, battery, network, storage, RAM, device/OS/CPU info
- App drawer: auto-discovers installed launchable apps, search, A-Z/recent sort, tap to launch
- Recent apps (apps launched from Karal; see Android limits below)
- Device info screen with refresh + quick links to Android settings
- Notification mirror screen (requires explicit Notification Access permission)
- Settings with DataStore persistence (theme, font size, animations, greeting, clock format, hostname, etc.)
- Offline-only: no backend, no Firebase, no analytics, no accounts
- No root required

## Android Limits (Honest)

- A third-party launcher **cannot** replace the system status bar or the system notification shade.
- A third-party launcher **cannot** replace the lock screen.
- Notification mirroring works only after the user manually grants **Notification Access**.
- Some system details (e.g., Wi‑Fi SSID) are restricted by Android privacy/permissions; the app shows what is available via legitimate APIs.
- Global "recent tasks" access is restricted for third-party launchers; the Recents screen shows apps opened from Karal.

## Project Structure

```
KaralTerminalOS/
├── .github/workflows/android-apk.yml   # GitHub Actions APK build
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/main/
│       ├── AndroidManifest.xml          # HOME launcher intent filter + notification listener
│       ├── java/com/karal/terminalos/
│       │   ├── MainActivity.kt          # Launcher shell + navigation
│       │   ├── KaralApp.kt
│       │   ├── data/                    # Apps/System/Settings/Notifications repositories
│       │   ├── vm/                      # MainViewModel (MVVM)
│       │   └── ui/
│       │       ├── theme/               # Terminal themes & typography
│       │       ├── components/          # Reusable terminal UI components
│       │       └── screens/             # Home, Apps, Recents, Device, Notifs, Settings, About
│       └── res/                         # Icons, strings, theme XML
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── README.md
```

## Build Locally (Android Studio)

### Prerequisites
- Android Studio (latest stable recommended)
- JDK 17
- Android SDK (API 35 installed)

### Steps
1. Clone/open the project in Android Studio:
   - `File > Open` → select the `KaralTerminalOS` folder
2. Let Gradle sync complete.
3. Build a debug APK:
   - `Build > Build Bundle(s) / APK(s) > Build APK(s)`
   - or run: `./gradlew :app:assembleDebug`
4. The debug APK will be at:
   - `app/build/outputs/apk/debug/app-debug.apk`

### Install on device
- Enable "Install unknown apps" for your installer (if needed).
- Install the APK, then press Home and select **Karal Terminal OS** as the default launcher.
- You can also open the in-app Settings screen and tap **"SET AS DEFAULT HOME (SYSTEM)"**.

## GitHub Actions APK Build

The workflow is at: `.github/workflows/android-apk.yml`

It runs on:
- push to `main` or `master`
- pull requests to `main` or `master`
- manual `workflow_dispatch`

### What it does
- Sets up JDK 17 and Android SDK
- Validates Gradle wrapper
- Runs unit tests (`testDebugUnitTest`)
- Runs lint (`lintDebug`)
- Builds debug APK (`assembleDebug`)
- Builds release APK (`assembleRelease`, unsigned unless signing is configured)
- Uploads APKs and reports as artifacts

### Download the APK from GitHub Actions
1. Open your repository on GitHub.
2. Go to **Actions** tab.
3. Open the latest successful **"Build Android APK"** run.
4. Scroll to **Artifacts**.
5. Download **`karal-terminal-os-debug-apk`**.
6. Unzip and install the APK on your Android device.

## Permissions & Privacy

Requested/used permissions are minimal:
- `ACCESS_NETWORK_STATE` / `ACCESS_WIFI_STATE` for connectivity display
- `BIND_NOTIFICATION_LISTENER_SERVICE` (system permission on the listener service; only active if you enable Notification Access manually)

No dangerous runtime permissions are needed for normal launcher operation.

The app:
- works fully offline
- stores settings locally using DataStore
- does not collect or transmit data

## Customization

In **Settings** you can change:
- Theme (Green / Amber / White / Blue)
- Font size
- Animations on/off
- 24h/12h clock
- Show/hide system info and recent apps on Home
- Default app sort (A–Z / Recent)
- Hostname and boot greeting

## Troubleshooting

### Gradle sync/build fails
- Make sure **JDK 17** is selected in Android Studio (`Gradle JDK`).
- Ensure Android SDK Platform 35 is installed.
- Run `./gradlew --version` and `./gradlew :app:assembleDebug --stacktrace`.

### Apps list is empty
- The app uses launcher package visibility queries (`ACTION_MAIN` + `CATEGORY_LAUNCHER`).
- On some managed/work profiles, apps may be restricted by the system.

### Notifications not showing in the app
- This is expected until you enable **Notification Access** for Karal Terminal OS.
- Go to Settings > Notification access and enable it (or use the in-app button).
- Remember: the system notification shade is still the real Android shade.

### Can't set as default launcher
- Open Android settings: `Apps > Default apps > Home app` (path varies by OEM).
- Or use the in-app **"SET AS DEFAULT HOME (SYSTEM)"** button.

### Release APK is unsigned
- The workflow builds a release APK, but it will be unsigned unless you add signing config/keystore secrets.
- Debug APK is always produced and installable for testing.

## Tech Stack

- Kotlin
- Jetpack Compose + Material 3
- MVVM (ViewModel + StateFlow)
- DataStore (Preferences)
- Coroutines / Flow
- Android Launcher intents (`ACTION_MAIN`, `CATEGORY_HOME`)

## License

This project is provided as-is for personal/custom use. Add your preferred license if you plan to distribute it.
