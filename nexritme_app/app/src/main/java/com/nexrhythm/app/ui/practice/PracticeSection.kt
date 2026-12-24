package com.nexrhythm.app.ui.practice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import com.nexrhythm.app.audio.TimeSignature
import com.nexrhythm.app.ui.audio.SectionLabel
import com.nexrhythm.app.audio.syllablesFor


@Composable
internal fun PracticeSection(
    subdivision: Int,
    activeStep: Int,
    timeSignature: TimeSignature,
    currentBeatIndex: Int,
    modifier: Modifier = Modifier
) {
    val syllables = syllablesFor(subdivision)
    val beatCount = timeSignature.numerator

    Column(
        modifier = modifier.fillMaxWidth().fillMaxHeight()
    ) {
        SectionLabel("PRACTICE")

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "BEAT",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = if (beatCount == 1) {
                            "1 BEAT"
                        } else {
                            "$beatCount BEATS"
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth().height(18.dp)
                ) {
                    val timelineStart = 18.dp
                    val timelineDuration =
                        maxWidth - timelineStart
                    val beatMarkerSize =
                        if (beatCount <= 12) {
                            15.dp
                        } else {
                            10.dp
                        }

                    BeatWaveform(
                        beatCount = beatCount,
                        modifier = Modifier.fillMaxWidth().padding(start = timelineStart)
                    )

                    for (beatIndex in 0 until beatCount) {
                        val progress = beatIndex.toFloat() / beatCount.toFloat()

                        val beatPosition = timelineStart + (timelineDuration * progress)

                        val active = currentBeatIndex == beatIndex

                        Box(
                            modifier = Modifier.offset(
                                x = beatPosition - (beatMarkerSize / 2)
                            ).align(Alignment.CenterStart).size(beatMarkerSize).clip(CircleShape)
                                .background(
                                    if (active) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        Color.Transparent
                                    }
                                ).border(
                                    width = 1.dp, color = if (active) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                    }, shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NOTES",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = "$subdivision NOTES",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {

                    val timelineStart = 18.dp
                    val timelineDuration = maxWidth - timelineStart
                    val stepWidth = 36.dp

                    syllables.forEachIndexed { index, syllable ->
                        val progress = index.toFloat() / subdivision.toFloat()
                        val notePosition = timelineStart + (timelineDuration * progress)

                        PracticeStep(
                            syllable = syllable,
                            active = activeStep == index,
                            modifier = Modifier.width(stepWidth).offset(
                                x = notePosition - (stepWidth / 2)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}
