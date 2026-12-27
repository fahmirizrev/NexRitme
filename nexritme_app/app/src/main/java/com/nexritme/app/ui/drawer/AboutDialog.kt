package com.nexritme.app.ui.drawer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexritme.app.BuildConfig
import com.nexritme.app.ui.update.UpdateSettingsSection

@Composable
internal fun AboutDialog(
    showAboutDialog: Boolean,
    onDismissRequest: () -> Unit
) {
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = onDismissRequest,
            title = {
                Text(
                    text = "NexRitme",
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Rhythm training, made clear.",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text =
                            "A native Android rhythm trainer for " +
                                    "subdivisions, custom exercises, " +
                                    "and polyrhythms.",
                        color =
                            MaterialTheme.colorScheme
                                .onSurfaceVariant,
                        fontSize = 13.sp
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text =
                            "Version ${BuildConfig.VERSION_NAME}",
                        color =
                            MaterialTheme.colorScheme
                                .onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = "Developed by FRIZDEV",
                        color =
                            MaterialTheme.colorScheme
                                .onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text =
                            "Built with Kotlin & Jetpack Compose",
                        color =
                            MaterialTheme.colorScheme
                                .onSurfaceVariant,
                        fontSize = 12.sp
                    )

                    UpdateSettingsSection()
                }
            },
            confirmButton = {
                TextButton(
                    onClick = onDismissRequest
                ) {
                    Text("Close")
                }
            }
        )
    }
}
