package com.nexrhythm.app.ui.drawer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp


@Composable
internal fun DrawerTreeItem(
    branch: String,
    label: String,
    isLast: Boolean = false,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val textColor = when {
        selected -> {
            MaterialTheme.colorScheme.primary
        }

        enabled -> {
            MaterialTheme.colorScheme.onSurface
        }

        else -> {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.48f)
        }
    }

    val guideColor =
        MaterialTheme.colorScheme.onSurfaceVariant.copy(
            alpha = 0.28f
        )

    Row(
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled) {
            onClick()
        }.padding(
            start = 28.dp, end = 16.dp
        ).height(32.dp), verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(
            modifier = Modifier.width(28.dp).fillMaxHeight()
        ) {
            val guideX = 6.dp.toPx()
            val centerY = size.height / 2f
            val verticalEnd = if (isLast) {
                centerY
            } else {
                size.height
            }

            drawLine(
                color = guideColor, start = Offset(
                    x = guideX, y = 0f
                ), end = Offset(
                    x = guideX, y = verticalEnd
                ), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round
            )

            drawLine(
                color = guideColor, start = Offset(
                    x = guideX, y = centerY
                ), end = Offset(
                    x = size.width, y = centerY
                ), strokeWidth = 1.dp.toPx(), cap = StrokeCap.Round
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Text(
            text = label, color = textColor, fontSize = 13.sp, fontWeight = if (selected) {
                FontWeight.SemiBold
            } else {
                FontWeight.Medium
            }
        )
    }
}
