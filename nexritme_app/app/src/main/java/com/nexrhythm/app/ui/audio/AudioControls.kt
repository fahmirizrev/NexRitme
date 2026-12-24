package com.nexrhythm.app.ui.audio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexrhythm.app.audio.GuideSoundMode
import com.nexrhythm.app.audio.MetronomeSoundMode


@Composable
internal fun AudioControls(
    metronomeEnabled: Boolean,
    metronomeSound: MetronomeSoundMode,
    onMetronomeChanged: (Boolean) -> Unit,
    onMetronomeSoundChanged: (MetronomeSoundMode) -> Unit,
    guideEnabled: Boolean,
    guideSound: GuideSoundMode,
    onGuideChanged: (Boolean) -> Unit,
    onGuideSoundChanged: (GuideSoundMode) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AudioControlGroup(
            label = "Metronome",
            selectedSound = metronomeSound.label,
            soundOptions = MetronomeSoundMode.entries.map { it.label },
            checked = metronomeEnabled,
            onSoundSelected = { selectedLabel ->
                MetronomeSoundMode.entries.firstOrNull { it.label == selectedLabel }
                    ?.let(onMetronomeSoundChanged)
            },
            onCheckedChange = onMetronomeChanged,
            modifier = Modifier.weight(1f)
        )

        AudioControlGroup(
            label = "Guide",
            selectedSound = guideSound.label,
            soundOptions = GuideSoundMode.entries.map { it.label },
            checked = guideEnabled,
            onSoundSelected = { selectedLabel ->
                GuideSoundMode.entries.firstOrNull { it.label == selectedLabel }
                    ?.let(onGuideSoundChanged)
            },
            onCheckedChange = onGuideChanged,
            modifier = Modifier.weight(1f)
        )
    }
}
