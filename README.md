<div align="center">

<p align="center">
  <img src=".github/assets/docora_banner.png" alt="Docora logo" width="70%">
</p>

A fast, privacy-friendly offline document viewer and editor for Android, powered by a native Rust engine.

<p align="center">
  <img src="https://img.shields.io/badge/Android-API%2029%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android API 29+">
  <img src="https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/Darkstar085/Docora/main/.github/badges/kotlin.json&style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin version">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Engine-Rust%20%2B%20UniFFI-000000?style=for-the-badge&logo=rust&logoColor=white" alt="Rust + UniFFI">
  <img src="https://img.shields.io/github/v/release/Darkstar085/Docora?style=for-the-badge&label=Latest%20Release&color=FF6F00" alt="Latest Release">
  <img src="https://img.shields.io/endpoint?url=https://raw.githubusercontent.com/Darkstar085/Docora/main/.github/badges/downloads.json&style=for-the-badge&label=APK%20Downloads" alt="APK Downloads">
  <img src="https://img.shields.io/github/license/Darkstar085/Docora?style=for-the-badge&color=E91E63" alt="MIT License">
</p>

</div>

---

## Screenshots

### Home & Library

<p align="center">
  <img src=".github/assets/home.png" width="31%" alt="Docora Home screen">
  <img src=".github/assets/files.png" width="31%" alt="Docora Files list">
  <img src=".github/assets/files_folders.png" width="31%" alt="Docora Folder view">
</p>

### Settings & About

<p align="center">
  <img src=".github/assets/settings.png" width="31%" alt="Docora Settings">
  <img src=".github/assets/about.png" width="31%" alt="Docora About screen">
</p>

---

## Features

### Document Library & Storage
- Open documents directly from the system picker or scan device storage automatically with all-files access
- Browse documents in **List**, **Grid**, or **Folder** view with collapsible folder sections
- Sort by name, date modified, size, or file type, and filter by category (PDF, Word, Spreadsheets, Presentations, Text)
- Rename, delete, share, and inspect document details, plus a grouped **Recent** history tab

### PDF Viewer & Editor
- High-speed native PDF rendering powered by `pdfcraft` (Rust)
- Text selection, search across pages, bookmarks/outline, page thumbnails, and reading mode
- Highlight, draw, comment, sign, rotate, duplicate, insert blank pages, reorder, crop, and export

### Word & Text
- View and edit `.docx`, `.doc`, `.odt`, `.rtf`, `.txt`, and `.md` documents powered by `wordcraft` (Rust)
- Rich formatting controls, undo/redo, find & replace, tables, footnotes/endnotes, headers/footers, and Read Aloud (TTS)

### Spreadsheets & Presentations
- View and edit `.xlsx`, `.xls`, `.xlsm`, `.xlsb`, `.ods`, `.csv`, and `.tsv` sheets powered by `gridcraft` (Rust)
- Formula bar, cell formatting, merge/wrap, find, and fit-to-page PDF export
- Slide viewer for `.pptx` decks with speaker notes, thumbnails, Read Aloud, and PDF export

### Android Integration
- In-app GitHub Releases updater with APK download progress and verified package installation
- Zero cloud backup or device-transfer retention (`allowBackup="false"`, `dataExtractionRules`) so uninstalling removes all app data

---

## Download

