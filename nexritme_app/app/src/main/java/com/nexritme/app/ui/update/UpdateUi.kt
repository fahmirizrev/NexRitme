package com.nexritme.app.ui.update

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.nexritme.app.BuildConfig
import com.nexritme.app.update.AppUpdate
import com.nexritme.app.update.AppUpdater
import com.nexritme.app.update.UpdateMode
import com.nexritme.app.update.UpdatePrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data class Available(val update: AppUpdate) : UpdateUiState
    data class Downloading(val update: AppUpdate) : UpdateUiState
    data class ReadyToInstall(val update: AppUpdate, val apk: File) : UpdateUiState
    data class Failed(val message: String) : UpdateUiState
}

/**
 * Maglev-style self-update host: daily GitHub check (can be turned off),
 * Tell me / download-on-Wi-Fi-then-ask / auto-install modes, SHA-256
 * verification before install.
 */
@Composable
internal fun UpdateHost() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<UpdateUiState>(UpdateUiState.Idle) }

    fun install(apk: File) {
        if (!context.packageManager.canRequestPackageInstalls()) {
            context.startActivity(
                Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                )
            )
            return
        }
        val uri = FileProvider.getUriForFile(
            context, "${context.packageName}.fileprovider", apk
        )
        context.startActivity(
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        )
    }

    fun download(update: AppUpdate, autoInstall: Boolean) {
        state = UpdateUiState.Downloading(update)
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    AppUpdater.downloadAndVerify(context, update)
                }
            }.onSuccess { apk ->
                if (autoInstall) {
                    state = UpdateUiState.Idle
                    install(apk)
                } else {
                    state = UpdateUiState.ReadyToInstall(update, apk)
                }
            }.onFailure { error ->
                state = UpdateUiState.Failed(
                    error.message ?: "Update download failed."
                )
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!UpdatePrefs.autoCheck(context)) return@LaunchedEffect
        val now = System.currentTimeMillis()
        if (now - UpdatePrefs.lastCheckMillis(context) <
            AppUpdater.CHECK_INTERVAL_MILLIS
        ) return@LaunchedEffect
        UpdatePrefs.setLastCheckMillis(context, now)
        val update = withContext(Dispatchers.IO) {
            runCatching {
                AppUpdater.checkForUpdate(BuildConfig.VERSION_NAME)
            }.getOrNull()
        } ?: return@LaunchedEffect
        when (UpdatePrefs.mode(context)) {
            UpdateMode.TELL_ME -> {
                notifyUpdateAvailable(context, update)
                state = UpdateUiState.Available(update)
            }
            UpdateMode.DOWNLOAD_ASK ->
                if (isUnmetered(context)) download(update, autoInstall = false)
                else state = UpdateUiState.Available(update)
            UpdateMode.AUTO_INSTALL ->
                if (isUnmetered(context)) download(update, autoInstall = true)
                else state = UpdateUiState.Available(update)
        }
    }

    when (val current = state) {
        UpdateUiState.Idle -> Unit
        is UpdateUiState.Available -> AlertDialog(
            onDismissRequest = { state = UpdateUiState.Idle },
            title = { Text("Update available") },
            text = {
                Text(
                    "NexRitme ${current.update.versionName} is available. " +
                        "You have ${BuildConfig.VERSION_NAME}."
                )
            },
            confirmButton = {
                TextButton(onClick = { download(current.update, false) }) {
                    Text("Download")
                }
            },
            dismissButton = {
                TextButton(onClick = { state = UpdateUiState.Idle }) {
                    Text("Later")
                }
            }
        )
        is UpdateUiState.Downloading -> AlertDialog(
            onDismissRequest = {},
            title = { Text("Downloading update") },
            text = { Text("NexRitme ${current.update.versionName}…") },
            confirmButton = {}
        )
        is UpdateUiState.ReadyToInstall -> AlertDialog(
            onDismissRequest = { state = UpdateUiState.Idle },
            title = { Text("Update ready") },
            text = {
                Text(
                    "NexRitme ${current.update.versionName} was downloaded " +
                        "and verified. Install it now?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    state = UpdateUiState.Idle
                    install(current.apk)
                }) { Text("Install") }
            },
            dismissButton = {
                TextButton(onClick = { state = UpdateUiState.Idle }) {
                    Text("Later")
                }
            }
        )
        is UpdateUiState.Failed -> AlertDialog(
            onDismissRequest = { state = UpdateUiState.Idle },
            title = { Text("Update failed") },
            text = { Text(current.message) },
            confirmButton = {
                TextButton(onClick = { state = UpdateUiState.Idle }) {
                    Text("Close")
                }
            }
        )
    }
}

