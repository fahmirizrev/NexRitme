package com.nexritme.app.ui.theme

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

internal data class NexTheme(val name: String, val dark: Boolean, val scheme: ColorScheme)

internal val nexThemes = listOf(
    NexTheme("Nyx", true, darkColorScheme(
        primary = Color(0xFFC9B8FF), onPrimary = Color(0xFF17122A),
        primaryContainer = Color(0xFF2C2545), onPrimaryContainer = Color(0xFFC9B8FF),
        background = Color(0xFF14101F), surface = Color(0xFF1B1628),
        onBackground = Color(0xFFF1EDFA), onSurface = Color(0xFFF1EDFA),
        onSurfaceVariant = Color(0xFFA79BC4), outline = Color(0xFF6E6390),
        outlineVariant = Color(0xFF332B4A))),
    NexTheme("Thalassa", true, darkColorScheme(
        primary = Color(0xFF8AB4FF), onPrimary = Color(0xFF1E2739),
        primaryContainer = Color(0xFF42527A), onPrimaryContainer = Color(0xFFD6E4FF),
        background = Color(0xFF2E3850), surface = Color(0xFF263046),
        onBackground = Color(0xFFF2F5FF), onSurface = Color(0xFFF2F5FF),
        onSurfaceVariant = Color(0xFFB9C3DC), outline = Color(0xFF7E8DB3),
        outlineVariant = Color(0xFF46536E))),
    NexTheme("Chloris", true, darkColorScheme(
        primary = Color(0xFF9FD8AE), onPrimary = Color(0xFF0A1F11),
        primaryContainer = Color(0xFF1D3A26), onPrimaryContainer = Color(0xFF9FD8AE),
        background = Color(0xFF0D1A12), surface = Color(0xFF132218),
        onBackground = Color(0xFFECF6EE), onSurface = Color(0xFFECF6EE),
        onSurfaceVariant = Color(0xFF9DB8A6), outline = Color(0xFF5F7D69),
        outlineVariant = Color(0xFF2A4030))),
    NexTheme("Helios", true, darkColorScheme(
        primary = Color(0xFFF0C478), onPrimary = Color(0xFF2A1C05),
        primaryContainer = Color(0xFF42300F), onPrimaryContainer = Color(0xFFF0C478),
        background = Color(0xFF1D1508), surface = Color(0xFF261C0D),
        onBackground = Color(0xFFFAF1E3), onSurface = Color(0xFFFAF1E3),
        onSurfaceVariant = Color(0xFFC4AC84), outline = Color(0xFF8A7350),
        outlineVariant = Color(0xFF453619))),
    NexTheme("Selene", true, darkColorScheme(
        primary = Color(0xFFF5F5F5), onPrimary = Color(0xFF121212),
        primaryContainer = Color(0xFFF5F5F5), onPrimaryContainer = Color(0xFF121212),
        background = Color(0xFF121212), surface = Color(0xFF1A1A1A),
        onBackground = Color(0xFFF5F5F5), onSurface = Color(0xFFF5F5F5),
        onSurfaceVariant = Color(0xFF9A9A9A), outline = Color(0xFF6E6E6E),
        outlineVariant = Color(0xFF333333))),
    NexTheme("Eos", false, lightColorScheme(
        primary = Color(0xFFC47F1A), onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFF5E3C8), onPrimaryContainer = Color(0xFF9A6212),
        background = Color(0xFFFAF6EF), surface = Color(0xFFFFFFFF),
        onBackground = Color(0xFF2E2118), onSurface = Color(0xFF2E2118),
        onSurfaceVariant = Color(0xFF8A7663), outline = Color(0xFFB39B84),
        outlineVariant = Color(0xFFE7DAC8)))
)


internal object ThemePrefs {
    private const val PREFS = "nexritme_theme"
    private const val KEY = "theme_name"
    const val DEFAULT = "Nyx"

    fun load(context: Context): String {
        val saved = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY, DEFAULT) ?: DEFAULT
        return if (nexThemes.any { it.name == saved }) saved else DEFAULT
    }

    fun save(context: Context, name: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY, name).apply()
    }
}
