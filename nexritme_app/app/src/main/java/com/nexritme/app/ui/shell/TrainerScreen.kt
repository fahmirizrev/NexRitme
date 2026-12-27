package com.nexritme.app.ui.shell

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexritme.app.audio.GuideSoundMode
import com.nexritme.app.audio.MetronomeSoundMode
import com.nexritme.app.audio.PolyrhythmAudioOptions
import com.nexritme.app.audio.RhythmAudioEngine
import com.nexritme.app.audio.RhythmAudioOptions
import com.nexritme.app.audio.RhythmAudioTiming
import com.nexritme.app.audio.TimeSignature
import com.nexritme.app.TrainerMode
import com.nexritme.app.tempo.TapTempo
import com.nexritme.app.ui.analyzer.AnalyzerSection
import com.nexritme.app.ui.analyzer.LiveRed
import com.nexritme.app.ui.drawer.AboutDialog
import com.nexritme.app.ui.polyrhythm.PolyrhythmPracticeSection
import com.nexritme.app.ui.practice.PracticeSection
import com.nexritme.app.ui.settings.SettingsDialog
import com.nexritme.app.ui.tempo.TapTempoDialog
import com.nexritme.app.ui.update.UpdateHost
import kotlin.math.roundToInt


@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TrainerScreen(
    themeName: String,
    onThemeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var trainerMode by remember {
        mutableStateOf(TrainerMode.BASIC)
    }

    var bpm by remember { mutableIntStateOf(60) }
    var tapSession by remember { mutableStateOf(TapTempo.Session()) }
    var subdivision by remember { mutableIntStateOf(2) }
    var timeSignature by remember { mutableStateOf(TimeSignature.FOUR_FOUR) }

    var myExerciseSubdivisions by remember {
        mutableStateOf(
            setOf(1, 2, 3, 4)
        )
    }
    var myExerciseMeasuresPerSubdivision by remember {
        mutableIntStateOf(2)
    }
    var myExerciseSubdivision by remember {
        mutableIntStateOf(1)
    }
    var myExerciseMeasure by remember {
        mutableIntStateOf(1)
    }

    var polyrhythmLayerA by remember {
        mutableIntStateOf(3)
    }

    var polyrhythmLayerB by remember {
        mutableIntStateOf(2)
    }

    var polyrhythmMetronomeEnabled by remember {
        mutableStateOf(true)
    }

    var polyrhythmLayerAEnabled by remember {
        mutableStateOf(true)
    }

    var polyrhythmLayerBEnabled by remember {
        mutableStateOf(true)
    }

    var activePolyrhythmLayerA by remember {
        mutableIntStateOf(-1)
    }

    var activePolyrhythmLayerB by remember {
        mutableIntStateOf(-1)
    }

    var metronomeEnabled by remember { mutableStateOf(true) }

    var metronomeSound by remember { mutableStateOf(MetronomeSoundMode.CLICK) }

    var guideEnabled by remember { mutableStateOf(true) }
    var guideSound by remember { mutableStateOf(GuideSoundMode.WOOD) }

    var isRunning by remember { mutableStateOf(false) }
    var activeStep by remember { mutableIntStateOf(-1) }
    var currentBeatIndex by remember { mutableIntStateOf(-1) }

    var showAboutDialog by remember {
        mutableStateOf(false)
    }
    var showSettings by remember { mutableStateOf(false) }
    var showTapTempo by remember { mutableStateOf(false) }
    var analyzerLive by remember { mutableStateOf(false) }


    val context = LocalContext.current

    val audioEngine = remember(context) {
        RhythmAudioEngine(
            context.applicationContext
        )
    }

    val audioOptions = RhythmAudioOptions(
        metronomeEnabled = metronomeEnabled,
        metronomeSound = metronomeSound,
        guideEnabled = guideEnabled,
        guideSound = guideSound
    )

    val polyrhythmAudioOptions =
        PolyrhythmAudioOptions(
            metronomeEnabled =
                polyrhythmMetronomeEnabled,
            layerAEnabled =
                polyrhythmLayerAEnabled,
            layerBEnabled =
                polyrhythmLayerBEnabled
        )

    val currentBpm by rememberUpdatedState(bpm)

    val myExerciseSequence =
        myExerciseSubdivisions
            .toList()
            .sorted()

    val displayedSubdivision =
        when (trainerMode) {
            TrainerMode.BASIC -> {
                subdivision
            }

            TrainerMode.MY_EXERCISE -> {
                myExerciseSubdivision
            }

            TrainerMode.POLYRHYTHM -> {
                1
            }

            TrainerMode.ANALYZER -> {
                subdivision
            }
        }

    DisposableEffect(audioEngine) {

        onDispose {
            audioEngine.release()
        }
    }

    LaunchedEffect(
        audioEngine, audioOptions
    ) {
        audioEngine.updateOptions(
            audioOptions
        )
    }

    LaunchedEffect(
        audioEngine,
        polyrhythmAudioOptions
    ) {
        audioEngine.updatePolyrhythmOptions(
            polyrhythmAudioOptions
        )
    }

    LaunchedEffect(
        audioEngine, bpm
    ) {
        audioEngine.updateBpm(bpm)
    }

    LaunchedEffect(
        audioEngine,
        isRunning,
        trainerMode,
        subdivision,
        timeSignature,
        myExerciseSubdivisions,
        myExerciseMeasuresPerSubdivision,
        polyrhythmLayerA,
        polyrhythmLayerB
    ) {
        if (isRunning && trainerMode != TrainerMode.ANALYZER) {
            if (
                trainerMode ==
                TrainerMode.POLYRHYTHM
            ) {
                audioEngine.startPolyrhythm(
                    bpm = bpm,
                    layerA = polyrhythmLayerA,
                    layerB = polyrhythmLayerB,
                    timeSignature = timeSignature,
                    initialOptions =
                        polyrhythmAudioOptions
                )
            } else {
                audioEngine.start(
                    bpm = bpm,
                    subdivision =
                        when (trainerMode) {
                            TrainerMode.BASIC -> {
                                subdivision
                            }

                            TrainerMode.MY_EXERCISE -> {
                                myExerciseSequence
                                    .firstOrNull() ?: 1
                            }

                            TrainerMode.POLYRHYTHM -> {
                                1
                            }

                            TrainerMode.ANALYZER -> {
                                subdivision
                            }
                        },
                    timeSignature =
                        timeSignature,
                    initialOptions =
                        audioOptions,
                    exerciseMeasuresPerSubdivision =
                        when (trainerMode) {
                            TrainerMode.BASIC -> {
                                null
                            }

                            TrainerMode.MY_EXERCISE -> {
                                myExerciseMeasuresPerSubdivision
                            }

                            TrainerMode.POLYRHYTHM -> {
                                null
                            }

                            TrainerMode.ANALYZER -> {
                                null
                            }
                        },
                    exerciseSequence =
                        if (
                            trainerMode ==
                            TrainerMode.MY_EXERCISE
                        ) {
                            myExerciseSequence
                        } else {
                            null
                        }
                )
            }
        } else {
            audioEngine.stop()
        }
    }


    LaunchedEffect(
        isRunning,
        trainerMode,
        subdivision,
        timeSignature,
        polyrhythmLayerA,
        polyrhythmLayerB
    ) {
        if (!isRunning) {
            activeStep = -1
            activePolyrhythmLayerA = -1
            activePolyrhythmLayerB = -1
            currentBeatIndex = -1
            return@LaunchedEffect
        }

        activeStep =
            if (
                trainerMode ==
                TrainerMode.POLYRHYTHM
            ) {
                -1
            } else {
                0
            }

        activePolyrhythmLayerA =
            if (
                trainerMode ==
                TrainerMode.POLYRHYTHM
            ) {
                0
            } else {
                -1
            }

        activePolyrhythmLayerB =
            if (
                trainerMode ==
                TrainerMode.POLYRHYTHM
            ) {
                0
            } else {
                -1
            }

        currentBeatIndex = 0


        var visualSubdivision =
            when (trainerMode) {
                TrainerMode.BASIC -> {
                    subdivision
                }

                TrainerMode.MY_EXERCISE -> {
                    myExerciseSequence.firstOrNull() ?: 1
                }

                TrainerMode.POLYRHYTHM -> {
                    1
                }

                TrainerMode.ANALYZER -> {
                    subdivision
                }
            }

        if (trainerMode == TrainerMode.MY_EXERCISE) {
            myExerciseSubdivision =
                myExerciseSequence.firstOrNull() ?: 1
            myExerciseMeasure = 1
        }

        var beatDurationNanos =
            RhythmAudioTiming.beatDurationNanos(
                bpm = currentBpm,
                denominator =
                    timeSignature.denominator
            )

        var beatStartTimeNanos = withFrameNanos { it }

        while (true) {
            withFrameNanos { frameTimeNanos ->
                val playbackState = audioEngine.playbackState()

                currentBeatIndex = playbackState.beatIndex

                if (
                    trainerMode == TrainerMode.MY_EXERCISE &&
                    playbackState.exerciseMeasure != null
                ) {
                    myExerciseSubdivision =
                        playbackState.subdivision

                    myExerciseMeasure =
                        playbackState.exerciseMeasure

                    if (
                        playbackState.subdivision !=
                        visualSubdivision
                    ) {
                        visualSubdivision =
                            playbackState.subdivision

                        beatStartTimeNanos =
                            frameTimeNanos

                        beatDurationNanos =
                            60_000_000_000L / currentBpm

                        activeStep = 0

                        return@withFrameNanos
                    }
                }

                var elapsedInBeat =
                    frameTimeNanos - beatStartTimeNanos

                while (elapsedInBeat >= beatDurationNanos) {
                    beatStartTimeNanos += beatDurationNanos

                    beatDurationNanos =
                        RhythmAudioTiming
                            .beatDurationNanos(
                                bpm = currentBpm,
                                denominator =
                                    timeSignature
                                        .denominator
                            )

                    elapsedInBeat =
                        frameTimeNanos -
                                beatStartTimeNanos
                }

                if (
                    trainerMode ==
                    TrainerMode.POLYRHYTHM
                ) {
                    activeStep = -1

                    activePolyrhythmLayerA =
                        (
                                elapsedInBeat *
                                        polyrhythmLayerA /
                                        beatDurationNanos
                                )
                            .toInt()
                            .coerceIn(
                                0,
                                polyrhythmLayerA - 1
                            )

                    activePolyrhythmLayerB =
                        (
                                elapsedInBeat *
                                        polyrhythmLayerB /
                                        beatDurationNanos
                                )
                            .toInt()
                            .coerceIn(
                                0,
                                polyrhythmLayerB - 1
                            )
                } else {
                    activePolyrhythmLayerA = -1
                    activePolyrhythmLayerB = -1

                    activeStep =
                        (
                                elapsedInBeat *
                                        visualSubdivision /
                                        beatDurationNanos
                                )
                            .toInt()
                            .coerceIn(
                                0,
                                visualSubdivision - 1
                            )
                }
            }
        }
    }

    AboutDialog(
        showAboutDialog = showAboutDialog,
        onDismissRequest = { showAboutDialog = false }
    )

    if (showSettings) {
        SettingsDialog(
            themeName = themeName,
            onThemeChange = onThemeChange,
            onAboutClick = {
                showSettings = false
                showAboutDialog = true
            },
            onDismiss = { showSettings = false }
        )
    }

    if (showTapTempo) {
        TapTempoDialog(
            bpm = bpm,
            tapCount = tapSession.tapCount,
            onTap = {
                val updatedSession = TapTempo.registerTap(
                    session = tapSession,
                    timestampMillis = SystemClock.uptimeMillis()
                )
                tapSession = updatedSession
                TapTempo.bpmForSession(updatedSession)?.let { bpm = it }
            },
            onDismissRequest = { showTapTempo = false }
        )
    }

    UpdateHost(isPlaying = isRunning)

    Column(
        modifier = modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // Header full width, edge to edge: gear, title, time signature.
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "⚙", fontSize = 20.sp, color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.clickable { showSettings = true }.padding(end = 8.dp)
            )
            Text(
                "NexRitme", fontSize = 18.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            TimeSignatureCell(timeSignature) { timeSignature = it }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        // Subdivision strip, edge to edge; hidden in Polyrhythm and Analyzer.
        if (trainerMode == TrainerMode.BASIC || trainerMode == TrainerMode.MY_EXERCISE) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (n in 1..8) {
                    val selected = if (trainerMode == TrainerMode.MY_EXERCISE) {
                        n in myExerciseSubdivisions
                    } else {
                        n == subdivision
                    }
                    val nowPlaying = trainerMode == TrainerMode.MY_EXERCISE &&
                        isRunning && n == myExerciseSubdivision
                    Box(
                        modifier = Modifier.weight(1f).height(46.dp)
                            .background(
                                when {
                                    nowPlaying -> MaterialTheme.colorScheme.primary
                                    selected -> MaterialTheme.colorScheme.primaryContainer
                                    else -> Color.Transparent
                                }
                            )
                            .clickable {
                                if (trainerMode == TrainerMode.MY_EXERCISE) {
                                    val updated = if (n in myExerciseSubdivisions) {
                                        (myExerciseSubdivisions - n).ifEmpty { setOf(n) }
                                    } else {
                                        myExerciseSubdivisions + n
                                    }
                                    myExerciseSubdivisions = updated
                                    if (!isRunning) {
                                        myExerciseSubdivision = updated.minOrNull() ?: 1
                                    }
                                } else {
                                    subdivision = n
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "$n", fontSize = 15.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                nowPlaying -> MaterialTheme.colorScheme.onPrimary
                                selected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    if (n < 8) {
                        Box(
                            Modifier.width(1.dp).height(46.dp)
                                .background(MaterialTheme.colorScheme.outlineVariant)
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            if (trainerMode == TrainerMode.MY_EXERCISE) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    ControlCell("−", Modifier.weight(1f)) {
                        myExerciseMeasuresPerSubdivision =
                            (myExerciseMeasuresPerSubdivision - 1).coerceAtLeast(1)
                    }
                    CellDivider()
                    Box(
                        Modifier.weight(2f).height(50.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "$myExerciseMeasuresPerSubdivision measures each",
                            fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    CellDivider()
                    ControlCell("+", Modifier.weight(1f)) {
                        myExerciseMeasuresPerSubdivision =
                            (myExerciseMeasuresPerSubdivision + 1).coerceAtMost(8)
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }

        if (trainerMode == TrainerMode.ANALYZER) {
            AnalyzerSection(
                live = analyzerLive,
                onLiveChange = { analyzerLive = it },
                onUse = { segment ->
                    bpm = segment.bpm.coerceIn(40, 240)
                    timeSignature = segment.timeSignature
                    trainerMode = TrainerMode.BASIC
                }
            )
        } else {
            // Hero: the metronome number is the main focus; in Polyrhythm
            // the ratio is the hero and BPM sits below it.
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (trainerMode == TrainerMode.POLYRHYTHM) {
                    Text(
                        "$polyrhythmLayerA : $polyrhythmLayerB", fontSize = 96.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground, lineHeight = 96.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "−", fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable {
                                    polyrhythmLayerA = (polyrhythmLayerA - 1).coerceAtLeast(2)
                                }
                                .padding(horizontal = 10.dp)
                        )
                        Text(
                            "Layer A", fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "+", fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable {
                                    polyrhythmLayerA = (polyrhythmLayerA + 1).coerceAtMost(8)
                                }
                                .padding(horizontal = 10.dp)
                        )
                        Spacer(Modifier.width(24.dp))
                        Text(
                            "−", fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable {
                                    polyrhythmLayerB = (polyrhythmLayerB - 1).coerceAtLeast(2)
                                }
                                .padding(horizontal = 10.dp)
                        )
                        Text(
                            "Layer B", fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "+", fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .clickable {
                                    polyrhythmLayerB = (polyrhythmLayerB + 1).coerceAtMost(8)
                                }
                                .padding(horizontal = 10.dp)
                        )
                    }
                    Spacer(Modifier.height(18.dp))
                }
                Text(
                    "$bpm",
                    fontSize = if (trainerMode == TrainerMode.POLYRHYTHM) 44.sp else 120.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    lineHeight = if (trainerMode == TrainerMode.POLYRHYTHM) 44.sp else 120.sp,
                    modifier = Modifier.clickable {
                        tapSession = TapTempo.Session()
                        showTapTempo = true
                    }
                )
                Text(
                    "BPM", fontSize = 12.sp, letterSpacing = 3.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "TAP TEMPO", fontSize = 11.sp, letterSpacing = 2.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        tapSession = TapTempo.Session()
                        showTapTempo = true
                    }
                )
            }

            if (trainerMode == TrainerMode.POLYRHYTHM) {
                PolyrhythmPracticeSection(
                    layerA = polyrhythmLayerA,
                    layerB = polyrhythmLayerB,
                    activeLayerA = activePolyrhythmLayerA,
                    activeLayerB = activePolyrhythmLayerB,
                    timeSignature = timeSignature,
                    currentBeatIndex = currentBeatIndex,
                    isRunning = isRunning,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else {
                PracticeSection(
                    subdivision = displayedSubdivision,
                    activeStep = activeStep,
                    timeSignature = timeSignature,
                    currentBeatIndex = currentBeatIndex,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Tempo slider, full bleed, square thumb and track.
            val haptic = LocalHapticFeedback.current
            Slider(
                value = bpm.toFloat(),
                onValueChange = { raw ->
                    val snapped = ((raw / 5f).roundToInt() * 5).coerceIn(40, 240)
                    if (snapped != bpm) {
                        haptic.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
                        bpm = snapped
                    }
                },
                valueRange = 40f..240f,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                    inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
                ),
                thumb = {
                    Box(
                        Modifier.width(10.dp).height(22.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                },
                track = { state ->
                    val fraction = (state.value - 40f) / 200f
                    Box(
                        Modifier.fillMaxWidth().height(4.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Box(
                            Modifier.fillMaxWidth(fraction).height(4.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                                )
                        )
                    }
                }
            )

            // Control bar: no switches; None lives inside the dropdowns and
            // is disabled when the other side is already None.
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(modifier = Modifier.fillMaxWidth()) {
                ControlCell("−", Modifier.weight(1f)) { bpm = (bpm - 1).coerceAtLeast(40) }
                CellDivider()
                if (trainerMode == TrainerMode.POLYRHYTHM) {
                    SoundCell(
                        label = if (polyrhythmMetronomeEnabled) "Click" else "None",
                        options = listOf("Click", "None"),
                        noneDisabled = !polyrhythmLayerAEnabled && !polyrhythmLayerBEnabled,
                        modifier = Modifier.weight(1.2f)
                    ) { polyrhythmMetronomeEnabled = it != "None" }
                    CellDivider()
                    SoundCell(
                        label = if (polyrhythmLayerAEnabled) "Wood" else "None",
                        options = listOf("Wood", "None"),
                        noneDisabled = !polyrhythmMetronomeEnabled && !polyrhythmLayerBEnabled,
                        modifier = Modifier.weight(1.2f)
                    ) { polyrhythmLayerAEnabled = it != "None" }
                    CellDivider()
                    SoundCell(
                        label = if (polyrhythmLayerBEnabled) "Block" else "None",
                        options = listOf("Block", "None"),
                        noneDisabled = !polyrhythmMetronomeEnabled && !polyrhythmLayerAEnabled,
                        modifier = Modifier.weight(1.2f)
                    ) { polyrhythmLayerBEnabled = it != "None" }
                } else {
                    SoundCell(
                        label = if (metronomeEnabled) metronomeSound.label else "None",
                        options = MetronomeSoundMode.entries.map { it.label } + "None",
                        noneDisabled = !guideEnabled,
                        modifier = Modifier.weight(1.6f)
                    ) { selected ->
                        if (selected == "None") {
                            metronomeEnabled = false
                        } else {
                            metronomeEnabled = true
                            metronomeSound = MetronomeSoundMode.entries
                                .first { it.label == selected }
                        }
                    }
                    CellDivider()
                    SoundCell(
                        label = if (guideEnabled) guideSound.label else "None",
                        options = GuideSoundMode.entries.map { it.label } + "None",
                        noneDisabled = !metronomeEnabled,
                        modifier = Modifier.weight(1.6f)
                    ) { selected ->
                        if (selected == "None") {
                            guideEnabled = false
                        } else {
                            guideEnabled = true
                            guideSound = GuideSoundMode.entries
                                .first { it.label == selected }
                        }
                    }
                }
                CellDivider()
                ControlCell("+", Modifier.weight(1f)) { bpm = (bpm + 1).coerceAtMost(240) }
            }

            // START bar.
            Box(
                modifier = Modifier.fillMaxWidth().height(58.dp)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable {
                        if (isRunning) {
                            isRunning = false
                        } else {
                            when (trainerMode) {
                                TrainerMode.BASIC, TrainerMode.ANALYZER -> Unit
                                TrainerMode.MY_EXERCISE -> {
                                    myExerciseSubdivision =
                                        myExerciseSequence.firstOrNull() ?: 1
                                    myExerciseMeasure = 1
                                }
                                TrainerMode.POLYRHYTHM -> {
                                    activePolyrhythmLayerA = 0
                                    activePolyrhythmLayerB = 0
                                }
                            }
                            isRunning = true
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isRunning) "■ STOP" else "▶ START", fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        // Bottom bar.
        Row(
            modifier = Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .navigationBarsPadding()
        ) {
            for (mode in TrainerMode.entries) {
                val selected = mode == trainerMode
                val liveTab = analyzerLive && mode == TrainerMode.ANALYZER
                Column(
                    modifier = Modifier.weight(1f)
                        .clickable {
                            if (mode != trainerMode) {
                                isRunning = false
                                activeStep = -1
                                if (mode == TrainerMode.MY_EXERCISE) {
                                    myExerciseSubdivision =
                                        myExerciseSequence.firstOrNull() ?: 1
                                    myExerciseMeasure = 1
                                }
                                trainerMode = mode
                            }
                        }
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.width(28.dp).height(2.dp).background(
                            when {
                                liveTab -> LiveRed
                                selected -> MaterialTheme.colorScheme.primary
                                else -> Color.Transparent
                            }
                        )
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        mode.label, fontSize = 13.sp,
                        fontWeight = if (selected || liveTab) FontWeight.Bold
                        else FontWeight.Medium,
                        color = when {
                            liveTab -> LiveRed
                            selected -> MaterialTheme.colorScheme.onBackground
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeSignatureCell(
    timeSignature: TimeSignature,
    onSelect: (TimeSignature) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        Text(
            "${timeSignature.label} ▾", fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.clickable { expanded = true }.padding(start = 8.dp)
        )
        DropdownMenu(
            expanded = expanded,
            containerColor = MaterialTheme.colorScheme.background,
            onDismissRequest = { expanded = false }
        ) {
            Text(
                "Numerator", fontSize = 11.sp, letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            for (n in TimeSignature.MIN_NUMERATOR..TimeSignature.MAX_NUMERATOR) {
                DropdownMenuItem(
                    text = { Text("$n/${timeSignature.denominator}") },
                    onClick = {
                        onSelect(TimeSignature(n, timeSignature.denominator))
                        expanded = false
                    }
                )
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                "Denominator", fontSize = 11.sp, letterSpacing = 1.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            for (d in TimeSignature.SUPPORTED_DENOMINATORS) {
                DropdownMenuItem(
                    text = { Text("${timeSignature.numerator}/$d") },
                    onClick = {
                        onSelect(TimeSignature(timeSignature.numerator, d))
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SoundCell(
    label: String,
    options: List<String>,
    noneDisabled: Boolean,
    modifier: Modifier,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier.height(50.dp)) {
        Box(
            Modifier.fillMaxSize().clickable { expanded = true },
            contentAlignment = Alignment.Center
        ) {
            Text(
                "$label ▾", fontSize = 14.sp,
                color = if (label == "None") {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
        DropdownMenu(
            expanded = expanded,
            containerColor = MaterialTheme.colorScheme.background,
            onDismissRequest = { expanded = false }
        ) {
            for (option in options) {
                DropdownMenuItem(
                    text = { Text(option) },
                    enabled = !(option == "None" && noneDisabled),
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun ControlCell(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(50.dp).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun CellDivider() {
    Box(
        Modifier.width(1.dp).height(50.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}
