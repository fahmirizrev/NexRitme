package com.nexritme.app.ui.shell

import android.app.Activity
import android.os.SystemClock
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexritme.app.audio.GuideSoundMode
import com.nexritme.app.audio.MetronomeSoundMode
import com.nexritme.app.audio.PolyrhythmAudioOptions
import com.nexritme.app.RhythmAnalyzerActivity
import com.nexritme.app.audio.RhythmAudioEngine
import com.nexritme.app.audio.RhythmAudioOptions
import com.nexritme.app.audio.RhythmAudioTiming
import com.nexritme.app.audio.TimeSignature
import com.nexritme.app.TrainerMode
import com.nexritme.app.tempo.TapTempo
import com.nexritme.app.ui.audio.AudioControls
import com.nexritme.app.ui.audio.PolyrhythmAudioControls
import com.nexritme.app.ui.basic.SubdivisionSection
import com.nexritme.app.ui.drawer.AboutDialog
import com.nexritme.app.ui.drawer.DrawerTreeItem
import com.nexritme.app.ui.exercise.MyExerciseSection
import com.nexritme.app.ui.polyrhythm.PolyrhythmPracticeSection
import com.nexritme.app.ui.polyrhythm.PolyrhythmSection
import com.nexritme.app.ui.practice.PracticeSection
import com.nexritme.app.ui.tempo.TempoSection
import com.nexritme.app.ui.tempo.TrainerHeader
import com.nexritme.app.ui.update.UpdateHost
import kotlinx.coroutines.launch


