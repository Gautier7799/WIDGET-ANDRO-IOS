/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import android.text.format.DateFormat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.TextStyle
import java.util.Locale

private val IosRed = Color(0xFFFF3B30)
private val IosRedDark = Color(0xFFFF453A)
private val IosGray = Color(0xFF8E8E93)
private val IosGrayDark = Color(0xFF98989F)
private val IosBackground = Color(0xFFF2F2F7)
private val IosBackgroundDark = Color(0xFF000000)
private val IosCard = Color(0xFFFFFFFF)
private val IosCardDark = Color(0xFF1C1C1E)
private val IosBatteryCard = Color(0xFF8E8E93)
private val IosBatteryCardDark = Color(0xFF3A3A3C)
private val IosGreen = Color(0xFF30D158)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val canPinWidget =
            getSystemService(AppWidgetManager::class.java)?.isRequestPinAppWidgetSupported == true
        setContent {
            val darkTheme = isSystemInDarkTheme()
            MaterialTheme(
                colorScheme = if (darkTheme) {
                    darkColorScheme(primary = IosRedDark)
                } else {
                    lightColorScheme(primary = IosRed)
                },
            ) {
                MainScreen(
                    darkTheme = darkTheme,
                    canPinWidget = canPinWidget,
                    onPinSmartStackWidget = { pinWidget(SmartStackWidgetReceiver::class.java) },
                    onPinDateWidget = { pinWidget(CalendarWidgetReceiver::class.java) },
                    onPinMonthWidget = { pinWidget(MonthCalendarWidgetReceiver::class.java) },
                    onPinBatteryWidget = { pinWidget(BatteryWidgetReceiver::class.java) },
                    onPinWeatherWidget = { pinWidget(WeatherWidgetReceiver::class.java) },
                    onPinClockWidget = { pinWidget(ClockWidgetReceiver::class.java) },
                    onPinAnalogClockWidget = { pinWidget(AnalogClockWidgetReceiver::class.java) },
                    onPinCustomWidget = { pinWidget(CustomWidgetReceiver::class.java) },
                    onPinAccessoryWidget = { pinWidget(AccessoryWidgetReceiver::class.java) },
                )
            }
        }
    }

    private fun pinWidget(receiver: Class<*>) {
        val manager = getSystemService(AppWidgetManager::class.java) ?: return
        if (!manager.isRequestPinAppWidgetSupported) return
        val provider = ComponentName(this, receiver)
        runCatching { manager.requestPinAppWidget(provider, null, null) }
    }
}

