/*
 * Copyright 2026, GAIDI AMJED
 *
 * Licensed under the MIT License. See the LICENSE file for details.
 */

package com.example.ioswidgets

import android.content.Context

enum class CustomItem { CLOCK, DATE, BATTERY, WEATHER }

enum class CustomTheme { SYSTEM, LIGHT, DARK, GLASS, GRADIENT }

enum class CustomTemplate { DAILY, FOCUS, WEATHER, FULL, NIGHT, MINIMAL }

object CustomTemplates {
    fun config(template: CustomTemplate): CustomWidgetConfig = when (template) {
        CustomTemplate.DAILY -> CustomWidgetConfig(
            setOf(CustomItem.CLOCK, CustomItem.DATE),
            CustomTheme.SYSTEM,
            "red",
        )
        CustomTemplate.FOCUS -> CustomWidgetConfig(
            setOf(CustomItem.CLOCK, CustomItem.BATTERY),
            CustomTheme.GLASS,
            "blue",
        )
        CustomTemplate.WEATHER -> CustomWidgetConfig(
            setOf(CustomItem.CLOCK, CustomItem.WEATHER),
            CustomTheme.GRADIENT,
            "blue",
        )
        CustomTemplate.FULL -> CustomWidgetConfig(
            setOf(CustomItem.CLOCK, CustomItem.DATE, CustomItem.BATTERY, CustomItem.WEATHER),
            CustomTheme.GLASS,
            "red",
        )
        CustomTemplate.NIGHT -> CustomWidgetConfig(
            setOf(CustomItem.CLOCK, CustomItem.DATE),
            CustomTheme.DARK,
            "purple",
        )
        CustomTemplate.MINIMAL -> CustomWidgetConfig(
            setOf(CustomItem.CLOCK),
            CustomTheme.LIGHT,
            "red",
        )
    }
}

data class CustomWidgetConfig(
    val items: Set<CustomItem> = setOf(CustomItem.CLOCK, CustomItem.DATE),
    val theme: CustomTheme = CustomTheme.SYSTEM,
    val accent: String = "red",
)

object CustomWidgetStore {
    private const val PREFS = "custom_widgets"

    fun load(context: Context, appWidgetId: Int): CustomWidgetConfig {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val items = prefs.getString("items_$appWidgetId", null)
            ?.split(',')
            ?.mapNotNull { name -> runCatching { CustomItem.valueOf(name) }.getOrNull() }
            ?.toSet()
            ?.takeIf { it.isNotEmpty() }
            ?: setOf(CustomItem.CLOCK, CustomItem.DATE)
        val theme = runCatching {
            CustomTheme.valueOf(prefs.getString("theme_$appWidgetId", "SYSTEM") ?: "SYSTEM")
        }.getOrDefault(CustomTheme.SYSTEM)
        val accent = prefs.getString("accent_$appWidgetId", "red") ?: "red"
        return CustomWidgetConfig(items, theme, accent)
    }

    fun save(context: Context, appWidgetId: Int, config: CustomWidgetConfig) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("items_$appWidgetId", config.items.joinToString(",") { it.name })
            .putString("theme_$appWidgetId", config.theme.name)
            .putString("accent_$appWidgetId", config.accent)
            .apply()
    }

    fun delete(context: Context, appWidgetId: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .remove("items_$appWidgetId")
            .remove("theme_$appWidgetId")
            .remove("accent_$appWidgetId")
            .apply()
    }
}

object CustomAccent {
    val names = listOf("red", "blue", "green", "orange", "purple")

    fun color(name: String, dark: Boolean): Int = when (name) {
        "blue" -> if (dark) 0xFF0A84FF.toInt() else 0xFF007AFF.toInt()
        "green" -> if (dark) 0xFF30D158.toInt() else 0xFF34C759.toInt()
        "orange" -> if (dark) 0xFFFF9F0A.toInt() else 0xFFFF9500.toInt()
        "purple" -> if (dark) 0xFFBF5AF2.toInt() else 0xFFAF52DE.toInt()
        else -> if (dark) 0xFFFF453A.toInt() else 0xFFFF3B30.toInt()
    }
}

/** Offline stand-in for Android 17's "Create My Widget": turns a description into a config. */
object CustomWidgetDescription {
    private val clockWords = listOf("ساعة", "وقت", "clock", "time", "heure", "horloge", "montre")
    private val dateWords = listOf("تاريخ", "تقويم", "date", "calendar", "calendrier")
    private val batteryWords = listOf("بطارية", "طاقة", "battery", "batterie", "power")
    private val weatherWords = listOf("طقس", "جو", "حرارة", "weather", "météo", "meteo", "temp")
    private val glassWords = listOf("زجاج", "زجاجي", "glass", "verre", "transparent")
    private val gradientWords = listOf("تدرج", "متدرج", "gradient", "dégradé", "degrade")
    private val darkWords = listOf("داكن", "ليل", "أسود", "dark", "sombre", "noir")
    private val lightWords = listOf("فاتح", "نهار", "أبيض", "light", "clair", "blanc")

    fun parse(text: String): CustomWidgetConfig {
        val lower = text.lowercase()
        val items = linkedSetOf<CustomItem>()
        if (clockWords.any { lower.contains(it) }) items += CustomItem.CLOCK
        if (dateWords.any { lower.contains(it) }) items += CustomItem.DATE
        if (batteryWords.any { lower.contains(it) }) items += CustomItem.BATTERY
        if (weatherWords.any { lower.contains(it) }) items += CustomItem.WEATHER
        if (items.isEmpty()) {
            items += CustomItem.CLOCK
            items += CustomItem.DATE
        }
        val theme = when {
            glassWords.any { lower.contains(it) } -> CustomTheme.GLASS
            gradientWords.any { lower.contains(it) } -> CustomTheme.GRADIENT
            darkWords.any { lower.contains(it) } -> CustomTheme.DARK
            lightWords.any { lower.contains(it) } -> CustomTheme.LIGHT
            else -> CustomTheme.SYSTEM
        }
        val accent = when {
            lower.contains("أزرق") || lower.contains("blue") || lower.contains("bleu") -> "blue"
            lower.contains("أخضر") || lower.contains("green") || lower.contains("vert") -> "green"
            lower.contains("برتقالي") || lower.contains("orange") -> "orange"
            lower.contains("بنفسجي") || lower.contains("purple") || lower.contains("violet") -> "purple"
            else -> "red"
        }
        return CustomWidgetConfig(items, theme, accent)
    }
}
