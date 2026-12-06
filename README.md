# WIDGET-ANDRO-IOS

An Android app that ships an iOS-style calendar widget: a rounded card with the weekday in iOS
red, the day number in a large font, and the month underneath.

| Light | Dark |
| --- | --- |
| White card `#FFFFFF`, black day, gray month, red weekday | Card `#1C1C1E`, white day, gray month, red weekday |

## What the widget does

- Reads the date from `LocalDate` and shows the weekday and month in the device language.
- Follows the system theme through color resources.
- Refreshes at midnight and on time-zone changes, and every 30 minutes as a fallback.
- Uses a fixed 2x2 cell size, matching the original widget design.

The app itself opens a short screen with a preview of the card and the steps to add the widget to
the home screen.

## Requirements

- Android 12 (API 31) or newer
- Android Studio or a JDK 17+ toolchain for building

## Build

```bash
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Install and use

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Then long-press an empty spot on the home screen, tap **Widgets**, choose **iOS Calendar**, and
drag the card where you want it.

## Project layout

```
app/src/main/java/com/example/ioswidgets/
  CalendarWidget.kt          Glance widget content (weekday, day, month)
  CalendarWidgetReceiver.kt  App widget receiver and date/time-zone refresh
  MainActivity.kt            Preview and instructions screen
app/src/main/res/
  layout/calendar_widget_preview.xml  Static preview for the picker and the app screen
  xml/calendar_widget_info.xml        Widget metadata (2x2, 30 minute update)
  values/, values-night/              Colors and themes for light and dark mode
```

The widget is built with [Jetpack Glance](https://developer.android.com/develop/ui/compose/glance).
The package name is `com.example.ioswidgets`; change `namespace` and `applicationId` in
`app/build.gradle.kts` if you plan to publish the app.

## License

MIT. See [LICENSE](LICENSE).
