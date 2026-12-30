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
- `reminders/`: the bells, the 7 AM notification with what is today, the festival reminders, and the alarms behind them
- `ui/components/`: the font settings sheet, the listen bar, and the drawings of the temple pages (`TempleArt.kt`)
- `ui/screens/`: one or more screens per file
- `utils/`: saved settings, japa count and history, the parayan plan, and reading the texts aloud (`ReadAloud.kt`)
- `widget/`: the home screen widget

The chapters, aartis and stotras are in `app/src/main/assets/texts`, not in the code. In a chapter,
every entry of `stanzas` is one paragraph on the screen. `ContentTest` checks the numbering and shape
of the verses, and lists the ones that still have to be checked against a printed pothi.

The reading pages are read aloud with the Marathi text-to-speech voice of the phone. `SpokenText.kt`
decides how the verse marks and numbers are spoken; it never changes the texts themselves.

## Suvichar

The suvichar changes every five minutes with the clock (`DailyThought.kt`). It comes from two sources by turns:

- Verses of the Saramrut. `daily_verses.json` lists chapter and verse numbers only, so the words always match
  the chapters. Do not list a verse that `ContentTest` still has to check.
- All 205 मनाचे श्लोक of Samarth Ramdas, in `manache_shlok.json`. They were compared in two copies on Marathi
  Wikisource; where these differ, the line that fits the metre was taken, and clear misprints were corrected.
  No printed book was at hand.

## Information about Swami

`mahiti.json` holds the page स्वामींविषयी माहिती. The life and the disciples follow the Saramrut; what is only told or
believed is worded that way, and the birth of Swami is given as unknown. `ContentTest` compares the sayings with the
chapters they come from. Do not add a saying without its book.

## Dinvishesh

`app/src/main/assets/dinvishesh.json` has a text for a day as `MM-dd`. A day without one shows no dinvishesh.
Every date was found on the day page of Marathi Wikipedia and on the page of the person or event, or on another
site. January and February are there; **the other months are still to be written**.

## Panchang and festival dates

`app/src/main/assets/panchang.json` is written by `tools/panchang.py`: the tithi of every day at sunrise in Pune,
full and new moons with their times, and each sankashti with the moonrise in 36 towns. Compared with published
panchangs, the moonrise agrees within a minute or so and the tithis within about three minutes.

`app/src/main/assets/festivals.json` has the festivals and ekadashis of 2027 and 2028. **Add 2029 to both files
before the end of 2028.** `kind` is `festival` for the festivals of Swami and Datta, `san` for the others and
`ekadashi`. `moon` is the tithi from 1 to 30, for the drawing of the moon. The ekadashis are the Smarta days for
India, taken from published lists ([2027](https://hindutone.com/festivals/ekadashi-2027-list-dates/),
[2028](https://panchangbodh.com/ekadashi-dates-timings/2028)) and compared with the tithi at sunrise in Pune.
The others follow the tithi at the part of the day that belongs to them:

| Part of the day | Festivals |
| --- | --- |
| before sunrise | रथसप्तमी, नरक चतुर्दशी |
| sunrise | प्रकट दिन (चैत्र शुद्ध द्वितीया), पुण्यतिथी (चैत्र वद्य त्रयोदशी, Saramrut 21.5), गुरुपौर्णिमा, गुढीपाडवा, हनुमान जयंती, नागपंचमी, हरतालिका, अनंत चतुर्दशी, घटस्थापना, दिवाळी पाडवा, रंगपंचमी, चंपाषष्ठी |
| forenoon | वसंत पंचमी, अक्षय्य तृतीया |
| midday | गणेश जयंती, राम नवमी, गणेश चतुर्थी, ऋषिपंचमी |
| afternoon | रक्षाबंधन, पोळा, दसरा, भाऊबीज |
| evening | दत्त जयंती, होळी, वटपौर्णिमा, वसुबारस, धनत्रयोदशी, लक्ष्मीपूजन, तुळशी विवाह |
| midnight | महाशिवरात्री, गोकुळाष्टमी, कोजागरी |

गौरी follow the nakshatras अनुराधा, ज्येष्ठा and मूळ, and मकरसंक्रांत the sun. The dates were compared with published
lists for India. For these no such list was found, so they are calculated only: प्रकट दिन, पुण्यतिथी, गणेश जयंती,
रंगपंचमी, गौरी, वसुबारस and चंपाषष्ठी in both years, and रथसप्तमी, वटपौर्णिमा and पोळा of 2028.

The verses and titles on these pages use the font Tiro Devanagari Marathi, under the SIL Open Font License
(`app/src/main/assets/licenses`).

GitHub runs the tests, lint, and a debug and a release build on every pull request (`.github/workflows/checks.yml`).
