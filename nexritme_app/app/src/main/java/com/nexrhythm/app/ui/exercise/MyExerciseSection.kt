package com.nexrhythm.app.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexrhythm.app.ui.audio.SectionLabel


@Composable
internal fun MyExerciseSection(
    selectedSubdivisions: Set<Int>,
    currentSubdivision: Int,
    currentMeasure: Int,
    measuresPerSubdivision: Int,
    isRunning: Boolean,
    onSubdivisionToggle: (Int) -> Unit,
    onMeasuresChange: (Int) -> Unit
) {
    val ascendingSequence =
        selectedSubdivisions
            .toList()
            .sorted()

    val sequence =
        if (ascendingSequence.size <= 1) {
            ascendingSequence
        } else {
            ascendingSequence +
                    ascendingSequence
                        .dropLast(1)
                        .asReversed()
        }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        SectionLabel("MY EXERCISE")

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Choose Subdivisions",
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        for (rowIndex in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                for (columnIndex in 1..4) {
                    val subdivision =
                        rowIndex * 4 + columnIndex

                    val selected =
                        subdivision in selectedSubdivisions

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp),
                        contentAlignment =
                            Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(
                                    RoundedCornerShape(
                                        8.dp
                                    )
                                )
                                .background(
                                    if (selected) {
                                        MaterialTheme
                                            .colorScheme
                                            .primaryContainer
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .clickable(
                                    enabled = !isRunning
                                ) {
                                    onSubdivisionToggle(
                                        subdivision
                                    )
                                },
                            contentAlignment =
                                Alignment.Center
                        ) {
                            Text(
                                text =
                                    subdivision.toString(),
                                color =
                                    if (selected) {
                                        MaterialTheme
                                            .colorScheme
                                            .primary
                                    } else {
                                        MaterialTheme
                                            .colorScheme
                                            .onSurfaceVariant
                                    },
                                fontSize = 13.sp,
                                fontWeight =
                                    if (selected) {
                                        FontWeight.SemiBold
                                    } else {
                                        FontWeight.Medium
                                    }
                            )
                        }
                    }
                }
            }

            if (rowIndex == 0) {
                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    onMeasuresChange(
                        measuresPerSubdivision - 1
                    )
                },
                enabled =
                    !isRunning &&
                            measuresPerSubdivision > 1,
                contentPadding =
                    PaddingValues(0.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Text(
                    text = "−",
                    fontSize = 19.sp
                )
            }

            Text(
                text = buildString {
                    append(
                        measuresPerSubdivision
                    )
                    append(
                        if (
                            measuresPerSubdivision == 1
                        ) {
                            " Measure each"
                        } else {
                            " Measures each"
                        }
                    )
                },
                color =
                    MaterialTheme.colorScheme.onSurface,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )

            TextButton(
                onClick = {
                    onMeasuresChange(
                        measuresPerSubdivision + 1
                    )
                },
                enabled =
                    !isRunning &&
                            measuresPerSubdivision < 8,
                contentPadding =
                    PaddingValues(0.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Text(
                    text = "+",
                    fontSize = 17.sp
                )
            }

            Spacer(
                modifier = Modifier.weight(1f)
            )

            Text(
                text =
                    if (isRunning) {
                        "$currentSubdivision  ·  " +
                                "Measure " +
                                "$currentMeasure/" +
                                "$measuresPerSubdivision"
                    } else {
                        "${selectedSubdivisions.size} selected"
                    },
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Text(
            text =
                if (sequence.isEmpty()) {
                    "Choose at least one subdivision"
                } else {
                    sequence.joinToString(" → ")
                },
            modifier = Modifier.fillMaxWidth(),
            color =
                if (sequence.isEmpty()) {
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
                } else {
                    MaterialTheme
                        .colorScheme
                        .primary
                },
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
    }
}
