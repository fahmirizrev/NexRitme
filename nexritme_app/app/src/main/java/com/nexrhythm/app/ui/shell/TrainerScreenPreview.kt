package com.nexrhythm.app.ui.shell

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.nexrhythm.app.ui.theme.NexRhythmTheme

@Preview(
    showBackground = true, widthDp = 390, heightDp = 844
)
@Composable
internal fun TrainerScreenPreview() {
    NexRhythmTheme(
        darkTheme = false
    ) {
        TrainerScreen()
    }
}
