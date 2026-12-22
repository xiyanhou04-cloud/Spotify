# Spotify Android 音乐播放器

这是一个用 Kotlin 和 Jetpack Compose 编写的 Android 音乐客户端。你可以在首页按分区浏览专辑，点开专辑查看曲目，再点选歌曲开始播放。切换页面后，仍可通过底部播放栏暂停、继续播放或拖动进度条。

点击专辑封面上的心形按钮可以收藏或取消收藏。Room 会在本地保存收藏状态，重新打开同一张专辑即可查看。底部的 **Favorite** 标签页目前仍是占位页，尚未展示收藏列表。

## 快速开始

仓库只包含 Android 客户端。**浏览专辑和播放歌曲需要单独提供数据服务**，无需 Spotify 账号或 API 密钥。没有现成后端时，可以使用下方的本地示例。

1. 用 Android Studio 打开仓库根目录，安装 Android SDK Platform 33 和 Build Tools 30.0.3。
2. 将 Gradle JDK 选为 JDK 17，使用仓库自带的 Gradle Wrapper 7.5 同步项目。项目使用 [Android Gradle Plugin 7.4.2](https://developer.android.com/build/releases/agp-7-4-0-release-notes)。
3. 在开发机的 `8080` 端口启动数据服务，确认访问 `http://127.0.0.1:8080/feed` 能获得专辑分区数组。
4. 启动 Android 6.0（API 23）或更高版本的模拟器，选择 `app` 并点击 **Run**。

## 用本地文件模拟后端

客户端通过 [NetworkApi.kt](app/src/main/java/com/laioffer/spotify/network/NetworkApi.kt) 请求两个接口。准备一个独立的空目录，按下面的结构保存文件。`feed` 和 `1` 都是 UTF-8 编码的 JSON 文件，**文件名不带扩展名**。

```text
demo/
├── feed
├── playlist/
│   └── 1
├── cover.jpg
└── track.mp3
```

**`GET /feed`** 读取 `feed`。每个分区包含一组专辑。

```json
[
  {
    "section_title": "今日推荐",
    "albums": [
      {
        "id": 1,
        "album": "第一张专辑",
        "year": "2024",
        "cover": "http://10.0.2.2:8080/cover.jpg",
        "artists": "示例乐队",
        "description": "本地播放示例"
      }
    ]
  }
]
```

**`GET /playlist/{id}`** 使用所选专辑的 `id`。点击上面的专辑时，客户端请求 `/playlist/1`，对应文件 `playlist/1`。

```json
{
  "id": 1,
  "songs": [
    {
      "name": "第一首歌",
      "lyric": "",
      "src": "http://10.0.2.2:8080/track.mp3",
      "length": "03:20"
    }
  ]
}
```

将自己的封面和音频分别保存为 `cover.jpg` 和 `track.mp3`，按实际时长填写 `length`。在 `demo` 目录中用 Python 3 启动服务，并在运行应用期间保持终端打开。

```sh
python -m http.server 8080 --bind 127.0.0.1
```

应用启动后，首页应显示“今日推荐”。点开“第一张专辑”，再点“第一首歌”，底部应出现播放栏。

## 网络配置与排查

- **首页为空**　[NetworkModule.kt](app/src/main/java/com/laioffer/spotify/network/NetworkModule.kt) 默认使用 `http://10.0.2.2:8080/`。[Android 模拟器](https://developer.android.com/studio/run/emulator-networking-address)通过 `10.0.2.2` 访问开发机的回环地址。可在模拟器浏览器中打开 `http://10.0.2.2:8080/feed` 检查连通性。
- **列表正常但封面或音频无法加载**　检查 `cover` 和 `src` 是否为设备可访问的完整 URL。只修改 `BASE_URL` 不会更新响应中的媒体地址。
- **使用真机**　让服务监听真机可访问的地址，并同步更新 `BASE_URL`、`cover` 和 `src`。优先使用 HTTPS。若本地调试需要 HTTP，请在 [网络安全配置](app/src/main/res/xml/network_security_config.xml) 中仅为对应主机放行明文流量，修改后重新构建。

## 构建与测试

在仓库根目录执行以下命令。命令行使用的 JDK 应与 Android Studio 的 Gradle JDK 一致。

| 任务 | Windows PowerShell | macOS / Linux |
| --- | --- | --- |
| 构建调试 APK | `.\gradlew.bat :app:assembleDebug` | `sh gradlew :app:assembleDebug` |
| 运行本地单元测试 | `.\gradlew.bat :app:testDebugUnitTest` | `sh gradlew :app:testDebugUnitTest` |
| 运行设备测试 | `.\gradlew.bat :app:connectedDebugAndroidTest` | `sh gradlew :app:connectedDebugAndroidTest` |

调试包输出到 `app/build/outputs/apk/debug/app-debug.apk`。本地单元测试目前只有示例用例。[设备测试](app/src/androidTest/java/com/laioffer/spotify)覆盖首页加载、曲目列表、收藏状态、播放栏交互和 Room 数据操作，运行前需启动模拟器或连接真机。
