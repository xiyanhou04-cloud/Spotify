# Spotify Android Music Player

An Android music client written in Kotlin with Jetpack Compose. Browse albums by section on the home screen, open one to see its tracks, and tap a song to play it. A playback bar stays at the bottom as you move between screens, so you can always pause, resume, or seek.

Tap the heart on an album's page to add it to your favorites or remove it. Favorites are stored locally with Room, so the heart keeps its state the next time you open the album. The **Favorite** tab is still a placeholder and does not list saved albums yet.

## Getting started

This repository contains only the Android client. **You need to run a separate data service to browse albums and play songs**, but you don't need a Spotify account or API key. If you don't have a backend, use the [local file server](#mock-the-backend-with-local-files) described below.

1. Open the repository root in Android Studio, and install Android SDK Platform 33 and Build Tools 30.0.3.
2. Set the Gradle JDK to JDK 17, then sync the project with the included Gradle Wrapper (7.5). The project uses [Android Gradle Plugin 7.4.2](https://developer.android.com/build/releases/agp-7-4-0-release-notes).
3. Start the data service on port `8080` of your development machine. Check that `http://127.0.0.1:8080/feed` returns an array of album sections.
4. Start an emulator running Android 6.0 (API 23) or later, select the `app` configuration, and click **Run**.

## Mock the backend with local files

The client calls two endpoints, defined in [NetworkApi.kt](app/src/main/java/com/laioffer/spotify/network/NetworkApi.kt). To serve them from local files, create an empty directory outside the repository with the structure below. `feed` and `1` are UTF-8 JSON files **with no file extension**.

```text
demo/
├── feed
├── playlist/
│   └── 1
├── cover.jpg
└── track.mp3
```

**`GET /feed`** returns the contents of `feed`. Each section contains a list of albums.

```json
[
  {
    "section_title": "Today's Picks",
    "albums": [
      {
        "id": 1,
        "album": "First Album",
        "year": "2024",
        "cover": "http://10.0.2.2:8080/cover.jpg",
        "artists": "Sample Band",
        "description": "Local playback example"
      }
    ]
  }
]
```

**`GET /playlist/{id}`** uses the `id` of the selected album. Tapping the album above requests `/playlist/1`, which is served from `playlist/1`.

```json
{
  "id": 1,
  "songs": [
    {
      "name": "First Song",
      "lyric": "",
      "src": "http://10.0.2.2:8080/track.mp3",
      "length": "03:20"
    }
  ]
}
```

Add your own cover image and audio file as `cover.jpg` and `track.mp3`, and set `length` to the track's actual duration. Then start a server from the `demo` directory with Python 3, and keep the terminal open while you use the app.

```sh
python -m http.server 8080 --bind 127.0.0.1
```

When the app starts, the home screen should show "Today's Picks". Open "First Album" and tap "First Song", and the playback bar should appear at the bottom.

## Network configuration and troubleshooting

- **The home screen is empty.** [NetworkModule.kt](app/src/main/java/com/laioffer/spotify/network/NetworkModule.kt) uses `http://10.0.2.2:8080/` by default. `10.0.2.2` is the address the [Android emulator](https://developer.android.com/studio/run/emulator-networking-address) uses to reach your development machine's loopback interface. To check the connection, open `http://10.0.2.2:8080/feed` in the emulator's browser.
- **Albums and tracks appear, but covers or audio don't load.** Make sure `cover` and `src` are full URLs that the device can reach. Changing `BASE_URL` does not change the media URLs in the responses.
- **You're using a physical device.** Have the service listen on an address the device can reach, and update `BASE_URL`, `cover`, and `src` to match. Use HTTPS where possible. If you need HTTP for local debugging, allow cleartext traffic for that host only in the [network security configuration](app/src/main/res/xml/network_security_config.xml), then rebuild the app.

## Build and test

Run these commands from the repository root, using the same JDK version as the Gradle JDK in Android Studio.

| Task | Windows PowerShell | macOS / Linux |
| --- | --- | --- |
| Build the debug APK | `.\gradlew.bat :app:assembleDebug` | `sh gradlew :app:assembleDebug` |
| Run local unit tests | `.\gradlew.bat :app:testDebugUnitTest` | `sh gradlew :app:testDebugUnitTest` |
| Run instrumented tests | `.\gradlew.bat :app:connectedDebugAndroidTest` | `sh gradlew :app:connectedDebugAndroidTest` |

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

The local unit tests contain only the template example. The [instrumented tests](app/src/androidTest/java/com/laioffer/spotify) cover home screen loading, the track list, favorite status, playback bar controls, and Room operations. They need a running emulator or a connected device.
