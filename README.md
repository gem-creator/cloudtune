# CloudTune

Free music streaming Android app with a sleek, smooth interface inspired by Airbeats / iTunes-style players.  
Built with Kotlin + Android XML UI, powered by the **JioSaavn API** (open, free), and built automatically via **GitHub Actions**.

## Features
- 🎵 Stream music for free (JioSaavn search + playback via ExoPlayer/Media3)
- ⬇️ Download songs for offline playback
- 🎨 Dark, sleek UI with gradient backgrounds, card layouts, and smooth navigation
- 🔍 Search songs, artists, and albums
- ▶️ Now-playing bar (always visible) + full-screen player with playback controls
- 📥 Downloads library for offline listening
- 🔔 Foreground service for background playback
- 📱 Compatible with **Android 7.0 (API 24, Nougat)** and up

## Tech stack
- **Language:** Kotlin
- **UI:** Android XML (ConstraintLayout, Material Components, ViewBinding)
- **Networking:** Retrofit + Gson + OkHttp
- **Images:** Coil
- **Playback:** AndroidX Media3 / ExoPlayer
- **Local storage:** DataStore Preferences + internal music directory
- **Build:** Gradle + GitHub Actions

## Project structure
```
CloudTune/
├── app/
│   ├── src/main/
│   │   ├── java/com/cloudtune/app/
│   │   │   ├── model/Song.kt
│   │   │   ├── network/          # JioSaavn API (Retrofit), repository
│   │   │   ├── player/           # PlayerManager, MediaPlaybackService, DownloadManager
│   │   │   ├── ui/               # Activities, fragments, adapters
│   │   │   └── utils/            # Application, DataStore helpers
│   │   ├── res/                  # layouts, drawables, values, menus
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── .github/workflows/build.yml   # CI: builds debug APK on push
└── README.md
```

## Device compatibility
`minSdk 24` (Android 7.0 Nougat). Tested target: Android 7.

## Build

### GitHub Actions (recommended)
Push to `main`/`master` or run the workflow manually. The debug APK is produced as a workflow artifact:

- Workflow: `.github/workflows/build.yml`
- Artifact: `CloudTune-debug-apk` → `app/build/outputs/apk/debug/app-debug.apk`

### Locally
Requires the Android SDK (API 34) and Gradle:

```bash
./gradlew assembleDebug
```

## Music source
Songs and stream URLs come from the public **JioSaavn API** (`https://www.jiosaavn.com/api.php?__call=search.getResults`).  
Playback uses the track's `media_preview_url` (direct streamable URL) via ExoPlayer; downloads are saved to `Android/data/com.cloudtune.app/files/Music/CloudTune`.

## License
MIT
