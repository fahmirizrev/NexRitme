package com.nexritme.app.ui.drawer

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.nexritme.app.BuildConfig
import com.nexritme.app.R
import com.nexritme.app.ui.update.UpdateSettingsSection


/**
 * NexPlay typography scale, scoped to About only by USER decision
 * (2026-12-27): the rest of NexRitme keeps its own type. Manrope is
 * licensed under the SIL Open Font License 1.1.
 */
@OptIn(ExperimentalTextApi::class)
private val AboutManrope = FontFamily(
    Font(R.font.manrope_variable, FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.manrope_variable, FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.manrope_variable, FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.manrope_variable, FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))),
    Font(R.font.manrope_variable, FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800)))
)

private val AboutTypography = Typography(
    headlineSmall = TextStyle(
        fontFamily = AboutManrope, fontWeight = FontWeight.Medium,
        fontSize = 22.sp, letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = AboutManrope, fontWeight = FontWeight.Medium,
        fontSize = 15.sp, letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AboutManrope, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 16.9.sp, letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = AboutManrope, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 17.sp, letterSpacing = 0.sp
    ),
    labelLarge = TextStyle(
        fontFamily = AboutManrope, fontWeight = FontWeight.Medium,
        fontSize = 13.sp, letterSpacing = 0.sp
    )
)

private enum class AboutSheet { UPDATES, SUPPORT, LICENSE }

/**
 * About dialog following the NexPlay baseline: custom dialog surface,
 * logo header, divider-separated info rows. Each chevron opens its own
 * modal: Version opens Updates, Developed by opens Support, License
 * opens the GPL text.
 */
@Composable
internal fun AboutDialog(
    showAboutDialog: Boolean,
    onDismissRequest: () -> Unit
) {
    if (!showAboutDialog) return
    var sheet by remember { mutableStateOf<AboutSheet?>(null) }

    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = AboutTypography
    ) {

    Dialog(onDismissRequest = onDismissRequest) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(
                    start = 26.dp, top = 26.dp, end = 26.dp, bottom = 18.dp
                )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.nexritme_logo),
                        contentDescription = "NexRitme logo",
                        modifier = Modifier
                            .size(74.dp)
                            .clip(RoundedCornerShape(22.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(20.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "NexRitme",
                            style = MaterialTheme.typography.headlineSmall
                                .copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Rhythm Training, Made Clear",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))
                AboutDivider()
                Text(
                    text = "A native Android rhythm trainer for " +
                        "subdivisions, custom exercises, and polyrhythms.\n" +
                        "Offline practice. No account.",
                    modifier = Modifier.padding(vertical = 18.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                AboutDivider()
                AboutInfoRow(
                    icon = Icons.Outlined.Info,
                    title = "Version",
                    subtitle = BuildConfig.VERSION_NAME,
                    onClick = { sheet = AboutSheet.UPDATES }
                )
                AboutDivider()
                AboutInfoRow(
                    icon = Icons.Outlined.Person,
                    title = "Developed by",
                    subtitle = "FRIZDEV",
                    onClick = { sheet = AboutSheet.SUPPORT }
                )
                AboutDivider()
                AboutInfoRow(
                    icon = Icons.Outlined.Description,
                    title = "License",
                    subtitle = "GNU GPL v3.0 only\nCopyright © 2026 FRIZDEV",
                    onClick = { sheet = AboutSheet.LICENSE }
                )
                AboutDivider()
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismissRequest) { Text("Close") }
                }
            }
        }
    }

    when (sheet) {
        AboutSheet.UPDATES -> AboutSheetDialog(
            title = "Updates",
            onDismiss = { sheet = null }
        ) { UpdateSettingsSection() }
        AboutSheet.SUPPORT -> AboutSheetDialog(
            title = "Support",
            onDismiss = { sheet = null }
        ) { SupportLinks() }
        AboutSheet.LICENSE -> AboutSheetDialog(
            title = "GNU GPL v3.0",
            onDismiss = { sheet = null }
        ) { LicenseText() }
        null -> Unit
    }
    }
}

@Composable
private fun AboutSheetDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 0.dp,
            shadowElevation = 0.dp
        ) {
            Column(
                modifier = Modifier.padding(
                    start = 26.dp, top = 26.dp, end = 26.dp, bottom = 18.dp
                )
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall
                        .copy(fontWeight = FontWeight.ExtraBold)
                )
                Spacer(Modifier.height(8.dp))
                content()
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Close") }
                }
            }
        }
    }
}

@Composable
private fun SupportLinks() {
    val context = LocalContext.current
    Text(
        text = "Free and open source. If it helps your practice, " +
            "a star or a coffee keeps it going.",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))
    listOf(
        "Star on GitHub" to "https://github.com/fahmirizrev/NexRitme",
        "Saweria" to "https://saweria.co/fhmrzrv",
        "Trakteer" to "https://trakteer.id/fhmrzrv",
        "Ko-fi" to "https://ko-fi.com/fhmrzrv"
    ).forEachIndexed { index, (label, url) ->
        if (index > 0) AboutDivider()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    )
                }
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium
                    .copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun LicenseText() {
    val context = LocalContext.current
    val text = remember {
        context.resources.openRawResource(R.raw.gpl_3_0)
            .bufferedReader().use { it.readText() }
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .heightIn(max = 420.dp)
            .verticalScroll(rememberScrollState())
    )
}

@Composable
private fun AboutInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(18.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
                    .copy(fontWeight = FontWeight.Bold)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(30.dp),
            tint = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun AboutDivider() {
    Surface(
        modifier = Modifier.fillMaxWidth().height(1.dp),
        color = MaterialTheme.colorScheme.outlineVariant,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {}
}
