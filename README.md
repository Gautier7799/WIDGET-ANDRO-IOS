# WIDGET-ANDRO-IOS

A small Android app that ships an iOS-style home-screen widget: a rounded card with the day,
the date, and the current time.

| Light | Dark |
| --- | --- |
| Card `#F2F2F7`, black text, iOS red accent | Card `#1C1C1E`, white text, iOS red accent |

## What the widget does

- Shows the day name and the date in the device language.
- Shows the current time in a `TextClock`, so the host refreshes it every minute without waking
  the app.
- Switches between light and dark colors with the system theme.
- Can be resized on the home screen; the content is laid out for a 2x2 card.

The app itself opens a short screen with a live preview of the card and the steps to add the
widget to the home screen.

## Requirements

- Android 8.0 (API 26) or newer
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

Then long-press an empty spot on the home screen, tap **Widgets**, choose **iOS Style**, and drag
the card where you want it.

## Project layout

```
app/src/main/java/com/example/ioswidget/
  IosStyleWidget.kt          Glance widget content (card, day, date, time)
  IosStyleWidgetReceiver.kt  App widget receiver
  MainActivity.kt            Preview and instructions screen
app/src/main/res/
  layout/ios_widget_time.xml RemoteViews layout with the live TextClock
  layout/ios_widget_preview.xml  Static preview used by the picker and the app screen
  xml/ios_widget_info.xml        Widget metadata (API 26-30)
  xml-v31/ios_widget_info.xml    Widget metadata with preview layout and 2x2 target cells
  values/, values-night/         Colors and themes for light and dark mode
```

The widget is built with [Jetpack Glance](https://developer.android.com/develop/ui/compose/glance).
The package name is `com.example.ioswidget`; change `namespace` and `applicationId` in
`app/build.gradle.kts` if you plan to publish the app.

## License

MIT. See [LICENSE](LICENSE).
