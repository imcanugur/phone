# 📱 Phone — Kotlin Multiplatform (Android)

Kotlin Multiplatform (KMP) + Compose Multiplatform Android application developed inside a **WSL2 + Docker** container environment.

---

## 📋 Prerequisites

* **OS:** Windows with **WSL2** (recommended) or Linux.
* **Docker:** [Docker Desktop](https://www.docker.com/products/docker-desktop/) (with WSL2 backend enabled on Windows) or Docker Engine on Linux.
* **Editor (Optional):** VS Code with the [Dev Containers Extension](https://marketplace.visualstudio.com/items?itemName=ms-vscode-remote.remote-containers).
* **USB Debugging (Windows Host):** [usbipd-win](https://github.com/dorssel/usbipd-win) installed on Windows for physical device connection.

---

## 🚀 Quick Start (WSL + Docker)

1. Start and build the container in the background:
   ```bash
   docker compose up -d --build
   ```
2. Enter the container shell:
   ```bash
   docker compose exec kmp-dev bash
   # or via container name:
   docker exec -it mobile_app bash
   ```
3. Inside the container (working directory `/workspaces/mobile`):
   ```bash
   ./gradlew :composeApp:assembleDebug
   ```
test call
   adb shell am broadcast -n tr.canugur.phone/.debug.DebugIncomingCallReceiver \
  -a tr.canugur.phone.ACTION_TEST_INCOMING_CALL \
  --es number "+905551234567" \
  --es name "Can Ugur"

---

## 📦 APK Build & Output

When you run the assemble task, Gradle outputs the ready-to-install debug APK:

```bash
./gradlew :composeApp:assembleDebug
```

### 📍 APK File Location
```text
composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

You can transfer this APK directly to any Android device or install it via ADB:
```bash
adb install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk
```

---

## 💻 Gradle Build Commands Reference

| Action | Command | Purpose |
| :--- | :--- | :--- |
| **Compile Debug APK** | `./gradlew :composeApp:assembleDebug` | Builds `composeApp-debug.apk` |
| **Full Project Build** | `./gradlew build` | Compiles and validates all modules |
| **Clean Artifacts** | `./gradlew clean` | Wipes temporary build caches |
| **Direct Install via ADB** | `adb install -r composeApp/build/outputs/apk/debug/composeApp-debug.apk` | Installs APK onto connected device |

---

## 📱 Hardware Debugging (Physical Android Device)

### 1. Windows USB Passthrough (`usbipd-win`)

If you develop inside Docker / WSL2 on Windows, connect your physical Android phone directly:

1. Open **PowerShell as Administrator** on Windows.
2. List attached USB devices:
   ```powershell
   usbipd list
   ```
3. Attach your device to WSL (using `--auto-attach` so it persists during ADB resets):
   ```powershell
   usbipd attach --wsl --busid <BUSID> --auto-attach
   ```
4. In your container terminal, start ADB and verify:
   ```bash
   adb kill-server
   adb start-server
   adb devices -l
   ```
5. When your device status shows `device` (e.g. `xxxx device usb:...`), install and run:
   ```bash
   ./gradlew :androidApp:installDebug -t
   ```

---

### 2. Wireless ADB Debugging (Over Wi-Fi)

#### A. Via USB Switch (Port 1111 or 5555)
1. Connect via USB first and ensure it appears in `adb devices`.
2. Discover phone's Wi-Fi IP:
   ```bash
   adb shell ip -4 addr show wlan0
   ```
3. Enable TCP mode:
   ```bash
   adb tcpip 1111
   ```
4. Connect wirelessly:
   ```bash
   adb connect <PHONE_IP_ADDRESS>:1111
   adb devices -l
   ```

#### B. Android 11+ Pairing Code (No USB Cable Needed)
1. On phone: **Developer Options → Wireless debugging → Pair device with pairing code**.
2. In container terminal:
   ```bash
   adb pair <PHONE_IP_ADDRESS>:<PAIRING_PORT>
   # Enter the 6-digit code shown on your phone
   adb connect <PHONE_IP_ADDRESS>:<CONNECTION_PORT>
   adb devices -l
   ```

---

## 🛠️ Tech Stack & Version Matrix

| Component | Version | Purpose |
| :--- | :--- | :--- |
| **Target Platform** | `Android Only (KMP)` | Kotlin Multiplatform targeting Android APK |
| **Kotlin** | `2.5.0` | Core language |
| **Compose Multiplatform** | `1.13.0` | Declarative UI framework |
| **Material 3** | `1.13.0` | Android Material 3 components |
| **Android Gradle Plugin** | `9.3.1` | Android build system |
| **Gradle** | `9.9.3` | Build automation tool |
| **Compile / Target SDK** | `37 (minor 1) / 37` | Latest Android API support |
| **Minimum SDK** | `24` | Android 7.0+ compatibility |
| **Java Runtime / Target** | `OpenJDK 21 / JVM 11` | Container JVM & bytecode target |

---

## 👨‍💻 Author

**Can Ugur**  
*Full-stack Architect & Open Source Craftsman*  

[![GitHub](https://img.shields.io/badge/GitHub-Profile-181717?style=flat&logo=github)](https://github.com/imcanugur) 
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Connect-0A66C2?style=flat&logo=linkedin)](https://linkedin.com/in/can-ugur)

> *"Stop configuring. Start building."*

---

## ⚖️ License

Distributed under the **MIT License**. See `LICENSE` for more information.

<p align="center">
  <i>Made with ☕ and passion in the dev cave.</i>
</p>
