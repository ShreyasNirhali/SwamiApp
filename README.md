# श्री स्वामी समर्थ (SwamiApp)

An offline Android app in Marathi with the Shri Swami Charitra Saramrut, aartis, stotras,
parayan guidance and a japamala counter. Built with Kotlin and Jetpack Compose.

## Build

Open the folder in Android Studio, or use JDK 17+ and the Android SDK from the command line:

```
./gradlew assembleDebug        # APK in app/build/outputs/apk/debug
./gradlew testDebugUnitTest    # tests, no phone or emulator needed
```

Release builds are signed with the key in `KEYSTORE_PATH`, `STORE_PASSWORD` and `KEY_PASSWORD`.

## Where things are

Paths are under `app/src/main/java/com/example`.

- `data/`: the texts and bookmarks
- `ui/screens/`: one or more screens per file
- `utils/`: saved font settings and japa count
- `worker/`: the daily quote notification
