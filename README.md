# Local Music Player

An offline Android music player built with Kotlin and AndroidX Media3. Browse songs stored on your device, control playback in the app, and keep listening in the background with Android's media controls.

## Screenshots

<table>
  <tr>
    <th>Audio access</th>
    <th>Music library</th>
    <th>Now playing</th>
    <th>Notification controls</th>
  </tr>
  <tr>
    <td><a href="docs/screenshots/permission-screen.jpeg"><img src="docs/screenshots/permission-screen.jpeg" alt="Screen for granting audio access" width="190"></a></td>
    <td><a href="docs/screenshots/no-music-selected.jpeg"><img src="docs/screenshots/no-music-selected.jpeg" alt="Local music library before a track is selected" width="190"></a></td>
    <td><a href="docs/screenshots/music-playing.jpeg"><img src="docs/screenshots/music-playing.jpeg" alt="A track playing with position and playback controls" width="190"></a></td>
    <td><a href="docs/screenshots/notification-playback.jpeg"><img src="docs/screenshots/notification-playback.jpeg" alt="Android media notification with playback controls" width="190"></a></td>
  </tr>
</table>

## Features

- Browse music indexed on the device by Android MediaStore.
- Play and pause, move between tracks, jump forward or back by 10 seconds, or scrub to a specific position.
- Keep listening while the app is in the background and control playback from Android's media notification.
- Display embedded track artwork in the media session, with a fallback image for tracks without artwork.

## Architecture

The app uses a single Android application module. The music library and playback follow separate paths so the playback service can continue running when the activity is in the background.

| Area | Responsibility |
| --- | --- |
| Data | Queries MediaStore, reads track metadata and embedded artwork, and exposes local music through a repository. |
| Domain | Retrieves the library through the local music use case. |
| Presentation | Uses an AndroidX ViewModel, Kotlin coroutines, XML layouts, and RecyclerView to display the library and player state. |
| Playback | Uses Media3 ExoPlayer in a MediaSessionService, with a MediaController connecting the activity to the session. |

## Build and run

**Requirements** include Android Studio with support for Android Gradle Plugin 9.4.1, Android SDK Platform 37, and JDK 25 for the Gradle daemon. The app runs on Android 7.0 (API 24) and later.

1. Clone the repository and open the project root in Android Studio.

   ```sh
   git clone https://github.com/malikawaisabbas7/Music-Player-App.git
   cd Music-Player-App
   ```

2. Sync Gradle, then run the `app` configuration on an emulator or physical device.
3. Add music to the test device and grant audio access in the app. Select a track to start playback.

To build a debug APK and run the JVM unit tests from the project root, use:

| Environment | Command |
| --- | --- |
| Windows PowerShell | `.\gradlew.bat assembleDebug testDebugUnitTest` |
| macOS or Linux | `./gradlew assembleDebug testDebugUnitTest` |

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Audio access

Android 13 and later use the `READ_MEDIA_AUDIO` permission. Android 7.0 through Android 12L use `READ_EXTERNAL_STORAGE`. If the library is empty, check that audio access is enabled and that Android has indexed music files on the device.
