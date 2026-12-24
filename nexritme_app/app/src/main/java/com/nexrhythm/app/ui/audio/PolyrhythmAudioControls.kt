package com.nexrhythm.app.ui.audio

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
internal fun PolyrhythmAudioControls(
    metronomeEnabled: Boolean,
    layerAEnabled: Boolean,
    layerBEnabled: Boolean,
    onMetronomeChanged: (Boolean) -> Unit,
    onLayerAChanged: (Boolean) -> Unit,
    onLayerBChanged: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {
        PolyrhythmAudioControl(
            label = "Metronome",
            sound = "Click",
            checked = metronomeEnabled,
            onCheckedChange =
                onMetronomeChanged,
            modifier = Modifier.weight(1f)
        )

        PolyrhythmAudioControl(
            label = "Layer A",
            sound = "Wood",
            checked = layerAEnabled,
            onCheckedChange =
                onLayerAChanged,
            modifier = Modifier.weight(1f)
        )

        PolyrhythmAudioControl(
            label = "Layer B",
            sound = "Block",
            checked = layerBEnabled,
            onCheckedChange =
                onLayerBChanged,
            modifier = Modifier.weight(1f)
        )
    }
}
