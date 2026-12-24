package com.nexrhythm.app.ui.polyrhythm

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexrhythm.app.ui.audio.SectionLabel


@Composable
internal fun PolyrhythmSection(
    layerA: Int,
    layerB: Int,
    isRunning: Boolean,
    onLayerAChange: (Int) -> Unit,
    onLayerBChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        SectionLabel("POLYRHYTHM")

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment =
                Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.Center
        ) {
            PolyrhythmRatioControl(
                label = "Layer A",
                value = layerA,
                enabled = !isRunning,
                onValueChange = onLayerAChange
            )

            Text(
                text = ":",
                modifier =
                    Modifier.padding(
                        horizontal = 18.dp
                    ),
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurface,
                fontSize = 24.sp,
                fontWeight =
                    FontWeight.Medium
            )

            PolyrhythmRatioControl(
                label = "Layer B",
                value = layerB,
                enabled = !isRunning,
                onValueChange = onLayerBChange
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "$layerA : $layerB",
            modifier = Modifier.fillMaxWidth(),
            color =
                MaterialTheme.colorScheme.primary,
            fontSize = 13.sp,
            fontWeight =
                FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}