/** Update settings shown inside the About dialog. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UpdateSettingsSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var autoCheck by remember { mutableStateOf(UpdatePrefs.autoCheck(context)) }
    var mode by remember { mutableStateOf(UpdatePrefs.mode(context)) }
    var status by remember { mutableStateOf<String?>(null) }
    var checking by remember { mutableStateOf(false) }

    Spacer(Modifier.height(16.dp))
    Text(
        text = "Updates",
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 13.sp
    )
    val modes = listOf(
        UpdateMode.TELL_ME to "Tell me",
        UpdateMode.DOWNLOAD_ASK to "Wi-Fi first",
        UpdateMode.AUTO_INSTALL to "Auto"
    )
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        modes.forEachIndexed { index, (value, label) ->
            SegmentedButton(
                selected = mode == value,
                onClick = {
                    mode = value
                    UpdatePrefs.setMode(context, value)
                },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index, count = modes.size
                )
            ) { Text(label, fontSize = 12.sp) }
        }
    }
    Spacer(Modifier.height(6.dp))
    Text(
        text = when (mode) {
            UpdateMode.TELL_ME ->
                "Notify me when a new version is on GitHub. " +
                    "Nothing downloads until I say so."
            UpdateMode.DOWNLOAD_ASK ->
                "Download the update on Wi-Fi, then ask me " +
                    "before installing."
            UpdateMode.AUTO_INSTALL ->
                "Download on Wi-Fi and start installing " +
                    "automatically when an update arrives."
        },
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 12.sp
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "Daily check",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = autoCheck,
            onCheckedChange = {
                autoCheck = it
                UpdatePrefs.setAutoCheck(context, it)
            }
        )
    }
    OutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        enabled = !checking,
        onClick = {
            checking = true
            status = null
            scope.launch {
                val update = withContext(Dispatchers.IO) {
                    runCatching {
                        AppUpdater.checkForUpdate(BuildConfig.VERSION_NAME)
                    }
                }
                checking = false
                status = update.fold(
                    onSuccess = {
                        if (it == null) "You are up to date."
                        else "NexRitme ${it.versionName} is available."
                    },
                    onFailure = { "Check failed: ${it.message}" }
                )
            }
        }
    ) {
        Text(if (checking) "Checking…" else "Check now")
    }
    status?.let {
        Text(
            text = it,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
    }
}

private fun isUnmetered(context: Context): Boolean {
    val manager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE)
            as ConnectivityManager
    val network = manager.activeNetwork ?: return false
    val capabilities = manager.getNetworkCapabilities(network) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
}

private fun notifyUpdateAvailable(context: Context, update: AppUpdate) {
    if (Build.VERSION.SDK_INT >= 33 &&
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
    ) return
    val manager =
        context.getSystemService(Context.NOTIFICATION_SERVICE)
            as NotificationManager
    manager.createNotificationChannel(
        NotificationChannel(
            "updates", "App updates", NotificationManager.IMPORTANCE_DEFAULT
        )
    )
    val notification = NotificationCompat.Builder(context, "updates")
        .setSmallIcon(android.R.drawable.stat_sys_download_done)
        .setContentTitle("NexRitme update available")
        .setContentText("Version ${update.versionName} is ready to download.")
        .setAutoCancel(true)
        .build()
    manager.notify(1001, notification)
}
