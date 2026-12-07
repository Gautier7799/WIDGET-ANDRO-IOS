/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.time.LocalDate
import java.util.Locale

/** A small iOS-style calendar widget: weekday in red, big day number, month in gray. */
class CalendarWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent { Content() }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent { Content() }
    }

    override val sizeMode: SizeMode = SizeMode.Responsive(SIZES)

    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(setOf(SMALL))

    @Composable
    private fun Content() {
        val today = LocalDate.now()
        val locale = Locale.getDefault()
        val weekday = CalendarText.weekday(today, locale)
        val month = CalendarText.month(today, locale)
        val wide = LocalSize.current.width >= WIDE_THRESHOLD

        val container = GlanceModifier
            .fillMaxSize()
            .clickable(actionStartActivity<MainActivity>())
            .background(ColorProvider(R.color.calendar_card_background))
            .cornerRadius(22.dp)
            .padding(16.dp)

        if (wide) {
            // 4x2: big day number on the left, weekday / month / year on the right.
            Row(modifier = container, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = today.dayOfMonth.toString(),
                    style = TextStyle(
                        color = ColorProvider(R.color.calendar_day),
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
                Spacer(modifier = GlanceModifier.width(16.dp))
                Column(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = weekday,
                        style = TextStyle(
                            color = ColorProvider(R.color.calendar_accent),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    Text(
                        text = "$month ${today.year}",
                        style = TextStyle(
                            color = ColorProvider(R.color.calendar_month),
                            fontSize = 14.sp,
                        ),
                    )
                }
            }
        } else {
            Column(
                modifier = container,
                verticalAlignment = Alignment.Top,
                horizontalAlignment = Alignment.Start,
            ) {
                Text(
                    text = weekday,
                    style = TextStyle(
                        color = ColorProvider(R.color.calendar_accent),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
                Text(
                    text = today.dayOfMonth.toString(),
                    style = TextStyle(
                        color = ColorProvider(R.color.calendar_day),
                        fontSize = 52.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                )
                Text(
                    text = month,
                    style = TextStyle(
                        color = ColorProvider(R.color.calendar_month),
                        fontSize = 12.sp,
                    ),
                )
            }
        }
    }

    private companion object {
        val SMALL = DpSize(110.dp, 110.dp)
        val WIDE = DpSize(250.dp, 110.dp)
        val SIZES = setOf(SMALL, WIDE)
        val WIDE_THRESHOLD = 200.dp
    }
}
