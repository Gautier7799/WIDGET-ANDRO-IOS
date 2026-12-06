/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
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
                    onPinDateWidget = { pinWidget(CalendarWidgetReceiver::class.java) },
                    onPinMonthWidget = { pinWidget(MonthCalendarWidgetReceiver::class.java) },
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
    onPinDateWidget: () -> Unit,
    onPinMonthWidget: () -> Unit,
) {
    val background = if (darkTheme) IosBackgroundDark else IosBackground
    val cardColor = if (darkTheme) IosCardDark else IosCard
    val primaryText = if (darkTheme) Color.White else Color.Black
    val secondaryText = if (darkTheme) IosGrayDark else IosGray
    val accent = if (darkTheme) IosRedDark else IosRed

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
            }

            DateCardPreview(darkTheme = darkTheme)

            if (canPinWidget) {
                IosButton(
                    text = stringResource(R.string.app_add_widget),
                    color = accent,
                    onClick = onPinDateWidget,
                )
            }

            Text(
                text = stringResource(R.string.app_month_title),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                color = primaryText,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )

            MonthCardPreview(darkTheme = darkTheme)

            if (canPinWidget) {
                IosButton(
                    text = stringResource(R.string.app_add_month_widget),
                    color = accent,
                    onClick = onPinMonthWidget,
                )
            } else {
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
