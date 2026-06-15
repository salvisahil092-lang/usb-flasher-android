# USB Flasher for Android

A native Android app to create bootable USB drives from your smartphone.
Supports Windows, Linux distros, and Raspberry Pi images.

---

## Features

- **Windows** — Windows 10 & 11 bootable USB (NTFS + bootloader)
- **Linux** — Ubuntu, Debian, Kali, Fedora, Mint, Arch, Manjaro, Pop!_OS
- **Raspberry Pi** — Official RPi OS, Ubuntu Server, Kali ARM, RetroPie, Home Assistant
- **Format USB** — FAT32, NTFS, exFAT, EXT4
- **Download manager** — Resume interrupted downloads, SHA256 verification
- **Root + Shizuku** — Works with rooted and non-rooted (Shizuku) devices

---

## Requirements

| Requirement | Details |
|---|---|
| Android | 9.0+ (API 28+) |
| USB OTG | Required (most modern phones) |
| Root | Strongly recommended for full functionality |
| Storage | 2–8 GB free for ISO files |
| Architecture | arm64-v8a (most modern phones) |

---

## Project Structure

```
app/src/main/java/com/usbflasher/
├── MainActivity.kt                    # Entry point + navigation
├── data/
│   ├── models/Models.kt               # Data classes (OSEntry, FlashState, etc.)
│   └── repository/OSRepository.kt    # All OS entries + download URLs
├── core/
│   ├── usb/
│   │   ├── RootExecutor.kt           # Root shell command runner
│   │   └── USBDeviceManager.kt       # USB detection + permissions
│   ├── flash/
│   │   └── ISOFlasher.kt             # dd raw + Windows copy flashing
│   ├── format/
│   │   └── USBFormatter.kt           # FAT32 / NTFS / exFAT formatting
│   └── download/
│       └── ISODownloader.kt          # HTTP download + checksum verify
└── ui/
    ├── MainViewModel.kt               # Central state management
    ├── theme/Theme.kt                 # Dark blue techy color palette
    └── screens/
        ├── HomeScreen.kt              # Main screen (OS picker + USB selector)
        └── FlashScreen.kt             # Download + flash progress screen
```

---

## Setup & Build

### 1. Clone and open in Android Studio

```bash
git clone https://github.com/yourname/usb-flasher-android.git
cd usb-flasher-android
```

Open the project in **Android Studio Ladybug (2024.2)** or later.

### 2. Add missing Gradle catalog entries

In `gradle/libs.versions.toml`, ensure these are present:

```toml
[versions]
agp = "8.6.0"
kotlin = "2.0.0"
coreKtx = "1.13.1"
lifecycleRuntimeKtx = "2.8.0"
activityCompose = "1.9.0"
composeBom = "2024.09.00"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
androidx-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }
junit = { group = "junit", name = "junit", version = "4.13.2" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version = "1.2.1" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version = "3.6.1" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
```

### 3. Build APK

```bash
./gradlew assembleDebug
```

APK will be at: `app/build/outputs/apk/debug/app-debug.apk`

### 4. Install on device

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

**Note:** Do NOT publish to Google Play — low-level USB write access violates Play policies.
Distribute as a direct APK download.

---

## How It Works

### Linux / Raspberry Pi ISOs
Uses `dd` raw write:
```bash
dd if=ubuntu.iso of=/dev/sda bs=4M conv=fsync status=progress
```
Compressed `.xz` images (RPi) are piped through `xzcat` automatically.

### Windows USB
1. Format USB as NTFS with boot flag (`parted` + `mkfs.ntfs`)
2. Mount ISO via loopback (`mount -o loop`)
3. Copy all files to USB
4. Inject Windows bootloader (`ms-sys`)

---

## Non-Root Users (Shizuku)

If your device isn't rooted, install **Shizuku** from Play Store and run it via ADB:

```bash
adb shell sh /sdcard/Android/data/moe.shizuku.privileged.api/start.sh
```

Then grant Shizuku permission in the app. Some features (like `dd` flashing) still require root.

---

## Adding New OS Entries

In `OSRepository.kt`, add to the relevant list:

```kotlin
OSEntry(
    id = "my_distro",
    name = "My Distro",
    version = "1.0",
    category = OSCategory.LINUX,
    description = "Short description.",
    downloadUrl = "https://example.com/distro.iso",
    fileSize = 2_000_000_000L,
    checksum = "sha256:abcdef...",
    flashMethod = FlashMethod.DD_RAW
)
```

---

## Supported Raspberry Pi Models

| Model | Architecture | Notes |
|---|---|---|
| RPi Zero | armv6 | 32-bit only |
| RPi Zero 2 W | arm64 | |
| RPi 1 | armv6 | 32-bit only |
| RPi 2 | armv7 | |
| RPi 3 | arm64 | |
| RPi 4 | arm64 | Most popular |
| RPi 5 | arm64 | Latest |
| RPi 400 | arm64 | |

---

## License

MIT License. Not affiliated with Microsoft, Canonical, Raspberry Pi Foundation, or any Linux distribution.
