# WIDGET-ANDRO-IOS

An Android app with six iOS-style home-screen widgets:

1. **Date card** (2x2): the weekday in iOS red, the day number in a large font, and the month.
2. **Month calendar** (4x4): the classic iOS month grid with the month name in red, weekday
   letters, and today in a red circle.
3. **Battery** (2x2): a green battery ring with the percentage, plus a charging state.
4. **Weather** (4x2): the current temperature, condition, city and a colored weather icon.
5. **Digital clock** (2x2): a digital clock with the localized date.
6. **Analog clock** (2x2): the classic iOS clock face with hour, minute and red second hands.

All cards use 22dp corners and iOS system colors: `#FF3B30` / `#FF453A` red, `#30D158` green,
`#8E8E93` gray, `#FFFFFF` light card and `#1C1C1E` dark card.

## What the widgets do

- **Date and month**: localized weekday and month names; the week starts on the locale's first day;
  refresh at midnight, on time-zone and language changes, and every 30 minutes.
- **Battery**: reads `ACTION_BATTERY_CHANGED`, shows charging state, and refreshes live while the
  app process is alive plus on power-connected and battery-low broadcasts.
- **Weather**: fetches current conditions from [Open-Meteo](https://open-meteo.com/) (no API key)
  for a city saved in the app, the device's last known location, or an approximate IP-based
  location when nothing is configured. It caches the result for 30 minutes and refreshes every
  30 minutes.
- **Clocks**: the digital clock uses an Android TextClock, so the system keeps the time live
  every minute even when the app process is not running; the analog clock redraws every minute
  while the app process is alive (30-minute fallback).
- All widgets follow the system light/dark theme.

The app opens an iOS-style screen with live previews of every widget, one-tap **Add** buttons
(`requestPinAppWidget`), and a weather location card where you can search for a city or use the
device location. Strings are translated to Arabic and French.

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

Open the app, tap **Add** under a widget, or long-press the home screen, tap **Widgets**, and pick
**iOS Calendar**, **iOS Month Calendar**, **iOS Battery**, **iOS Weather**, **iOS Clock** or
**iOS Clock (Analog)**.

For weather, type a city in the location card and tap **Search**, or tap **Use my location** and
grant the location permission. If you do neither, the widget uses an approximate IP-based location
so it still shows live weather.

## Permissions

- `INTERNET` — weather requests to Open-Meteo.
- `ACCESS_COARSE_LOCATION` — optional, used only when you tap **Use my location**. Without it,
  weather falls back to an approximate IP-based location.

## Project layout

```
app/src/main/java/com/example/ioswidgets/
  CalendarWidget.kt                 Glance date card (2x2)
  MonthCalendarWidget.kt            Glance month grid (4x4)
  MonthGrid.kt                      Month grid model
  BatteryWidget.kt                  Glance battery ring (2x2)
  BatteryMonitor.kt                 Live battery broadcasts
  WeatherWidget.kt                  Glance weather card (4x2)
  WeatherRepository.kt              Open-Meteo client, geocoding and cache
  WeatherCode.kt                    WMO code to icon/label mapping
  ClockWidget.kt                    Glance digital clock (2x2)
  AnalogClockWidget.kt              Glance analog clock (2x2)
  ClockFace.kt                      Canvas-drawn analog clock face
  ClockText.kt                      Locale-aware time and date formatting
  TimeTicker.kt                     Minute-by-minute clock refresh
  *Receiver.kt                      Widget providers
  MainActivity.kt                   iOS-style previews and pin buttons
  WeatherSettings.kt                City search and location card
app/src/test/java/com/example/ioswidgets/
  CalendarTextTest.kt  MonthGridTest.kt  ClockTextTest.kt  WeatherCodeTest.kt
app/src/main/res/
  xml/*_widget_info.xml             Widget metadata and previews
  drawable/ic_weather_*.xml         Weather icons
  drawable[-night]-nodpi/*.png      Picker preview images
  values/, values-night/            Colors and themes
  values-ar/, values-fr/            Arabic and French strings
```

The widgets are built with [Jetpack Glance](https://developer.android.com/develop/ui/compose/glance).
The package name is `com.example.ioswidgets`; change `namespace` and `applicationId` in
`app/build.gradle.kts` if you plan to publish the app.

## License

MIT. See [LICENSE](LICENSE).
