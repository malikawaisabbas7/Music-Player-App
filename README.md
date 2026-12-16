# 📱 Local Music Player

> **A native Kotlin Android application for offline music playback, local audio discovery, and seamless background listening with AndroidX Media3.**

[![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/)
[![Architecture](https://img.shields.io/badge/Architecture-MVVM-2563EB?style=flat-square)](https://developer.android.com/topic/architecture)
[![UI](https://img.shields.io/badge/UI-XML-546E7A?style=flat-square)](https://developer.android.com/develop/ui/views/layout/declaring-layout)
[![Media3](https://img.shields.io/badge/Playback-Media3-FF9800?style=flat-square)](https://developer.android.com/media/media3)

---

## 🎥 Live App Demo

<p align="center">
  <img src="docs/demo.gif"
       alt="Local Music Player Android App Demo"
       width="280"/>
</p>


---

## 📸 Screenshots

<table>
  <tr>
    <th>Audio Access</th>
    <th>Music Library</th>
    <th>Now Playing</th>
    <th>Notification Controls</th>
  </tr>
  <tr>
    <td align="center"><a href="docs/screenshots/permission-screen.jpeg"><img src="docs/screenshots/permission-screen.jpeg" alt="Screen for granting audio access" width="190" /></a></td>
    <td align="center"><a href="docs/screenshots/no-music-selected.jpeg"><img src="docs/screenshots/no-music-selected.jpeg" alt="Local music library before a track is selected" width="190" /></a></td>
    <td align="center"><a href="docs/screenshots/music-playing.jpeg"><img src="docs/screenshots/music-playing.jpeg" alt="A track playing with position and playback controls" width="190" /></a></td>
    <td align="center"><a href="docs/screenshots/notification-playback.jpeg"><img src="docs/screenshots/notification-playback.jpeg" alt="Android media notification with playback controls" width="190" /></a></td>
  </tr>
</table>

---

## 💡 Business Use Case & Problem Solved

- **The Challenge:** Users with locally stored music need a convenient way to browse and play their audio without depending on an internet connection, while retaining playback controls outside the app.
- **The Solution:** A native Android music player that discovers audio through MediaStore and separates playback from the activity using Media3, enabling background listening and system media controls.
- **Potential Applications:** Offline audio players, local media libraries, and audio-focused applications requiring background playback and media session integration.

---

## ✨ Key Features

- **Offline Music Library:** Browse audio files indexed on the device through Android MediaStore.
- **Playback Controls:** Play, pause, and navigate to the next or previous track.
- **Precise Seeking:** Jump forward or backward by 10 seconds or scrub to a specific playback position.
- **Background Playback:** Continue listening while the app is in the background.
- **Notification Controls:** Manage playback through Android's media notification.
- **Track Artwork:** Display embedded artwork in the media session, with a fallback for tracks without artwork.
- **Runtime Audio Permissions:** Request the appropriate audio access permission for the Android version.

---

## 🛠️ Tech Stack & Architecture

| Technology | Purpose |
| --- | --- |
| Kotlin | Native Android application development |
| MVVM + Repository Pattern | Separation of presentation and data responsibilities |
| Use Case | Local music library retrieval |
| XML + RecyclerView | Native user interface and music list |
| AndroidX ViewModel | Presentation state management |
| Kotlin Coroutines | Asynchronous operations |
| Android MediaStore | Local audio discovery and metadata |
| Media3 ExoPlayer | Audio playback engine |
| MediaSessionService + MediaController | Background playback and session control |

The project uses a single Android application module with separate library and playback paths.

| Layer | Responsibility |
| --- | --- |
| Data | Queries MediaStore, reads track metadata and embedded artwork, and exposes local music through a repository. |
| Domain | Retrieves the library through the local music use case. |
| Presentation | Uses ViewModel, coroutines, XML layouts and RecyclerView to display the library and player state. |
| Playback | Hosts ExoPlayer in a MediaSessionService; the activity connects through a MediaController. |

---

## 🚀 How to Run Locally

### Prerequisites

- Android Studio compatible with Android Gradle Plugin 9.4.1
- Android SDK Platform 37
- JDK 25 for the Gradle daemon
- Android 7.0 (API 24) or later

### Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/malikawaisabbas7/Music-Player-App.git
   cd Music-Player-App
   ```

2. Open the project root in Android Studio and sync Gradle.
3. Run the `app` configuration on an emulator or physical Android device.
4. Add music to the test device, grant audio access, and select a track to start playback.

### Build & Unit Tests

| Environment | Command |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat assembleDebug testDebugUnitTest` |
| macOS / Linux | `./gradlew assembleDebug testDebugUnitTest` |

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

### Audio Permissions

| Android version | Permission |
| --- | --- |
| Android 13 and later | `READ_MEDIA_AUDIO` |
| Android 7.0–12L | `READ_EXTERNAL_STORAGE` |

If the library is empty, confirm audio access is enabled and Android has indexed the music files on the device.

---

## 🤝 Need a Custom Android App Built?

I'm **Awais Abbas**, an Android developer helping startups, businesses, and software development agencies build, maintain, and improve native Android applications using Kotlin and modern Android technologies.

Available for freelance projects, feature integrations, bug fixes, and ongoing Android development support.

- 💼 **LinkedIn:** [Awais Abbas](https://linkedin.com/in/awaisabbas7)
- 🌐 **Portfolio:** [View my work](https://portfolio-awais-abbas.vercel.app/)
- 💻 **GitHub:** [malikawaisabbas7](https://github.com/malikawaisabbas7)
