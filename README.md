# WIDGET-ANDRO-IOS

An Android app that ships an iOS-style calendar widget: a rounded card with the weekday in iOS
red, the day number in a large font, and the month underneath.

| Light | Dark |
| --- | --- |
| White card `#FFFFFF`, black day, gray month, red weekday | Card `#1C1C1E`, white day, gray month, red weekday |

## What the widget does

- Reads the date from `LocalDate` and shows the weekday and month in the device language.
- Follows the system theme through color resources.
- Refreshes at midnight, on time-zone changes, and every 30 minutes as a fallback.
- Uses a fixed 2x2 cell size, matching the original widget design.

The app opens a Material 3 screen with a live preview of the card, a one-tap
**Add to home screen** button (`requestPinAppWidget`), and the manual steps as a fallback.
The screen is translated to Arabic and French, and the widget description follows the
device language.

## Requirements

- Android 12 (API 31) or newer
- Android Studio or a JDK 17+ toolchain for building

## Build and test

```bash
./gradlew testDebugUnitTest assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Install and use

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Open the app and tap **Add to home screen**, or long-press an empty spot on the home screen,
tap **Widgets**, choose **iOS Calendar**, and drag the card where you want it.

## Project layout

```
app/src/main/java/com/example/ioswidgets/
  CalendarWidget.kt          Glance widget content (weekday, day, month)
  CalendarWidgetReceiver.kt  App widget receiver and date/time-zone refresh
  CalendarText.kt            Locale-aware weekday and month labels
  MainActivity.kt            Compose preview, pin button and instructions
app/src/test/java/com/example/ioswidgets/
  CalendarTextTest.kt        Locale formatting tests
app/src/main/res/
  layout/calendar_widget_preview.xml  Static preview for the picker
  xml/calendar_widget_info.xml        Widget metadata (2x2, 30 minute update)
  values/, values-night/              Colors and themes for light and dark mode
  values-ar/, values-fr/              Arabic and French strings
```

The widget is built with [Jetpack Glance](https://developer.android.com/develop/ui/compose/glance).
The package name is `com.example.ioswidgets`; change `namespace` and `applicationId` in
`app/build.gradle.kts` if you plan to publish the app.

## License

MIT. See [LICENSE](LICENSE).