@Composable
internal fun TrainerScreen(

    modifier: Modifier = Modifier
) {
    var trainerMode by remember {
        mutableStateOf(TrainerMode.BASIC)
    }

    val drawerState = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )
    val coroutineScope = rememberCoroutineScope()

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


    val context = LocalContext.current

    val rhythmAnalyzerLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts
                    .StartActivityForResult()
        ) { result ->
            if (
                result.resultCode ==
                Activity.RESULT_OK
            ) {
                result.data?.let { data ->
                    bpm =
                        data.getIntExtra(
                            RhythmAnalyzerActivity
                                .EXTRA_BPM,
                            bpm
                        )
                            .coerceIn(
                                40,
                                240
                            )

                    val numerator =
                        data.getIntExtra(
                            RhythmAnalyzerActivity
                                .EXTRA_NUMERATOR,
                            timeSignature
                                .numerator
                        )

                    val denominator =
                        data.getIntExtra(
                            RhythmAnalyzerActivity
                                .EXTRA_DENOMINATOR,
                            timeSignature
                                .denominator
                        )

                    if (
                        numerator in
                        TimeSignature
                            .MIN_NUMERATOR..
                        TimeSignature
                            .MAX_NUMERATOR &&
                        denominator in
                        TimeSignature
                            .SUPPORTED_DENOMINATORS
                    ) {
                        timeSignature =
                            TimeSignature(
                                numerator =
                                    numerator,
                                denominator =
                                    denominator
                            )
                    }
                }
            }
        }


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
        if (isRunning) {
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

    UpdateHost()

    ModalNavigationDrawer(
        drawerState = drawerState, drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.fillMaxWidth(0.55f)
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 24.dp,
                        vertical = 20.dp
                    )
                ) {
                    Text(
                        text = "NexRitme",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Rhythm Trainer",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal
                    )
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
                )

                Text(
                    text = "TRAINING",
                    modifier = Modifier.padding(
                        horizontal = 28.dp, vertical = 6.dp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )

                DrawerTreeItem(
                    branch = "├──",
                    label = "Basic",
                    selected = trainerMode == TrainerMode.BASIC,
                    onClick = {
                        if (trainerMode != TrainerMode.BASIC) {
                            isRunning = false
                            activeStep = -1
                            trainerMode = TrainerMode.BASIC
                        }

                        coroutineScope.launch {
                            drawerState.close()
                        }
                    })

                DrawerTreeItem(
                    branch = "├──",
                    label = "My Exercise",
                    selected =
                        trainerMode == TrainerMode.MY_EXERCISE,
                    onClick = {
                        if (
                            trainerMode !=
                            TrainerMode.MY_EXERCISE
                        ) {
                            isRunning = false
                            activeStep = -1
                            trainerMode =
                                TrainerMode.MY_EXERCISE
                            myExerciseSubdivision =
                                myExerciseSequence
                                    .firstOrNull() ?: 1
                            myExerciseMeasure = 1
                        }

                        coroutineScope.launch {
                            drawerState.close()
                        }
                    })

                DrawerTreeItem(
                    branch = "└──",
                    label = "Polyrhythm",
                    isLast = true,
                    selected =
                        trainerMode ==
                                TrainerMode.POLYRHYTHM,
                    onClick = {
                        if (
                            trainerMode !=
                            TrainerMode.POLYRHYTHM
                        ) {
                            isRunning = false
                            activeStep = -1
                            trainerMode =
                                TrainerMode.POLYRHYTHM
                        }

                        coroutineScope.launch {
                            drawerState.close()
                        }
                    })

                Spacer(
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = {
                        coroutineScope.launch {
                            drawerState.close()
                            showAboutDialog = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    contentPadding = PaddingValues(
                        horizontal = 28.dp
                    )
                ) {
                    Text(
                        text = "About",
                        modifier = Modifier.fillMaxWidth(),
                        color =
                            MaterialTheme.colorScheme
                                .onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }) {
        Column(
            modifier = modifier.fillMaxSize().padding(
                horizontal = 20.dp, vertical = 14.dp
            )
        ) {
            TrainerHeader(
                currentMode = trainerMode, onMenuClick = {
                    coroutineScope.launch {
                        drawerState.open()
                    }
                })

            Spacer(modifier = Modifier.height(12.dp))

            TempoSection(
                bpm = bpm,
                timeSignature = timeSignature,
                tapCount = tapSession.tapCount,
                onBpmChange = { bpm = it.coerceIn(40, 240) },
                onTimeSignatureChange = { selectedTimeSignature ->
                    timeSignature = selectedTimeSignature
                },
                onOpenTapTempo = {
                    tapSession = TapTempo.Session()
                },
                onTap = {
                    val updatedSession =
                        TapTempo.registerTap(
                            session = tapSession,
                            timestampMillis =
                                SystemClock.uptimeMillis()
                        )

                    tapSession = updatedSession

                    TapTempo.bpmForSession(updatedSession)
                        ?.let { tappedBpm ->
                            bpm = tappedBpm
                        }
                })


            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            when (trainerMode) {
                TrainerMode.BASIC -> {
                    SubdivisionSection(
                        selectedSubdivision = subdivision,
                        onSubdivisionSelected = {
                            subdivision = it
                        }
                    )
                }

                TrainerMode.MY_EXERCISE -> {
                    MyExerciseSection(
                        selectedSubdivisions =
                            myExerciseSubdivisions,
                        currentSubdivision =
                            myExerciseSubdivision,
                        currentMeasure =
                            myExerciseMeasure,
                        measuresPerSubdivision =
                            myExerciseMeasuresPerSubdivision,
                        isRunning = isRunning,
                        onSubdivisionToggle = { selectedSubdivision ->
                            val updatedSubdivisions =
                                if (
                                    selectedSubdivision in
                                    myExerciseSubdivisions
                                ) {
                                    myExerciseSubdivisions -
                                            selectedSubdivision
                                } else {
                                    myExerciseSubdivisions +
                                            selectedSubdivision
                                }

                            myExerciseSubdivisions =
                                updatedSubdivisions

                            if (!isRunning) {
                                myExerciseSubdivision =
                                    updatedSubdivisions
                                        .minOrNull() ?: 1
                            }
                        },
                        onMeasuresChange = { measures ->
                            myExerciseMeasuresPerSubdivision =
                                measures.coerceIn(1, 8)
                        }
                    )
                }

                TrainerMode.POLYRHYTHM -> {
                    PolyrhythmSection(
                        layerA = polyrhythmLayerA,
                        layerB = polyrhythmLayerB,
                        isRunning = isRunning,
                        onLayerAChange = {
                            polyrhythmLayerA =
                                it.coerceIn(2, 8)
                        },
                        onLayerBChange = {
                            polyrhythmLayerB =
                                it.coerceIn(2, 8)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (
                trainerMode ==
                TrainerMode.POLYRHYTHM
            ) {
                PolyrhythmPracticeSection(
                    layerA = polyrhythmLayerA,
                    layerB = polyrhythmLayerB,
                    activeLayerA =
                        activePolyrhythmLayerA,
                    activeLayerB =
                        activePolyrhythmLayerB,
                    timeSignature =
                        timeSignature,
                    currentBeatIndex =
                        currentBeatIndex,
                    isRunning = isRunning,
                    modifier =
                        Modifier.weight(1f)
                )
            } else {
                PracticeSection(
                    subdivision =
                        displayedSubdivision,
                    activeStep = activeStep,
                    timeSignature =
                        timeSignature,
                    currentBeatIndex =
                        currentBeatIndex,
                    modifier =
                        Modifier.weight(1f)
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (
                trainerMode ==
                TrainerMode.POLYRHYTHM
            ) {
                PolyrhythmAudioControls(
                    metronomeEnabled =
                        polyrhythmMetronomeEnabled,
                    layerAEnabled =
                        polyrhythmLayerAEnabled,
                    layerBEnabled =
                        polyrhythmLayerBEnabled,
                    onMetronomeChanged = {
                        polyrhythmMetronomeEnabled =
                            it
                    },
                    onLayerAChanged = {
                        polyrhythmLayerAEnabled =
                            it
                    },
                    onLayerBChanged = {
                        polyrhythmLayerBEnabled =
                            it
                    }
                )
            } else {
                AudioControls(
                    metronomeEnabled =
                        metronomeEnabled,
                    metronomeSound =
                        metronomeSound,
                    onMetronomeChanged = {
                        metronomeEnabled = it
                    },
                    onMetronomeSoundChanged = {
                        metronomeSound = it
                    },
                    guideEnabled = guideEnabled,
                    guideSound = guideSound,
                    onGuideChanged = {
                        guideEnabled = it
                    },
                    onGuideSoundChanged = {
                        guideSound = it
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (isRunning) {
                        isRunning = false
                    } else {
                        when (trainerMode) {
                            TrainerMode.BASIC -> {
                                Unit
                            }

                            TrainerMode.MY_EXERCISE -> {
                                myExerciseSubdivision =
                                    myExerciseSequence
                                        .firstOrNull() ?: 1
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
                enabled =
                    trainerMode != TrainerMode.MY_EXERCISE ||
                            myExerciseSequence.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = when {
                        isRunning -> {
                            "■  STOP"
                        }

                        trainerMode ==
                                TrainerMode.MY_EXERCISE -> {
                            "▶  START MY EXERCISE"
                        }

                        trainerMode ==
                                TrainerMode.POLYRHYTHM -> {
                            "▶  START POLYRHYTHM"
                        }

                        else -> {
                            "▶  START PRACTICE"
                        }
                    }, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp
                )
            }
        }
    }
}
