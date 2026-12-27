package com.nexritme.app.ui.polyrhythm

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.nexritme.app.audio.TimeSignature


@Composable
internal fun PolyrhythmPracticeSection(
    layerA: Int,
    layerB: Int,
    activeLayerA: Int,
    activeLayerB: Int,
    timeSignature: TimeSignature,
    currentBeatIndex: Int,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 12.dp)
    ) {
        PolyrhythmTimelineRow(
            label = "METRONOME",
            detail = "Reference",
            pulseCount = timeSignature.numerator,
            activeStep = if (isRunning) currentBeatIndex else -1
        )

        Spacer(modifier = Modifier.height(16.dp))

        PolyrhythmTimelineRow(
            label = "LAYER A",
            detail = "$layerA PULSES",
            pulseCount = layerA,
            activeStep = activeLayerA
        )

        Spacer(modifier = Modifier.height(16.dp))

        PolyrhythmTimelineRow(
            label = "LAYER B",
            detail = "$layerB PULSES",
            pulseCount = layerB,
            activeStep = activeLayerB
        )
    }
}
