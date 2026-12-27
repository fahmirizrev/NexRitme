package com.nexritme.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun NexRitmeTheme(
    themeName: String = ThemePrefs.DEFAULT,
    content: @Composable () -> Unit
) {
    val theme = nexThemes.firstOrNull { it.name == themeName } ?: nexThemes.first()
    MaterialTheme(
        colorScheme = theme.scheme,
        typography = Typography,
        content = content
    )
}
