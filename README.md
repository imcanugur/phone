<p align="center">
  <h1 align="center">📱 Phone</h1>
  <p align="center">
    <strong>Modern Android Default Dialer, Two-Way Shizuku Call Recorder &amp; Cloud Sync</strong><br/>
    Built with Kotlin Multiplatform (Android-only), Compose Multiplatform, Material 3 Expressive, Hexagonal + MVI Architecture, and Android 16 Live Updates.
  </p>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-2.5.0-7F52FF?style=flat&logo=kotlin&logoColor=white" alt="Kotlin" />
  <img src="https://img.shields.io/badge/Compose%20Multiplatform-1.13.0-4285F4?style=flat&logo=jetpackcompose&logoColor=white" alt="Compose" />
  <img src="https://img.shields.io/badge/Android-API%2024--37-3DDC84?style=flat&logo=android&logoColor=white" alt="Android API" />
  <img src="https://img.shields.io/badge/Architecture-Hexagonal%20%2B%20MVI-0B57D0?style=flat" alt="Architecture" />
  <img src="https://img.shields.io/badge/License-MIT-black?style=flat" alt="License" />
</p>

---

## ✨ Highlights

- **Default Phone & In-Call Experience (`InCallService` / `TelecomManager`)**
  - Full-screen Material You **Incoming** (swipe or tap horizontal Answer/Decline pill) and **Active Call** UI with live tabular timer, DTMF keypad, Mute, Speaker, Hold, Add Call, and one-tap Recording.
  - Clean **3-tab navigation** (**Calls**, **Contacts**, **Settings**) with Material 3 Dynamic Color, filter chips (*All*, *Missed*, *Contacts*, *Recorded*), collapsible Favorites, grouped call log cards, and an inline `.m4a` audio player.
  - Spring-animated **T9 Smart Keypad** modal sheet with wide pill buttons and instant contact matching.
- **Two-Way Call Recording via Shizuku (`UID 2000`)**
  - Captures crystal-clear uplink + downlink voice via `AudioSource.VOICE_CALL` (`4`) using a Shizuku `UserService` (`com.android.shell` `AttributionSource` context) without requiring root.
  - Streams 48 kHz mono PCM-16 directly into hardware-accelerated **AAC-LC `.m4a`** (`MediaCodec` + `MediaMuxer`) with resilient binder & crash guards.
- **Android 16 Live Updates & HyperOS Live Call Chips**
  - Uses `NotificationCompat.CallStyle.forOngoingCall`, `POST_PROMOTED_NOTIFICATIONS`, `setRequestPromotedOngoing(true)`, and live `shortCriticalText` (`● REC`, `HOLD`, live chronometer) for native status-bar Live Call Chips on Android 16+ and Xiaomi HyperOS.
  - Built-in Xiaomi/HyperOS OEM helper for one-tap **Auto-start**, **Unrestricted Battery**, and **Notification** configuration.
- **Offline-First Storage & Cloud Sync**
  - Local Single Source of Truth powered by **Room 3 KMP** + `BundledSQLiteDriver`.
  - **Google Drive v3** upload and **Google Calendar v3** event attachment sync via **Ktor**.
- **Localization & Resource Discipline**
  - 100% externalized XML vector drawables (`ic_*.xml`) and multi-language string resources (`values/strings.xml` English default + `values-tr/strings.xml` Turkish).

---

## 🏗️ Architecture & Module Topology

Strictly enforces **Hexagonal (Ports & Adapters) + MVI + Multi-Module** boundaries:
- `:feature:*:domain` modules are pure Kotlin + Coroutines (zero Android SDK, Compose, Room, or Ktor imports).
- `:feature:*:ui` and `:feature:*:data` depend only on their own `:domain` module — never on each other.
- `@Immutable` MVI contracts with `ImmutableList` and type-safe `AppResult<T>` error propagation across layers.

```text
phone/
├── build-logic/convention/        # KmpLibrary & KmpFeature Gradle convention plugins
├── composeApp/                    # Android entry point, MainActivity, Koin DI, Settings Hub, Debug Telecom tools
├── core/
│   ├── common/                    # BaseViewModel (SupervisorJob + onCleared), DispatcherProvider
│   ├── database/                  # Room 3 KMP database & DAOs (offline-first SSOT)
│   ├── designsystem/              # PhoneTheme (Material You), ContactAvatar, DialerSearchBar, XML icons & strings
│   ├── model/                     # AppResult<T>, CallRecord, CallDirection, SyncState, ShizukuStatus
│   ├── navigation/                # Type-safe AppRoute & AppNavigator
│   └── recorder-engine/           # CallRecorderPort + Shizuku UID 2000 RecorderUserService + AAC/M4A engine
└── feature/
    ├── dialer/     (domain | data | ui)   # InCallService, Live Updates, CallLog/Contacts, T9 Keypad & InCallUI
    ├── recordings/ (domain | data | ui)   # Recordings list, audio player & Shizuku authorization/binding
    └── sync/       (domain | data | ui)   # Google Drive upload & Google Calendar attachment sync
```

