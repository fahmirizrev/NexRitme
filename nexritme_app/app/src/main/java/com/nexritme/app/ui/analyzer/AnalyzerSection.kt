package com.nexritme.app.ui.analyzer

import android.Manifest
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.nexritme.app.RhythmAnalysisEngine
import com.nexritme.app.RhythmAnalysisResult
import com.nexritme.app.RhythmAnalyzer
import com.nexritme.app.RhythmConfidence
import com.nexritme.app.RhythmSegment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal val LiveRed = Color(0xFFB3261E)

@Composable
internal fun ColumnScope.AnalyzerSection(
    live: Boolean,
    onLiveChange: (Boolean) -> Unit,
    onUse: (RhythmSegment) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val analyzer = remember(context) { RhythmAnalyzer(context.applicationContext) }

    var fileName by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<RhythmAnalysisResult?>(null) }
    var selected by remember { mutableIntStateOf(0) }
    var analyzing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var liveSegment by remember { mutableStateOf<RhythmSegment?>(null) }
    var liveError by remember { mutableStateOf<String?>(null) }

    fun analyze(uri: Uri) {
        onLiveChange(false)
        fileName = displayName(context, uri)
        result = null
        selected = 0
        error = null
        analyzing = true
        scope.launch {
            try {
                result = withContext(Dispatchers.IO) { analyzer.analyze(uri) }
            } catch (e: Exception) {
                error = e.message ?: "Analysis failed."
            } finally {
                analyzing = false
            }
        }
    }

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) analyze(uri) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            fileName = null
            result = null
            liveError = null
            onLiveChange(true)
        } else {
            liveError = "Microphone permission denied."
        }
    }

    // LIVE: record mic at the engine's 8 kHz target rate, keep a rolling
    // 16 s window, re-estimate with the existing RhythmAnalysisEngine.
    LaunchedEffect(live) {
        if (!live) return@LaunchedEffect
        liveSegment = null
        val sampleRate = 8_000
        val minBuffer = AudioRecord.getMinBufferSize(
            sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuffer <= 0) {
            liveError = "Microphone unavailable."
            onLiveChange(false)
            return@LaunchedEffect
        }
        val recorder = try {
            @Suppress("MissingPermission")
            AudioRecord(
                MediaRecorder.AudioSource.MIC, sampleRate,
                AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minBuffer, sampleRate * 2)
            )
        } catch (e: Exception) {
            liveError = e.message ?: "Microphone unavailable."
            onLiveChange(false)
            return@LaunchedEffect
        }
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            liveError = "Microphone unavailable."
            onLiveChange(false)
            return@LaunchedEffect
        }
        val window = ArrayDeque<Float>()
        val maxSamples = sampleRate * 16
        try {
            recorder.startRecording()
            val chunk = ShortArray(sampleRate / 2)
            var sinceEstimate = 0
            while (isActive) {
                val read = withContext(Dispatchers.IO) { recorder.read(chunk, 0, chunk.size) }
                if (read <= 0) {
                    delay(50)
                    continue
                }
                for (i in 0 until read) window.addLast(chunk[i] / 32768f)
                while (window.size > maxSamples) window.removeFirst()
                sinceEstimate += read
                // Estimate about every 2 s once at least 6 s are buffered.
                if (window.size >= sampleRate * 6 && sinceEstimate >= sampleRate * 2) {
                    sinceEstimate = 0
                    val samples = FloatArray(window.size)
                    window.forEachIndexed { index, value -> samples[index] = value }
                    val estimate = withContext(Dispatchers.Default) {
                        RhythmAnalysisEngine.analyze(
                            samples = samples,
                            sampleRate = sampleRate,
                            durationMs = samples.size.toLong() * 1_000L / sampleRate
                        )
                    }
                    estimate.segments.lastOrNull()?.let { liveSegment = it }
                }
            }
        } finally {
            try { recorder.stop() } catch (_: Exception) { }
            recorder.release()
        }
    }

    Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                "MEDIA", fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text(
                when {
                    live -> "Listening to speaker…"
                    fileName != null -> fileName!!
                    else -> "No media selected"
                },
                fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Audio and video. Stays on this device.", fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(modifier = Modifier.fillMaxWidth()) {
            Box(
                Modifier.weight(1f).height(50.dp)
                    .clickable { picker.launch(arrayOf("audio/*", "video/*")) },
                contentAlignment = Alignment.Center
            ) {
                Text("SELECT FILE", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            }
            Box(
                Modifier.width(1.dp).height(50.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Box(
                Modifier.weight(1f).height(50.dp)
                    .background(if (live) LiveRed else Color.Transparent)
                    .clickable {
                        if (live) {
                            onLiveChange(false)
                        } else if (ContextCompat.checkSelfPermission(
                                context, Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            fileName = null
                            result = null
                            liveError = null
                            onLiveChange(true)
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (live) "■ LIVE" else "● LIVE", fontSize = 14.sp,
                    fontWeight = if (live) FontWeight.Bold else FontWeight.Normal,
                    color = if (live) Color.White else MaterialTheme.colorScheme.onSurface
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        when {
            live -> {
                Column(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                ) {
                    Text("● LISTENING", fontSize = 11.sp, letterSpacing = 2.sp, color = LiveRed)
                    Spacer(Modifier.height(12.dp))
                    val segment = liveSegment
                    if (segment != null) {
                        Text(
                            "${segment.bpm}", fontSize = 96.sp, fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground, lineHeight = 96.sp
                        )
                        Text(
                            "BPM · ${segment.timeSignature.label}", fontSize = 12.sp,
                            letterSpacing = 3.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            "—", fontSize = 96.sp, fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 96.sp
                        )
                        Text(
                            "Keep listening…", fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (liveError != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(liveError!!, fontSize = 12.sp, color = LiveRed)
                    }
                }
                val segment = liveSegment
                if (segment != null) {
                    UseBar("USE ${segment.bpm} BPM · ${segment.timeSignature.label}") {
                        onLiveChange(false)
                        onUse(segment)
                    }
                }
            }
            analyzing -> {
                Spacer(Modifier.weight(1f))
                Text(
                    "Analyzing…", fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.weight(1f))
            }
            error != null -> {
                Spacer(Modifier.weight(1f))
                Text(
                    error!!, fontSize = 13.sp, color = LiveRed,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                        .padding(horizontal = 16.dp)
                )
                Spacer(Modifier.weight(1f))
            }
            result != null -> {
                val segments = result!!.segments
                if (segments.isEmpty()) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        "No tempo found in this file.", fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.weight(1f))
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        segments.forEachIndexed { index, segment ->
                            val isSelected = index == selected
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else Color.Transparent
                                    )
                                    .clickable { selected = index }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${formatMs(segment.startMs)} – ${formatMs(segment.endMs)}",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        "${segment.bpm} BPM", fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        "Tempo ${confidenceLabel(segment.tempoConfidence)}",
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        segment.timeSignature.label, fontSize = 18.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        "Meter ${confidenceLabel(segment.meterConfidence)}",
                                        fontSize = 9.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                    val segment = segments[selected.coerceIn(0, segments.lastIndex)]
                    UseBar("USE ${segment.bpm} BPM · ${segment.timeSignature.label}") {
                        onUse(segment)
                    }
                }
            }
            else -> {
                Spacer(Modifier.weight(1f))
                Text(
                    if (liveError != null) liveError!!
                    else "Select a file, or LIVE to listen to a speaker.",
                    fontSize = 13.sp,
                    color = if (liveError != null) LiveRed
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun UseBar(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().height(52.dp)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

private fun confidenceLabel(confidence: RhythmConfidence): String = when (confidence) {
    RhythmConfidence.HIGH -> "high"
    RhythmConfidence.MEDIUM -> "medium"
    RhythmConfidence.LOW -> "low"
}

private fun formatMs(ms: Long): String {
    val totalSeconds = ms / 1_000L
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

private fun displayName(context: android.content.Context, uri: Uri): String {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0) cursor.getString(index)?.let { return it }
            }
        }
    return uri.lastPathSegment?.substringAfterLast('/') ?: "media"
}
