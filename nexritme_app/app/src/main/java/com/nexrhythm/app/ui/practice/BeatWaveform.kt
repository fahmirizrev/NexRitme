package com.nexrhythm.app.ui.practice

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin


@Composable
internal fun BeatWaveform(
    beatCount: Int, modifier: Modifier = Modifier
) {
    val waveformColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.38f)

    Canvas(
        modifier = modifier.height(18.dp)
    ) {
        val safeBeatCount = beatCount.coerceAtLeast(1)

        val centerY = size.height / 2f
        val amplitude = size.height * 0.24f

        val beatWidth = size.width / safeBeatCount

        val markerRadius = 7.5.dp.toPx()

        val markerGap = 4.dp.toPx()

        val samplesPerBeat = 24

        for (beatIndex in 0 until safeBeatCount) {
            val beatStart = beatWidth * beatIndex

            val beatEnd = beatWidth * (beatIndex + 1)

            val segmentStart = beatStart + markerRadius + markerGap

            val segmentEnd = if (beatIndex < safeBeatCount - 1) {
                beatEnd - markerRadius - markerGap
            } else {
                beatEnd
            }

            if (segmentEnd <= segmentStart) {
                continue
            }

            val segmentWidth = segmentEnd - segmentStart

            val path = Path()

            for (sampleIndex in 0..samplesPerBeat) {
                val progress = sampleIndex.toFloat() / samplesPerBeat

                val x = segmentStart + (segmentWidth * progress)

                val phase = progress * 2f * PI.toFloat()

                val y = centerY + sin(phase) * amplitude

                if (sampleIndex == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }

            drawPath(
                path = path, color = waveformColor, style = Stroke(
                    width = 1.5.dp.toPx(), cap = StrokeCap.Round
                )
            )
        }
    }
}
