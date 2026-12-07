/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import android.text.format.DateFormat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

private val ConfigRed = Color(0xFFFF3B30)
private val ConfigRedDark = Color(0xFFFF453A)
private val ConfigCard = Color(0xFFFFFFFF)
private val ConfigCardDark = Color(0xFF1C1C1E)
private val ConfigBackground = Color(0xFFF2F2F7)
private val ConfigBackgroundDark = Color(0xFF000000)
private val ConfigGray = Color(0xFF8E8E93)
private val ConfigGrayDark = Color(0xFF98989F)

class CustomWidgetConfigActivity : ComponentActivity() {
    private var appWidgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setResult(RESULT_CANCELED)
        appWidgetId = intent?.extras
            ?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
            ?: AppWidgetManager.INVALID_APPWIDGET_ID
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish()
            return
        }
        enableEdgeToEdge()
        setContent {
            val darkTheme = isSystemInDarkTheme()
            MaterialTheme(
                colorScheme = if (darkTheme) {
                    darkColorScheme(primary = ConfigRedDark)
                } else {
                    lightColorScheme(primary = ConfigRed)
                },
            ) {
                ConfigScreen(
                    darkTheme = darkTheme,
                    initial = CustomWidgetStore.load(this, appWidgetId),
                    onAdd = { config ->
                        CustomWidgetStore.save(this, appWidgetId, config)
                        setResult(
                            RESULT_OK,
                            Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId),
                        )
                        finish()
                    },
                    onCancel = { finish() },
                )
            }
        }
    }
}

@Composable
private fun ConfigScreen(
    darkTheme: Boolean,
    initial: CustomWidgetConfig,
    onAdd: (CustomWidgetConfig) -> Unit,
    onCancel: () -> Unit,
) {
    var items by remember { mutableStateOf(initial.items) }
    var theme by remember { mutableStateOf(initial.theme) }
    var accent by remember { mutableStateOf(initial.accent) }
    var description by remember { mutableStateOf("") }
    val background = if (darkTheme) ConfigBackgroundDark else ConfigBackground
    val primary = if (darkTheme) Color.White else Color.Black
    val secondary = if (darkTheme) ConfigGrayDark else ConfigGray
    val accentColor = Color(CustomAccent.color(accent, darkTheme))

    fun applyTemplate(template: CustomTemplate) {
        val config = CustomTemplates.config(template)
        items = config.items
        theme = config.theme
        accent = config.accent
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = stringResource(R.string.custom_title),
            color = primary,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.custom_subtitle),
            color = secondary,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.custom_describe)) },
            placeholder = { Text(stringResource(R.string.custom_describe_hint)) },
            minLines = 2,
        )
        IosButton(stringResource(R.string.custom_generate), accentColor) {
            val parsed = CustomWidgetDescription.parse(description)
            items = parsed.items
            theme = parsed.theme
            accent = parsed.accent
        }

        Text(
            text = stringResource(R.string.custom_templates),
            color = primary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TemplateChip(CustomTemplate.DAILY) { applyTemplate(it) }
            TemplateChip(CustomTemplate.FOCUS) { applyTemplate(it) }
            TemplateChip(CustomTemplate.WEATHER) { applyTemplate(it) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TemplateChip(CustomTemplate.FULL) { applyTemplate(it) }
            TemplateChip(CustomTemplate.NIGHT) { applyTemplate(it) }
            TemplateChip(CustomTemplate.MINIMAL) { applyTemplate(it) }
        }

        Text(
            text = stringResource(R.string.custom_preview),
            color = primary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        CustomPreview(items, theme, accent, darkTheme)

        Text(
            text = stringResource(R.string.custom_items),
            color = primary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ItemChip(stringResource(R.string.custom_item_clock), CustomItem.CLOCK in items) {
                items = toggle(items, CustomItem.CLOCK)
            }
            ItemChip(stringResource(R.string.custom_item_date), CustomItem.DATE in items) {
                items = toggle(items, CustomItem.DATE)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ItemChip(stringResource(R.string.custom_item_battery), CustomItem.BATTERY in items) {
                items = toggle(items, CustomItem.BATTERY)
            }
            ItemChip(stringResource(R.string.custom_item_weather), CustomItem.WEATHER in items) {
                items = toggle(items, CustomItem.WEATHER)
            }
        }

        Text(
            text = stringResource(R.string.custom_theme),
            color = primary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ItemChip(
                stringResource(R.string.custom_theme_system),
                theme == CustomTheme.SYSTEM,
            ) { theme = CustomTheme.SYSTEM }
            ItemChip(
                stringResource(R.string.custom_theme_light),
                theme == CustomTheme.LIGHT,
            ) { theme = CustomTheme.LIGHT }
            ItemChip(
                stringResource(R.string.custom_theme_dark),
                theme == CustomTheme.DARK,
            ) { theme = CustomTheme.DARK }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ItemChip(
                stringResource(R.string.custom_theme_glass),
                theme == CustomTheme.GLASS,
            ) { theme = CustomTheme.GLASS }
            ItemChip(
                stringResource(R.string.custom_theme_gradient),
                theme == CustomTheme.GRADIENT,
            ) { theme = CustomTheme.GRADIENT }
        }

        Text(
            text = stringResource(R.string.custom_accent),
            color = primary,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CustomAccent.names.forEach { name ->
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(CustomAccent.color(name, darkTheme)), CircleShape)
                        .then(
                            if (accent == name) {
                                Modifier.border(3.dp, primary, CircleShape)
                            } else {
                                Modifier
                            },
                        )
                        .clickable { accent = name },
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        IosButton(stringResource(R.string.custom_add), accentColor) {
            val finalItems = if (items.isEmpty()) setOf(CustomItem.CLOCK) else items
            onAdd(CustomWidgetConfig(finalItems, theme, accent))
        }
        TextButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
            Text(text = stringResource(R.string.custom_cancel), color = secondary)
        }
    }
}

@Composable
private fun TemplateChip(template: CustomTemplate, onClick: (CustomTemplate) -> Unit) {
    ItemChip(stringResource(templateLabel(template)), selected = false) { onClick(template) }
}

private fun templateLabel(template: CustomTemplate): Int = when (template) {
    CustomTemplate.DAILY -> R.string.custom_template_daily
    CustomTemplate.FOCUS -> R.string.custom_template_focus
    CustomTemplate.WEATHER -> R.string.custom_template_weather
    CustomTemplate.FULL -> R.string.custom_template_full
    CustomTemplate.NIGHT -> R.string.custom_template_night
    CustomTemplate.MINIMAL -> R.string.custom_template_minimal
}

private fun toggle(items: Set<CustomItem>, item: CustomItem): Set<CustomItem> =
    if (item in items) items - item else items + item

@Composable
private fun ItemChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) })
}