@Composable
private fun MainScreen(
    darkTheme: Boolean,
    canPinWidget: Boolean,
    onPinSmartStackWidget: () -> Unit,
    onPinDateWidget: () -> Unit,
    onPinMonthWidget: () -> Unit,
    onPinBatteryWidget: () -> Unit,
    onPinWeatherWidget: () -> Unit,
    onPinClockWidget: () -> Unit,
    onPinAnalogClockWidget: () -> Unit,
    onPinCustomWidget: () -> Unit,
    onPinAccessoryWidget: () -> Unit,
) {
    val background = if (darkTheme) IosBackgroundDark else IosBackground
    val cardColor = if (darkTheme) IosCardDark else IosCard
    val primaryText = if (darkTheme) Color.White else Color.Black
    val secondaryText = if (darkTheme) IosGrayDark else IosGray
    val accent = if (darkTheme) IosRedDark else IosRed
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var weatherRefresh by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        if (WeatherRepository.cached(context) == null) {
            WeatherRepository.load(context)
            weatherRefresh++
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(background)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    color = primaryText,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.app_subtitle),
                    color = secondaryText,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                )
                Text(
                    text = stringResource(R.string.app_preview_note),
                    color = secondaryText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }

            SectionTitle(stringResource(R.string.app_smart_stack_title), primaryText)
            Text(
                text = stringResource(R.string.smart_stack_subtitle),
                color = secondaryText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            SmartStackCardPreview(darkTheme = darkTheme)
            if (canPinWidget) {
                IosButton(
                    stringResource(R.string.app_add_smart_stack_widget),
                    accent,
                    onPinSmartStackWidget,
                )
            }

            DateCardPreview(darkTheme = darkTheme)
            if (canPinWidget) {
                IosButton(stringResource(R.string.app_add_widget), accent, onPinDateWidget)
            }

            SectionTitle(stringResource(R.string.app_month_title), primaryText)
            MonthCardPreview(darkTheme = darkTheme)
            if (canPinWidget) {
                IosButton(stringResource(R.string.app_add_month_widget), accent, onPinMonthWidget)
            }

            SectionTitle(stringResource(R.string.app_battery_title), primaryText)
            BatteryCardPreview(darkTheme = darkTheme)
            if (canPinWidget) {
                IosButton(stringResource(R.string.app_add_battery_widget), accent, onPinBatteryWidget)
            }

            SectionTitle(stringResource(R.string.app_weather_title), primaryText)
            WeatherCardPreview(darkTheme = darkTheme, refreshKey = weatherRefresh)
            if (canPinWidget) {
                IosButton(stringResource(R.string.app_add_weather_widget), accent, onPinWeatherWidget)
            }
            WeatherSettings(darkTheme = darkTheme, onSaved = { weatherRefresh++ })

            SectionTitle(stringResource(R.string.app_clock_title), primaryText)
            ClockCardPreview(darkTheme = darkTheme)
            if (canPinWidget) {
                IosButton(stringResource(R.string.app_add_clock_widget), accent, onPinClockWidget)
            }

            SectionTitle(stringResource(R.string.app_analog_clock_title), primaryText)
            AnalogClockCardPreview(darkTheme = darkTheme)
            if (canPinWidget) {
                IosButton(
                    stringResource(R.string.app_add_analog_clock_widget),
                    accent,
                    onPinAnalogClockWidget,
                )
            }

            SectionTitle(stringResource(R.string.app_create_widget_title), primaryText)
            Text(
                text = stringResource(R.string.custom_subtitle),
                color = secondaryText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            if (canPinWidget) {
                IosButton(
                    stringResource(R.string.app_create_widget_button),
                    accent,
                    onPinCustomWidget,
                )
            }
            SectionTitle(stringResource(R.string.app_accessory_title), primaryText)
            Text(
                text = stringResource(R.string.accessory_subtitle),
                color = secondaryText,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
            AccessorySettingsCard(accent, primaryText, secondaryText)
            if (canPinWidget) {
                IosButton(
                    stringResource(R.string.app_add_accessory_widget),
                    accent,
                    onPinAccessoryWidget,
                )
            }
            IosButton(stringResource(R.string.app_refresh_widgets), accent) {
                scope.launch { WidgetRefresher.refreshAll(context) }
            }

            if (!canPinWidget) {
                Text(
                    text = stringResource(R.string.app_pin_unsupported),
                    color = secondaryText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardColor, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.app_how_to),
                    color = primaryText,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = stringResource(R.string.app_steps),
                    color = secondaryText,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                )
            }

            Text(
                text = stringResource(R.string.app_note),
                color = secondaryText,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String, color: Color) {
    Text(
        text = text,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        color = color,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
internal fun IosButton(text: String, color: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(text = text, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun DateCardPreview(darkTheme: Boolean) {
    val today = LocalDate.now()
    val locale = Locale.getDefault()
    val cardColor = if (darkTheme) IosCardDark else IosCard
    val dayColor = if (darkTheme) Color.White else Color.Black
    val accent = if (darkTheme) IosRedDark else IosRed

    Box(
        modifier = Modifier
            .width(160.dp)
            .height(160.dp)
            .background(cardColor, RoundedCornerShape(22.dp))
            .padding(16.dp),
        contentAlignment = Alignment.TopStart,
    ) {
        Column {
            Text(
                text = CalendarText.weekday(today, locale),
                color = accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = today.dayOfMonth.toString(),
                color = dayColor,
                fontSize = 52.sp,
                fontWeight = FontWeight.Medium,
                lineHeight = 56.sp,
            )
            Text(
                text = CalendarText.month(today, locale),
                color = IosGray,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun MonthCardPreview(darkTheme: Boolean) {
    val today = LocalDate.now()
    val locale = Locale.getDefault()
    val cardColor = if (darkTheme) IosCardDark else IosCard
    val primaryText = if (darkTheme) Color.White else Color.Black
    val secondaryText = if (darkTheme) IosGrayDark else IosGray
    val accent = if (darkTheme) IosRedDark else IosRed
    val labels = MonthGrid.weekdayLabels(locale)
    val weeks = MonthGrid.weeks(today, locale)
    val month = today.month.getDisplayName(TextStyle.FULL, locale).uppercase(locale)

    Column(
        modifier = Modifier
            .width(230.dp)
            .height(230.dp)
            .background(cardColor, RoundedCornerShape(22.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start,
    ) {
        Text(
            text = month,
            color = accent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth()) {
            labels.forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    color = primaryText,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
            weeks.forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    week.forEach { day ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(19.dp)
                                    .then(
                                        if (day.isToday) {
                                            Modifier.background(accent, CircleShape)
                                        } else {
                                            Modifier
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = day.dayOfMonth.toString(),
                                    color = when {
                                        day.isToday -> Color.White
                                        day.isCurrentMonth -> primaryText
                                        else -> secondaryText
                                    },
                                    fontSize = 9.sp,
                                )
                            }
                        }
                    }
                    repeat(7 - week.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun BatteryCardPreview(darkTheme: Boolean) {
    val context = LocalContext.current
    val state = remember { BatteryReader.read(context) }
    val cardColor = if (darkTheme) IosBatteryCardDark else IosBatteryCard
    val trackColor = if (darkTheme) Color(0xFF2C2C2E) else Color(0xFF6C6C70)

    Column(
        modifier = Modifier
            .size(160.dp)
            .background(cardColor, RoundedCornerShape(22.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(84.dp)) {
                val stroke = 8.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                )
                drawArc(
                    color = IosGreen,
                    startAngle = -90f,
                    sweepAngle = 360f * state.level / 100f,
                    useCenter = false,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                )
            }
            Text(
                text = "${state.level}%",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.battery_label),
            color = Color.White,
            fontSize = 11.sp,
        )
    }
}

@Composable
private fun WeatherCardPreview(darkTheme: Boolean, refreshKey: Int) {
    val context = LocalContext.current
    val weather = remember(refreshKey) { WeatherRepository.cached(context) }
    val cardColor = if (darkTheme) IosCardDark else IosCard
    val primaryText = if (darkTheme) Color.White else Color.Black
    val secondaryText = if (darkTheme) IosGrayDark else IosGray
    val code = weather?.code ?: 2
    val isDay = weather?.isDay ?: true
    val city = weather?.city ?: "—"
    val temperature = weather?.let { "${it.temperature}°" } ?: "—°"
    val condition = weather?.let {
        context.getString(WeatherCode.labelRes(WeatherCode.kind(it.code)))
    } ?: stringResource(R.string.weather_set_city)

    Row(
        modifier = Modifier
            .width(280.dp)
            .height(140.dp)
            .background(cardColor, RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = city,
                color = secondaryText,
                fontSize = 12.sp,
                maxLines = 1,
            )
            Text(
                text = temperature,
                color = primaryText,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = condition,
                color = secondaryText,
                fontSize = 13.sp,
                maxLines = 1,
            )
        }
        Image(
            painter = painterResource(WeatherCode.iconRes(WeatherCode.kind(code), isDay)),
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            contentScale = ContentScale.Fit,
        )
    }
}

@Composable
private fun AnalogClockCardPreview(darkTheme: Boolean) {
    val bitmap = remember(darkTheme) {
        ClockFace.draw(LocalTime.now(), darkTheme).asImageBitmap()
    }
    val cardColor = if (darkTheme) IosCardDark else IosCard
    Box(
        modifier = Modifier
            .size(160.dp)
            .background(cardColor, RoundedCornerShape(22.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
        )
    }
}

@Composable
private fun SmartStackCardPreview(darkTheme: Boolean) {
    val context = LocalContext.current
    val cardColor = if (darkTheme) IosCardDark else IosCard
    val primaryText = if (darkTheme) Color.White else Color.Black
    val secondaryText = if (darkTheme) IosGrayDark else IosGray
    val activeDot = Color(0xFF8E8E93)
    val inactiveDot = if (darkTheme) Color(0xFF3A3A3C) else Color(0xFFD1D1D6)
    val time = ClockText.time(LocalTime.now(), DateFormat.is24HourFormat(context))
    val date = ClockText.date(LocalDate.now(), Locale.getDefault())

    Column(
        modifier = Modifier
            .width(250.dp)
            .height(110.dp)
            .background(cardColor, RoundedCornerShape(22.dp))
            .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 8.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = time,
                color = primaryText,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = date,
                color = secondaryText,
                fontSize = 12.sp,
                maxLines = 1,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .padding(horizontal = 3.dp)
                        .size(6.dp)
                        .background(if (index == 0) activeDot else inactiveDot, CircleShape),
                )
            }
        }
    }
}

@Composable
private fun ClockCardPreview(darkTheme: Boolean) {
    val context = LocalContext.current
    val cardColor = if (darkTheme) IosCardDark else IosCard
    val primaryText = if (darkTheme) Color.White else Color.Black
    val secondaryText = if (darkTheme) IosGrayDark else IosGray
    val locale = Locale.getDefault()
    val time = ClockText.time(LocalTime.now(), DateFormat.is24HourFormat(context), locale)
    val date = ClockText.date(LocalDate.now(), locale)

    Column(
        modifier = Modifier
            .size(160.dp)
            .background(cardColor, RoundedCornerShape(22.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = time,
            color = primaryText,
            fontSize = 46.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = date,
            color = secondaryText,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}
