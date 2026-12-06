# WIDGET-ANDRO-IOS

An Android app with two iOS-style calendar widgets:

1. **Date card** (2x2): a rounded card with the weekday in iOS red, the day number in a large
   font, and the month underneath.
2. **Month calendar** (4x4): the classic iOS month grid with the month name in red, weekday
   letters, and today in a red circle.

Both widgets use a white card (`#FFFFFF`) in light mode and `#1C1C1E` in dark mode, 22dp corners,
and iOS system colors (`#FF3B30` / `#FF453A` red, `#8E8E93` gray).

## What the widgets do

- Read the date from `LocalDate` and localize the weekday, month and weekday letters.
- Follow the system light/dark theme through color resources.
- Refresh at midnight, on time-zone changes, on language changes, and every 30 minutes as a
  fallback.
- Start the week on the locale's first day (Monday in Europe, Sunday in the US).
- Keep fixed sizes: 2x2 for the date card, 4x4 for the month calendar.

The app opens an iOS-style screen with live previews of both widgets and one-tap
**Add to home screen** buttons (`requestPinAppWidget`), plus the manual steps as a fallback.
The screen and widget descriptions are translated to Arabic and French.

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

Open the app and tap **Add to home screen** for the date card or **Add month calendar**, or
long-press an empty spot on the home screen, tap **Widgets**, and pick **iOS Calendar** or
**iOS Month Calendar**.

## Project layout

```
app/src/main/java/com/example/ioswidgets/
  CalendarWidget.kt                 Glance date card (weekday, day, month)
  MonthCalendarWidget.kt            Glance month grid
  CalendarText.kt                   Locale-aware weekday and month labels
  MonthGrid.kt                      Month grid model (weeks, leading/trailing days)
  DateRefreshingWidgetReceiver.kt   Shared refresh on date/time-zone/language changes
  CalendarWidgetReceiver.kt         Date card provider
  MonthCalendarWidgetReceiver.kt    Month calendar provider
  MainActivity.kt                   iOS-style previews and pin buttons
app/src/test/java/com/example/ioswidgets/
  CalendarTextTest.kt               Locale formatting tests
  MonthGridTest.kt                  Month grid tests
app/src/main/res/
  layout/calendar_widget_preview.xml          Static date card preview
  xml/calendar_widget_info.xml                Date card metadata (2x2)
  xml/month_calendar_widget_info.xml          Month calendar metadata (4x4)
  drawable-nodpi/month_widget_preview.png     Month calendar picker preview
  values/, values-night/                      Colors and themes
  values-ar/, values-fr/                      Arabic and French strings
```

The widgets are built with [Jetpack Glance](https://developer.android.com/develop/ui/compose/glance).
The package name is `com.example.ioswidgets`; change `namespace` and `applicationId` in
`app/build.gradle.kts` if you plan to publish the app.

## License

MIT. See [LICENSE](LICENSE).