Get the latest available version from [**GitHub Releases**](https://github.com/Darkstar085/Docora/releases/latest).

For a development build, clone the repository and build the debug APK locally using the instructions below.

---

## Tech Stack

| Area               | Technology                        |
|--------------------|-----------------------------------|
| Language           | Kotlin 2.3.21 + Rust 1.99.0       |
| UI                 | Jetpack Compose + Material 3      |
| Native Bridge      | UniFFI 0.32.2 + `cargo-ndk`       |
| Document Engines   | `pdfcraft`, `wordcraft`, `gridcraft` |
| Animations         | Lottie Compose 6.7.1              |
| Build              | Gradle 9.9.3 + AGP 9.2.1          |
| Java               | Java 17                           |
| Minimum Android    | Android 10 / API 29               |
| Compile / Target   | Android API 37 / 36               |
| Supported ABI      | `arm64-v8a`                       |

---

## Project Structure

```text
.
├── .github/
│   ├── assets/                         # README screenshots and banner
│   ├── badges/                         # Download and Kotlin badge data
│   ├── scripts/                        # Build, release, badge, and cleanup helpers
│   └── workflows/                      # Debug build, release, badge, and cleanup workflows
├── app/
│   ├── build.gradle.kts                # Android config, Rust NDK build, signing, dependencies
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── kotlin/com/sipun/docora/
│       │   ├── MainActivity.kt
│       │   ├── data/                   # Repository, scanning, and GitHub app updater
│       │   ├── model/                  # Document models and sorting/filtering
│       │   └── ui/
│       │       ├── components/         # Shared UI components, navigation, update dialogs
│       │       ├── screens/            # Home, Files, Recent, Settings/About, viewers
│       │       └── theme/              # Colors, typography, shapes
│       └── res/                        # Drawables, raw Lottie assets, XML configs
├── engine/
│   ├── Cargo.toml                      # Rust cdylib wrapping pdfcraft, wordcraft, gridcraft
│   ├── bindgen/                        # UniFFI Kotlin bindings generator
│   └── src/lib.rs
├── gradle/
│   ├── libs.versions.toml              # Centralized dependency versions
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
├── rust-toolchain.toml
├── README.md
└── LICENSE
```

---

## Build from Source

Prerequisites:
- JDK 17 & Android SDK + NDK `30.0.16138531`
- Rust `1.99.0` with `aarch64-linux-android` target and `cargo-ndk`

Clone the repository:

```bash
git clone https://github.com/Darkstar085/Docora.git
cd Docora
```

For a debug build:

```bash
./gradlew assembleDebug
```

The release build is minified and resource-shrunk. Release signing is configured through `keystore.properties` or environment variables:

```text
ANDROID_KEYSTORE_FILE
ANDROID_KEYSTORE_PASSWORD
ANDROID_KEY_ALIAS
ANDROID_KEY_PASSWORD
```

After configuring the signing credentials, build the release APK with:

```bash
./gradlew assembleRelease
```

---

## Privacy & Network

Docora is **offline-first**: all document rendering, editing, and storage scanning happen locally on your device.

Network access is used only for checking and downloading app updates from GitHub Releases (or opening external links you tap in **About**).

---

## Credits & Open-Source Licenses

Docora is built with the following open-source libraries and projects:

| Library | Purpose | License |
|---------|---------|---------|
| [pdfcraft-android](https://github.com/bearcraft-studios/pdfcraft-android) | Native Rust PDF rendering & editing | [Apache-2.0](https://github.com/bearcraft-studios/pdfcraft-android/blob/main/LICENSE) |
| [wordcraft-android](https://github.com/bearcraft-studios/wordcraft-android) | Native Rust Word/document engine | [Apache-2.0](https://github.com/bearcraft-studios/wordcraft-android/blob/main/LICENSE) |
| [gridcraft-android](https://github.com/bearcraft-studios/gridcraft-android) | Native Rust spreadsheet engine | [Apache-2.0](https://github.com/bearcraft-studios/gridcraft-android/blob/main/LICENSE) |
| [UniFFI](https://github.com/mozilla/uniffi-rs) | Rust-to-Kotlin FFI bindings | [MPL-2.0](https://github.com/mozilla/uniffi-rs/blob/main/LICENSE) |
| [cargo-ndk](https://github.com/bbqsrc/cargo-ndk) | Cargo Android NDK cross-compiler | [MIT / Apache-2.0](https://github.com/bbqsrc/cargo-ndk/blob/main/LICENSE-MIT) |
| [serde_json](https://github.com/serde-rs/json) | Rust JSON serialization | [MIT / Apache-2.0](https://github.com/serde-rs/json/blob/master/LICENSE-MIT) |
| [thiserror](https://github.com/dtolnay/thiserror) | Rust error derive macros | [MIT / Apache-2.0](https://github.com/dtolnay/thiserror/blob/master/LICENSE-MIT) |
| [Jetpack Compose & AndroidX](https://github.com/androidx/androidx) | Android UI, Material 3, lifecycle, core-ktx | [Apache-2.0](https://github.com/androidx/androidx/blob/androidx-main/LICENSE.txt) |
| [Kotlinx Coroutines](https://github.com/Kotlin/kotlinx.coroutines) | Asynchronous concurrency | [Apache-2.0](https://github.com/Kotlin/kotlinx.coroutines/blob/master/LICENSE.txt) |
| [Lottie Android](https://github.com/airbnb/lottie-android) | Vector animations in Compose | [Apache-2.0](https://github.com/airbnb/lottie-android/blob/master/LICENSE) |
| [JNA](https://github.com/java-native-access/jna) | Native library access for UniFFI | [LGPL-2.1 / Apache-2.0](https://github.com/java-native-access/jna/blob/master/LICENSE) |

---

## License

Docora is released under the **MIT License**.

See [LICENSE](LICENSE) for the full license text.

---

<div align="center">

**Docora — Your documents, in one place.**

Made with ❤️ by Sipun

</div>