---

## 📋 Prerequisites

- **OS:** Windows with **WSL2** (recommended) or Linux.
- **Docker:** [Docker Desktop](https://www.docker.com/products/docker-desktop/) (WSL2 backend) or Docker Engine on Linux.
- **Editor (Optional):** VS Code with the [Dev Containers Extension](https://marketplace.visualstudio.com/items?itemName=ms-vscode-remote.remote-containers).
- **USB Debugging (Windows Host):** [usbipd-win](https://github.com/dorssel/usbipd-win) for USB passthrough, or Wireless ADB (Android 11+).

---

## 🚀 Quick Start (WSL2 + Docker)

1. Build and start the development container:
   ```bash
   docker compose up -d --build
   ```
2. Open a shell inside the container (`/workspaces/mobile`):
   ```bash
   docker compose exec kmp-dev bash
   ```
3. Compile the debug APK:
   ```bash
   ./gradlew :composeApp:assembleDebug
   ```
4. Install onto your connected Android device:
   ```bash
   adb install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk
   ```

> **APK Output Path:** `composeApp/build/outputs/apk/debug/composeApp-debug.apk`

---

## 🧪 Testing Incoming Calls via ADB (Debug Build)

The `debug` source set includes a real `TelecomManager` self-managed `ConnectionService` (`DebugTelecomConnectionService`) and broadcast trigger so you can test the full Incoming Call UI, Live Call Chips, and In-Call flow without needing a second phone:

```bash
adb shell am broadcast \
  -n tr.canugur.phone/.debug.DebugIncomingCallReceiver \
  -a tr.canugur.phone.ACTION_TEST_INCOMING_CALL \
  --es number "+905555555555" \
  --es name "Can Ugur"
```

---

## 📱 Physical Device & Wireless ADB Debugging

### Option 1 — Wireless ADB (Android 11+, No USB Needed)
1. On phone: **Developer Options → Wireless debugging → Pair device with pairing code**.
2. Inside the container:
   ```bash
   adb pair <PHONE_IP>:<PAIRING_PORT>
   adb connect <PHONE_IP>:<CONNECTION_PORT>
   adb devices -l
   ```

### Option 2 — Windows USB Passthrough (`usbipd-win`)
1. Open **PowerShell as Administrator** on Windows:
   ```powershell
   usbipd list
   usbipd attach --wsl --busid <BUSID> --auto-attach
   ```
2. Inside the container:
   ```bash
   adb kill-server && adb start-server && adb devices -l
   ```

---

## 💻 Gradle Commands Reference

| Action | Command |
| :--- | :--- |
| **Build Debug APK** | `./gradlew :composeApp:assembleDebug` |
| **Full Project Build** | `./gradlew build` |
| **Clean Build Artifacts** | `./gradlew clean` |
| **Install APK via ADB** | `adb install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk` |
| **Recorder Logs** | `adb logcat -s PhoneRecorder ShizukuShellContext` |

---

## 🛠️ Tech Stack & Version Matrix

| Component | Version | Purpose |
| :--- | :--- | :--- |
| **Target Platform** | `KMP (Android Only)` | Kotlin Multiplatform targeting Android APK |
| **Kotlin** | `2.5.0` | Core language |
| **Compose Multiplatform** | `1.13.0` | Declarative UI framework |
| **Material 3** | `1.13.0` | Material You & Expressive UI components |
| **Android Gradle Plugin** | `9.3.1` | Android build system |
| **Gradle** | `9.9.3` | Build automation |
| **Room KMP / SQLite** | `3.0.3` / `2.7.1` | Offline-first local database |
| **Koin** | `4.2.2` | Dependency Injection |
| **Ktor** | `3.6.2` | Google Drive & Calendar REST client |
| **Shizuku API** | `13.1.5` | UID 2000 `VOICE_CALL` audio capture |
| **Compile / Target SDK** | `37 (minor 1) / 37` | Android 16/17 Live Updates & latest APIs |
| **Minimum SDK** | `24` | Android 7.0+ compatibility |
| **Java Runtime / Target** | `OpenJDK 21 / JVM 11` | Container JVM & bytecode target |

---

## 👨‍💻 Author

**Can Ugur**  
*Full-stack Architect & Open Source Craftsman*

[![GitHub](https://img.shields.io/badge/GitHub-imcanugur-181717?style=flat&logo=github)](https://github.com/imcanugur)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-can--ugur-0A66C2?style=flat&logo=linkedin)](https://linkedin.com/in/can-ugur)

---

## ⚖️ License

Distributed under the **MIT License**. See [LICENSE](LICENSE) for more information.

<p align="center">
  <i>Made with ☕ and passion in the dev cave.</i>
</p>