@Composable
private fun CustomPreview(
    items: Set<CustomItem>,
    theme: CustomTheme,
    accent: String,
    darkTheme: Boolean,
) {
    val context = LocalContext.current
    val battery = remember { BatteryReader.read(context) }
    val weather = remember { WeatherRepository.cached(context) }
    val dark = when (theme) {
        CustomTheme.SYSTEM -> darkTheme
        CustomTheme.LIGHT -> false
        CustomTheme.DARK -> true
        CustomTheme.GLASS, CustomTheme.GRADIENT -> darkTheme
    }
    val card = if (dark) ConfigCardDark else ConfigCard
    val primary = if (dark) Color.White else Color.Black
    val secondary = if (dark) ConfigGrayDark else ConfigGray
    val accentColor = Color(CustomAccent.color(accent, dark))
    val locale = Locale.getDefault()
    val time = ClockText.time(LocalTime.now(), DateFormat.is24HourFormat(context), locale)
    val date = ClockText.date(LocalDate.now(), locale)

    val shape = RoundedCornerShape(22.dp)
    val backgroundModifier = when (theme) {
        CustomTheme.GLASS -> Modifier
            .background(card.copy(alpha = 0.55f), shape)
            .border(1.dp, primary.copy(alpha = 0.15f), shape)
        CustomTheme.GRADIENT -> Modifier.background(
            Brush.linearGradient(
                if (dark) {
                    listOf(Color(0xFF2C2C2E), Color(0xFF000000))
                } else {
                    listOf(Color.White, Color(0xFFF2F2F7))
                },
            ),
            shape,
        )
        else -> Modifier.background(card, shape)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .then(backgroundModifier)
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        if (CustomItem.CLOCK in items) {
            Text(text = time, color = primary, fontSize = 38.sp, fontWeight = FontWeight.Bold)
        }
        if (CustomItem.DATE in items) {
            Text(text = date, color = accentColor, fontSize = 12.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            if (CustomItem.BATTERY in items) {
                Text(
                    text = "${battery.level}%" +
                        if (battery.charging) {
                            " · ${stringResource(R.string.battery_charging)}"
                        } else {
                            ""
                        },
                    color = secondary,
                    fontSize = 13.sp,
                )
            }
            if (CustomItem.WEATHER in items) {
                val label = weather?.let {
                    "${it.temperature}° " +
                        context.getString(WeatherCode.labelRes(WeatherCode.kind(it.code)))
                } ?: stringResource(R.string.weather_set_city)
                Text(text = label, color = secondary, fontSize = 13.sp)
            }
        }
    }
}
