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
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.time.LocalDate
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale

/** The month grid style of the iOS calendar widget. */
class MonthCalendarWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent { Content() }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent { Content() }
    }

    override val previewSizeMode: PreviewSizeMode =
        SizeMode.Responsive(setOf(DpSize(320.dp, 320.dp)))

    @Composable
    private fun Content() {
        val today = LocalDate.now()
        val locale = Locale.getDefault()
        val month = today.month.getDisplayName(DateTextStyle.FULL, locale).uppercase(locale)
        val labels = MonthGrid.weekdayLabels(locale)
        val weeks = MonthGrid.weeks(today, locale)

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .clickable(actionStartActivity<MainActivity>())
                .background(ColorProvider(R.color.calendar_card_background))
                .cornerRadius(22.dp)
                .padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = month,
                style = TextStyle(
                    color = ColorProvider(R.color.calendar_accent),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.height(6.dp))
            Row(modifier = GlanceModifier.fillMaxWidth()) {
                labels.forEach { label ->
                    Box(
                        modifier = GlanceModifier.defaultWeight(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = TextStyle(
                                color = ColorProvider(R.color.calendar_day),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
            Spacer(modifier = GlanceModifier.height(2.dp))
            Column(modifier = GlanceModifier.fillMaxWidth().defaultWeight()) {
                weeks.forEach { week ->
                    Row(
                        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        week.forEach { day -> DayCell(day, GlanceModifier.defaultWeight()) }
                        repeat(7 - week.size) {
                            Box(modifier = GlanceModifier.defaultWeight()) {}
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun DayCell(day: MonthDay, modifier: GlanceModifier) {
        Box(
            modifier = modifier.height(28.dp),
            contentAlignment = Alignment.Center,
        ) {
            val background = if (day.isToday) {
                GlanceModifier
                    .background(ColorProvider(R.color.calendar_accent))
                    .cornerRadius(13.dp)
            } else {
                GlanceModifier
            }
            Box(
                modifier = GlanceModifier.size(26.dp).then(background),
                contentAlignment = Alignment.Center,
            ) {
                val color = when {
                    day.isToday -> ColorProvider(R.color.calendar_today_text)
                    day.isCurrentMonth -> ColorProvider(R.color.calendar_day)
                    else -> ColorProvider(R.color.calendar_month)
                }
                Text(
                    text = day.dayOfMonth.toString(),
                    style = TextStyle(color = color, fontSize = 13.sp),
                )
            }
        }
    }
}
