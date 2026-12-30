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

- `data/`: loads the texts, and stores bookmarks
- `reminders/`: the bells and festival reminders, and the alarms behind them
- `ui/components/`: the font settings sheet, the listen bar, and the drawings of the temple pages (`TempleArt.kt`)
- `ui/screens/`: one or more screens per file
- `utils/`: saved settings, japa count and history, the parayan plan, and reading the texts aloud (`ReadAloud.kt`)
- `widget/`: the home screen widget
- `worker/`: the notification with the thought of the day

The chapters, aartis and stotras are in `app/src/main/assets/texts`, not in the code. In a chapter,
every entry of `stanzas` is one paragraph on the screen. `ContentTest` checks the numbering and shape
of the verses, and lists the ones that still have to be checked against a printed pothi.

The reading pages are read aloud with the Marathi text-to-speech voice of the phone. `SpokenText.kt`
decides how the verse marks and numbers are spoken; it never changes the texts themselves.

The thought of the day is a verse of the Saramrut. `daily_verses.json` lists chapter and verse numbers only,
so the words always match the chapters. Do not list a verse that `ContentTest` still has to check.

## Festival dates

`app/src/main/assets/festivals.json` has the dates of 2027 and 2028. **Add 2029 before the end of 2028.**
`moon` is the tithi from 1 to 30, for the drawing of the moon. The ekadashis are the Smarta days for India,
taken from published lists ([2027](https://hindutone.com/festivals/ekadashi-2027-list-dates/),
[2028](https://panchangbodh.com/ekadashi-dates-timings/2028)) and compared with the tithi at sunrise in Pune,
calculated from the positions of the sun and the moon. The other festivals follow their tithi:

- प्रकट दिन: चैत्र शुद्ध द्वितीया, at sunrise
- पुण्यतिथी: चैत्र वद्य त्रयोदशी, at sunrise (Saramrut 21.5)
- गुरुपौर्णिमा: आषाढ पौर्णिमा, at sunrise
- दत्त जयंती: मार्गशीर्ष पौर्णिमा, in the evening

The verses and titles on these pages use the font Tiro Devanagari Marathi, under the SIL Open Font License
(`app/src/main/assets/licenses`).

GitHub runs the tests, lint, and a debug and a release build on every pull request (`.github/workflows/checks.yml`).
