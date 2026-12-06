/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidget

import android.content.Context
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.ImageProvider
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Clock and date card styled after the iOS home-screen widgets.
 *
 * The time is rendered by a [android.widget.TextClock] embedded through [AndroidRemoteViews], so
 * the host keeps it in sync every minute. Only the date needs a periodic widget update.
 */
class IosStyleWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent { IosWidgetContent(context) }
    }
}

private val Primary = ColorProvider(day = Color(0xFF000000), night = Color(0xFFFFFFFF))
private val Secondary = ColorProvider(day = Color(0xFF8E8E93), night = Color(0xFF8E8E93))
private val Accent = ColorProvider(day = Color(0xFFFF3B30), night = Color(0xFFFF453A))

@Composable
private fun IosWidgetContent(context: Context) {
    val today = LocalDate.now()
    val locale = Locale.getDefault()
    val day = today.format(DateTimeFormatter.ofPattern("EEEE", locale)).uppercase(locale)
    val date = today.format(DateTimeFormatter.ofPattern("d MMMM", locale))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(ImageProvider(R.drawable.ios_widget_card_background))
            .padding(16.dp),
        verticalAlignment = Alignment.Vertical.Top,
        horizontalAlignment = Alignment.Horizontal.Start,
    ) {
        Text(
            text = day,
            style = TextStyle(color = Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold),
        )
        Text(
            text = date,
            style = TextStyle(color = Primary, fontSize = 22.sp, fontWeight = FontWeight.Bold),
        )

        Spacer(modifier = GlanceModifier.defaultWeight())

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .background(ImageProvider(R.drawable.ios_widget_chip_background))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = context.getString(R.string.ios_widget_now),
                    style = TextStyle(color = Secondary, fontSize = 11.sp),
                )
                AndroidRemoteViews(
                    remoteViews = RemoteViews(context.packageName, R.layout.ios_widget_time),
                )
            }
        }
    }
}
