package com.nexrhythm.app.ui.polyrhythm

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexrhythm.app.ui.practice.BeatWaveform


@Composable
internal fun PolyrhythmTimelineRow(
    label: String,
    detail: String,
    pulseCount: Int,
    activeStep: Int
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement =
                Arrangement.SpaceBetween,
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            Text(
                text = label,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
                fontSize = 11.sp,
                fontWeight =
                    FontWeight.SemiBold,
                letterSpacing = 1.sp
            )

            Text(
                text = detail,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(7.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp)
        ) {
            val timelineStart = 18.dp
            val timelineDuration =
                maxWidth - timelineStart

            BeatWaveform(
                beatCount = pulseCount,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = timelineStart)
            )

            for (
            pulseIndex in
            0 until pulseCount
            ) {
                val progress =
                    pulseIndex.toFloat() /
                            pulseCount.toFloat()

                val position =
                    timelineStart +
                            (
                                    timelineDuration *
                                            progress
                                    )

                val active =
                    activeStep == pulseIndex

                Box(
                    modifier = Modifier
                        .offset(
                            x =
                                position -
                                        7.5.dp
                        )
                        .align(
                            Alignment.CenterStart
                        )
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(
                            if (active) {
                                MaterialTheme
                                    .colorScheme
                                    .primary
                            } else {
                                Color.Transparent
                            }
                        )
                        .border(
                            width = 1.dp,
                            color =
                                if (active) {
                                    MaterialTheme
                                        .colorScheme
                                        .primary
                                } else {
                                    MaterialTheme
                                        .colorScheme
                                        .primary
                                        .copy(
                                            alpha = 0.55f
                                        )
                                },
                            shape = CircleShape
                        )
                )
            }
        }
    }
}
