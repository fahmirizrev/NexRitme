package com.nexrhythm.app.ui.tempo

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexrhythm.app.audio.TimeSignature


@Composable
internal fun TimeSignatureDropdown(
    selectedTimeSignature: TimeSignature,
    onTimeSignatureSelected: (TimeSignature) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier
    ) {
        TextButton(
            onClick = {
                expanded = true
            },
            modifier = Modifier
                .width(68.dp)
                .height(44.dp)
                .border(
                    width = 1.dp,
                    color =
                        MaterialTheme
                            .colorScheme
                            .outlineVariant,
                    shape =
                        RoundedCornerShape(10.dp)
                ),
            shape = RoundedCornerShape(10.dp),
            contentPadding =
                PaddingValues(
                    horizontal = 10.dp,
                    vertical = 0.dp
                )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
                Text(
                    text =
                        selectedTimeSignature.label,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurface,
                    fontSize = 12.sp,
                    fontWeight =
                        FontWeight.SemiBold
                )

                val chevronColor =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant

                Canvas(
                    modifier = Modifier.size(14.dp)
                ) {
                    val path = Path().apply {
                        moveTo(
                            x = size.width * 0.25f,
                            y = size.height * 0.40f
                        )
                        lineTo(
                            x = size.width * 0.50f,
                            y = size.height * 0.65f
                        )
                        lineTo(
                            x = size.width * 0.75f,
                            y = size.height * 0.40f
                        )
                    }

                    drawPath(
                        path = path,
                        color = chevronColor,
                        style = Stroke(
                            width = 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    )
                }
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier.width(220.dp)
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 8.dp
                )
            ) {
                Text(
                    text = "TIME SIGNATURE",
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight =
                        FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                Text(
                    text = "Numerator",
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight =
                        FontWeight.Medium
                )

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = {
                            onTimeSignatureSelected(
                                TimeSignature(
                                    numerator =
                                        (
                                                selectedTimeSignature
                                                    .numerator - 1
                                                ).coerceAtLeast(
                                                TimeSignature
                                                    .MIN_NUMERATOR
                                            ),
                                    denominator =
                                        selectedTimeSignature
                                            .denominator
                                )
                            )
                        },
                        enabled =
                            selectedTimeSignature
                                .numerator >
                                    TimeSignature
                                        .MIN_NUMERATOR,
                        modifier =
                            Modifier.size(36.dp),
                        contentPadding =
                            PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "−",
                            fontSize = 20.sp
                        )
                    }

                    Text(
                        text =
                            selectedTimeSignature
                                .numerator
                                .toString(),
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurface,
                        fontSize = 20.sp,
                        fontWeight =
                            FontWeight.SemiBold
                    )

                    TextButton(
                        onClick = {
                            onTimeSignatureSelected(
                                TimeSignature(
                                    numerator =
                                        (
                                                selectedTimeSignature
                                                    .numerator + 1
                                                ).coerceAtMost(
                                                TimeSignature
                                                    .MAX_NUMERATOR
                                            ),
                                    denominator =
                                        selectedTimeSignature
                                            .denominator
                                )
                            )
                        },
                        enabled =
                            selectedTimeSignature
                                .numerator <
                                    TimeSignature
                                        .MAX_NUMERATOR,
                        modifier =
                            Modifier.size(36.dp),
                        contentPadding =
                            PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "+",
                            fontSize = 18.sp
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                Text(
                    text = "Denominator",
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight =
                        FontWeight.Medium
                )

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {
                    TimeSignature
                        .SUPPORTED_DENOMINATORS
                        .forEach { denominator ->
                            val selected =
                                denominator ==
                                        selectedTimeSignature
                                            .denominator

                            TextButton(
                                onClick = {
                                    onTimeSignatureSelected(
                                        TimeSignature(
                                            numerator =
                                                selectedTimeSignature
                                                    .numerator,
                                            denominator =
                                                denominator
                                        )
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .background(
                                        color =
                                            if (selected) {
                                                MaterialTheme
                                                    .colorScheme
                                                    .primaryContainer
                                            } else {
                                                Color.Transparent
                                            },
                                        shape =
                                            RoundedCornerShape(
                                                8.dp
                                            )
                                    ),
                                contentPadding =
                                    PaddingValues(0.dp)
                            ) {
                                Text(
                                    text =
                                        denominator
                                            .toString(),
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
                                    fontSize = 12.sp,
                                    fontWeight =
                                        if (selected) {
                                            FontWeight
                                                .SemiBold
                                        } else {
                                            FontWeight
                                                .Medium
                                        }
                                )
                            }
                        }
                }

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )

                Text(
                    text =
                        selectedTimeSignature.label,
                    modifier =
                        Modifier.fillMaxWidth(),
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurface,
                    fontSize = 13.sp,
                    fontWeight =
                        FontWeight.SemiBold,
                    textAlign =
                        TextAlign.Center
                )
            }
        }
    }
}
