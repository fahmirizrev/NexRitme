package com.nexrhythm.app.ui.polyrhythm

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
internal fun PolyrhythmRatioControl(
    label: String,
    value: Int,
    enabled: Boolean,
    onValueChange: (Int) -> Unit
) {
    Column(
        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )

        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {
            TextButton(
                onClick = {
                    onValueChange(value - 1)
                },
                enabled =
                    enabled && value > 2,
                contentPadding =
                    PaddingValues(0.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Text(
                    text = "−",
                    fontSize = 20.sp
                )
            }

            Text(
                text = value.toString(),
                modifier =
                    Modifier.width(28.dp),
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurface,
                fontSize = 20.sp,
                fontWeight =
                    FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            TextButton(
                onClick = {
                    onValueChange(value + 1)
                },
                enabled =
                    enabled && value < 8,
                contentPadding =
                    PaddingValues(0.dp),
                modifier = Modifier.size(34.dp)
            ) {
                Text(
                    text = "+",
                    fontSize = 18.sp
                )
            }
        }
    }
}
