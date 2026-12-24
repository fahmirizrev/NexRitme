package com.nexrhythm.app.ui.practice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
internal fun PracticeStep(
    syllable: String, active: Boolean, modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(15.dp).clip(CircleShape).background(
                if (active) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Transparent
                }
            ).border(
                width = 1.dp, color = if (active) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                }, shape = CircleShape
            )
        )

        Spacer(modifier = Modifier.height(9.dp))

        Text(
            text = syllable, color = if (active) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            }, fontSize = 12.sp, fontWeight = if (active) {
                FontWeight.SemiBold
            } else {
                FontWeight.Medium
            }, textAlign = TextAlign.Center
        )
    }
}
