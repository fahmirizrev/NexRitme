package com.nexrhythm.app.ui.polyrhythm

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.nexrhythm.app.audio.TimeSignature
import com.nexrhythm.app.ui.audio.SectionLabel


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
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
    ) {
        SectionLabel("PRACTICE")

        Spacer(modifier = Modifier.weight(1f))

        PolyrhythmTimelineRow(
            label = "METRONOME",
            detail =
                if (currentBeatIndex >= 0) {
                    "Beat " +
                            "${currentBeatIndex + 1}/" +
                            "${timeSignature.numerator}"
                } else {
                    "Reference"
                },
            pulseCount = 1,
            activeStep =
                if (isRunning) {
                    0
                } else {
                    -1
                }
        )

        Spacer(modifier = Modifier.weight(1f))

        PolyrhythmTimelineRow(
            label = "LAYER A",
            detail = "$layerA PULSES",
            pulseCount = layerA,
            activeStep = activeLayerA
        )

        Spacer(modifier = Modifier.weight(1f))

        PolyrhythmTimelineRow(
            label = "LAYER B",
            detail = "$layerB PULSES",
            pulseCount = layerB,
            activeStep = activeLayerB
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}
