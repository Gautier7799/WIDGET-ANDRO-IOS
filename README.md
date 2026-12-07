# WIDGET-ANDRO-IOS

An Android app with eight iOS-style widgets, including a Create My Widget builder:

1. **Date card** (2x2): the weekday in iOS red, the day number in a large font, and the month.
2. **Month calendar** (4x4): the classic iOS month grid with the month name in red, weekday
   letters, and today in a red circle.
3. **Battery** (2x2): a green battery ring with the percentage, plus a charging state.
4. **Weather** (4x2): the current temperature, condition, city and a colored weather icon.
5. **Digital clock** (2x2): a digital clock with the localized date.
6. **Analog clock** (2x2): the classic iOS clock face with hour, minute and red second hands.
7. **Create My Widget** (4x2): describe a widget or pick clock, date, battery and weather, choose a
   light/dark/glass/gradient style and an accent color, use a template (Daily, Focus, Weather, Full,
   Night, Minimal), preview it, and add it to the home or lock screen.
8. **Smart accessory** (2x2): the battery of a Bluetooth headset or watch, read from the standard
   Bluetooth LE Battery Service. The device does not have to be paired with Android first: the app
   scans for nearby accessories and pairs on demand.
9. **Smart Stack** (4x2): one card that rotates between the clock, weather, battery and calendar.
   It follows the context (battery while charging, weather in the morning, calendar in the evening)
   and switches page when tapped, with page dots like an iOS stack.

All cards use 22dp corners and iOS system colors: `#FF3B30` / `#FF453A` red, `#30D158` green,
`#8E8E93` gray, `#FFFFFF` light card and `#1C1C1E` dark card.

## What the widgets do

Weather and smart-accessory widgets have an in-widget refresh button, and all data widgets ask the
launcher to update every 30 minutes (the Android equivalent of a WidgetKit timeline).

- **Date and month**: localized weekday and month names; the week starts on the locale's first day;
  refresh at midnight, on time-zone and language changes, and every 30 minutes.
- **Battery**: reads `BatteryManager` directly (with a sticky `ACTION_BATTERY_CHANGED` fallback),
  shows the real percentage and charging state, and refreshes live while the app process is alive
  plus on power-connected and battery-low broadcasts.
- **Weather**: fetches current conditions from [Open-Meteo](https://open-meteo.com/) (no API key)
  for a city saved in the app, the device's current/last location, or an approximate IP-based
  location when nothing is configured. The picker has an offline list of Algerian, Arab and world
  cities with Arabic/French aliases, an online geocoding search, and a GPS button. The IP lookup
  tries ipapi.co, ipinfo.io and ipwho.is, then falls back to the device time zone's city. It caches
  the result for 30 minutes and refreshes every 30 minutes.
- **Smart accessory**: lists your bonded Bluetooth devices and can scan for nearby ones, reads the
  standard Battery Service (0x180F / 0x2A19) over GATT, and caches the result for 10 minutes. It
  needs `BLUETOOTH_CONNECT` and, for scanning, `BLUETOOTH_SCAN`; accessories that do not expose that
  service show "Battery unavailable". Scanned devices keep their BLE address type, so random-address
  headphones connect correctly, and their advertised name is used when Android has not cached one.
  When the accessory answers with an authentication error, **Test battery** (or **Add accessory
  widget**) starts the system pairing flow and reads the level again; the widget itself never opens a
  pairing dialog in the background. Levels that the Bluetooth stack itself reports (HFP battery
  indicators, used by most TWS earbuds) are cached and preferred, so headphones without a GATT
  Battery Service still show a percentage. The app screen also has a device picker so you can verify
  the read before adding the widget; the widget falls back to the device selected there.
  You can also pick a custom PNG (for example a generated Mibro product render) with **Choose widget
  image**; it is copied into the app and shown inside the widget. **Test battery** reports the exact
  failure (permission, Bluetooth off, connect, missing Battery Service, timeout, read error, pairing
  required or pairing failed).
- **Smart Stack**: a single 4x2 RemoteViews card with four pages. The page follows the time of day
  and charging state (see `SmartStackLogic`), a tap advances to the next page and remembers that
  choice for three hours, and the page dots show where you are. Weather is skipped while no city is
  configured, and the card falls back to the clock. It is refreshed by the same 15-minute worker and
  by time, locale, time-zone and power broadcasts.
- **Clocks**: the digital clock uses an Android TextClock, so the system keeps the time live
  every minute even when the app process is not running; the analog clock redraws every minute
  while the app process is alive (30-minute fallback).
- All widgets follow the system light/dark theme and are declared for both the home screen and the
  lock screen (`home_screen|keyguard`), so Android 17 can show them on the lock screen page.
- Tap any widget to open the app. The app's **Refresh all widgets** button forces an immediate update
  of every widget, which is handy after installing a new build.

The app opens an iOS-style screen with live previews of every widget, one-tap **Add** buttons
(`requestPinAppWidget`), and a weather location card where you can search for a city or use the
device location. Strings are translated to Arabic and French.

### Create My Widget

Android 17's **Create My Widget** uses generative AI. This app ships an offline equivalent: open
**Create my widget**, type a description such as “ساعة وبطارية داكنة” or “weather and clock in
blue”, and the parser picks the items, theme and accent. You can also toggle the items and colors
manually, watch the live preview, and add the widget. Each custom widget stores its own
configuration, so several custom widgets can coexist.

## Reliability and release

- A `WorkManager` periodic job (`WidgetUpdateWorker`, every 15 minutes) refreshes all widgets even
  after the system kills the app process. It does nothing when no widget is placed.
- Release builds use R8 shrinking. To sign them, create a git-ignored `keystore.properties` with
  `storeFile`, `storePassword`, `keyAlias` and `keyPassword`, then run `./gradlew assembleRelease`.
- The date and battery widgets are resizable (2x2 up to 4x2/4x4) and switch to a wide layout when
  stretched. The battery ring turns orange at 20% and red at 10%, like iOS.
- Backup is disabled because widget IDs are not restored on a new device.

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
  CustomWidget.kt                   Configurable RemoteViews widget
  CustomWidgetConfig.kt             Config model, storage and description parser
  CustomWidgetConfigActivity.kt     Create My Widget builder
  CustomWidgetReceiver.kt           Custom widget provider
  AccessoryBattery.kt               Bluetooth LE Battery Service reader, scanner and cache
  AccessoryGatt.kt                  Pure GATT status and device-name helpers
  AccessoryWidget.kt                Glance accessory battery widget (2x2)
  SmartStackWidget.kt               Smart Stack card, page store and RemoteViews builder
  SmartStackLogic.kt                Pure page order and contextual rotation rules
  SmartStackWidgetReceiver.kt       Smart Stack provider and tap-to-advance receiver
  AccessoryWidgetConfigActivity.kt  Device picker and nearby scan
  AccessoryWidgetReceiver.kt        Accessory widget provider
  TimeTicker.kt                     Minute-by-minute clock refresh
  *Receiver.kt                      Widget providers
  MainActivity.kt                   iOS-style previews and pin buttons
  WeatherSettings.kt                City search and location card
app/src/test/java/com/example/ioswidgets/
  CalendarTextTest.kt  MonthGridTest.kt  ClockTextTest.kt  WeatherCodeTest.kt
  CustomWidgetDescriptionTest.kt
  AccessoryBatteryReaderTest.kt  AccessoryGattTest.kt  SmartStackLogicTest.kt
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
