/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import java.time.LocalDate
import java.util.Locale

class ClockWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        TimeTicker.ensureRegistered(context)
        val date = ClockText.date(LocalDate.now(), Locale.getDefault())
        val remoteViews = RemoteViews(context.packageName, R.layout.widget_clock).apply {
            setTextViewText(R.id.clock_date, date)
            setOnClickPendingIntent(
                R.id.clock_root,
                PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                ),
            )
        }
        provideContent {
            AndroidRemoteViews(
                remoteViews = remoteViews,
                modifier = GlanceModifier.fillMaxSize(),
            )
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        provideContent {
            Content("9:41", ClockText.date(LocalDate.of(2026, 6, 9), Locale.ENGLISH))
        }
    }

    override val previewSizeMode: PreviewSizeMode =
        SizeMode.Responsive(setOf(DpSize(160.dp, 160.dp)))

    @Composable
    private fun Content(time: String, date: String) {
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(ColorProvider(R.color.calendar_card_background))
                .cornerRadius(22.dp)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = time,
                style = TextStyle(
                    color = ColorProvider(R.color.calendar_day),
                    fontSize = 46.sp,
                    fontWeight = FontWeight.Bold,
                ),
            )
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
                text = date,
                style = TextStyle(
                    color = ColorProvider(R.color.calendar_month),
                    fontSize = 12.sp,
                ),
            )
        }
    }
}
