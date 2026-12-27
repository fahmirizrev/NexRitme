package com.nexritme.app.ui.shell

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.nexritme.app.ui.theme.NexRitmeTheme

@Preview(
    showBackground = true, widthDp = 390, heightDp = 844
)
@Composable
internal fun TrainerScreenPreview() {
    NexRitmeTheme {
        TrainerScreen(themeName = "Nyx", onThemeChange = {})
    }
}
