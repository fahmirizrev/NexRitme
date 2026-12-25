package com.nexritme.app.ui.tempo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexritme.app.audio.TimeSignature
import com.nexritme.app.ui.audio.SectionLabel
import kotlin.math.roundToInt


@Composable
internal fun TempoSection(

    bpm: Int,
    timeSignature: TimeSignature,
    tapCount: Int,
    onBpmChange: (Int) -> Unit,
    onTimeSignatureChange: (TimeSignature) -> Unit,
    onOpenTapTempo: () -> Unit,
    onTap: () -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        SectionLabel("TEMPO")

        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.align(Alignment.Center),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { onBpmChange(bpm - 1) },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Text(
                        text = "−", fontSize = 24.sp, fontWeight = FontWeight.Normal
                    )
                }

                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = bpm.toString(),
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "BPM",
                        modifier = Modifier.padding(start = 6.dp, top = 8.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.8.sp
                    )
                }

                TextButton(
                    onClick = { onBpmChange(bpm + 1) },
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(44.dp)
                ) {
                    Text(
                        text = "+", fontSize = 22.sp, fontWeight = FontWeight.Normal
                    )
                }
            }

            TimeSignatureDropdown(
                selectedTimeSignature = timeSignature,
                onTimeSignatureSelected = onTimeSignatureChange,
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }

        Slider(
            value = bpm.toFloat(), onValueChange = { rawValue ->
                val snappedBpm = ((rawValue / 5f).roundToInt() * 5).coerceIn(40, 240)

                if (snappedBpm != bpm) {
                    hapticFeedback.performHapticFeedback(
                        HapticFeedbackType.SegmentFrequentTick
                    )
                    onBpmChange(snappedBpm)
                }
            }, valueRange = 40f..240f, colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
            ), modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
        )

        Spacer(modifier = Modifier.height(4.dp))

        TapTempoButton(
            bpm = bpm,
            tapCount = tapCount,
            onOpen = onOpenTapTempo,
            onTap = onTap
        )
    }
}
