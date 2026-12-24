package com.nexrhythm.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.roundToInt

internal class RhythmAudioEngine(
    context: Context
) {
    private val sampleBank = SampleBank(context.resources)

    private val options = AtomicReference(
        RhythmAudioOptions(
            metronomeEnabled = true,
            metronomeSound = MetronomeSoundMode.CLICK,
            guideEnabled = true,
            guideSound = GuideSoundMode.WOOD
        )
    )

    private val polyrhythmOptions = AtomicReference(
        PolyrhythmAudioOptions(
            metronomeEnabled = true,
            layerAEnabled = true,
            layerBEnabled = true
        )
    )

    private val generation = AtomicInteger(0)
    private val currentBpm = AtomicInteger(60)

    private val playbackState = AtomicReference(
        RhythmPlaybackState(
            subdivision = 2,
            beatIndex = 0,
            exerciseMeasure = null,
            exerciseDirection = null,
            exerciseComplete = false
        )
    )


    @Volatile
    private var worker: Thread? = null


    @Volatile
    private var currentTrack: AudioTrack? = null

    fun updateOptions(
        newOptions: RhythmAudioOptions
    ) {
        options.set(newOptions)
    }

    fun updatePolyrhythmOptions(
        newOptions: PolyrhythmAudioOptions
    ) {
        polyrhythmOptions.set(newOptions)
    }

    fun updateBpm(
        bpm: Int
    ) {
        currentBpm.set(
            bpm.coerceAtLeast(1)
        )
    }

    fun playbackState(): RhythmPlaybackState {
        return playbackState.get()
    }

    @Synchronized
    fun start(
        bpm: Int,
        subdivision: Int,
        timeSignature: TimeSignature,
        initialOptions: RhythmAudioOptions,
        exerciseMeasuresPerSubdivision: Int? = null,
        exerciseSequence: List<Int>? = null
    ) {
        stopLocked()

        currentBpm.set(
            bpm.coerceAtLeast(1)
        )

        options.set(initialOptions)

        val customExerciseSequence =
            exerciseSequence
                ?.map {
                    it.coerceIn(1, 8)
                }
                ?.distinct()
                ?.sorted()

        if (
            exerciseSequence != null &&
            customExerciseSequence.isNullOrEmpty()
        ) {
            return
        }

        val initialSubdivision =
            customExerciseSequence
                ?.first()
                ?: subdivision.coerceIn(1, 8)

        playbackState.set(
            RhythmPlaybackState(
                subdivision = initialSubdivision,
                beatIndex = 0,
                exerciseMeasure =
                    if (
                        exerciseMeasuresPerSubdivision !=
                        null
                    ) {
                        1
                    } else {
                        null
                    },
                exerciseDirection =
                    if (
                        exerciseMeasuresPerSubdivision !=
                        null &&
                        customExerciseSequence == null
                    ) {
                        ExerciseDirection.ASCENDING
                    } else {
                        null
                    },
                exerciseComplete = false
            )
        )


        val runId = generation.incrementAndGet()

        worker = Thread(
            {
                renderLoop(
                    runId = runId,
                    subdivision = initialSubdivision,
                    timeSignature = timeSignature,
                    exerciseMeasuresPerSubdivision =
                        exerciseMeasuresPerSubdivision,
                    exerciseSequence =
                        customExerciseSequence
                )
            },
            "NexRhythmAudio"
        ).apply {
            priority = Thread.MAX_PRIORITY
            start()
        }
    }


    @Synchronized
    fun startPolyrhythm(
        bpm: Int,
        layerA: Int,
        layerB: Int,
        timeSignature: TimeSignature,
        initialOptions: PolyrhythmAudioOptions
    ) {
        stopLocked()

        currentBpm.set(
            bpm.coerceAtLeast(1)
        )

        val safeLayerA =
            layerA.coerceIn(2, 8)

        val safeLayerB =
            layerB.coerceIn(2, 8)

        polyrhythmOptions.set(
            initialOptions
        )

        playbackState.set(
            RhythmPlaybackState(
                subdivision = 1,
                beatIndex = 0,
                exerciseMeasure = null,
                exerciseDirection = null,
                exerciseComplete = false
            )
        )

        val runId =
            generation.incrementAndGet()

        worker = Thread(
            {
                renderPolyrhythmLoop(
                    runId = runId,
                    layerA = safeLayerA,
                    layerB = safeLayerB,
                    timeSignature = timeSignature
                )
            },
            "NexRhythmPolyrhythmAudio"
        ).apply {
            priority = Thread.MAX_PRIORITY
            start()
        }
    }

    @Synchronized
    fun stop() {
        stopLocked()
    }

    fun release() {
        stop()
    }

    private fun stopLocked() {
        generation.incrementAndGet()

        worker?.interrupt()

        currentTrack?.let { track ->
            runCatching {
                track.pause()
            }

            runCatching {
                track.flush()
            }

            runCatching {
                track.stop()
            }
        }

        worker = null
    }

    private fun renderLoop(
        runId: Int,
        subdivision: Int,
        timeSignature: TimeSignature,
        exerciseMeasuresPerSubdivision: Int?,
        exerciseSequence: List<Int>?
    ) {
        val exerciseMeasures =
            exerciseMeasuresPerSubdivision
                ?.coerceAtLeast(1)

        val customExerciseSequence =
            exerciseSequence

        var currentSubdivision =
            subdivision.coerceIn(1, 8)

        var exerciseMeasure = 1

        var exerciseDirection =
            ExerciseDirection.ASCENDING

        var guideSyllables =

            syllablesFor(currentSubdivision).map { syllable ->
                sampleBank.syllables.getValue(syllable)
            }

        val maxSampleFrames = sampleBank.maxSampleFrames

        val carry = IntArray(maxSampleFrames)
        val writeBuffer = ShortArray(WRITE_CHUNK_FRAMES)

        var beatIndex = 0

        playbackState.set(
            RhythmPlaybackState(
                subdivision = currentSubdivision,
                beatIndex = beatIndex,
                exerciseMeasure =
                    if (exerciseMeasures != null) {
                        exerciseMeasure
                    } else {
                        null
                    },
                exerciseDirection =
                    if (
                        exerciseMeasures != null &&
                        customExerciseSequence == null
                    ) {
                        exerciseDirection
                    } else {
                        null
                    },
                exerciseComplete = false
            )
        )

        val track = createAudioTrack()

        currentTrack = track

        try {
            if (!isCurrent(runId)) {
                return
            }

            track.play()

            while (isCurrent(runId)) {
                val beatFrames =
                    RhythmAudioTiming.beatFrames(
                        bpm = currentBpm.get(),
                        denominator =
                            timeSignature.denominator
                    )

                val subdivisionOffsets =
                    RhythmAudioTiming.subdivisionOffsets(
                        beatFrames = beatFrames,
                        subdivision = currentSubdivision
                    )

                val mixBuffer = IntArray(
                    beatFrames + maxSampleFrames
                )

                carry.copyInto(
                    destination = mixBuffer
                )

                val currentOptions = options.get()

                if (currentOptions.metronomeEnabled) {
                    val beatSample =
                        when (currentOptions.metronomeSound) {
                            MetronomeSoundMode.CLICK ->
                                if (beatIndex == 0) {
                                    sampleBank.beatAccent
                                } else {
                                    sampleBank.beatClick
                                }

                            MetronomeSoundMode.VOICE_COUNT ->
                                sampleBank.counts
                                    .getOrNull(beatIndex)
                                    ?: sampleBank.beatClick
                        }

                    mixSample(
                        target = mixBuffer,
                        startFrame = 0,
                        sample = beatSample,
                        gain = BEAT_GAIN
                    )
                }

                if (currentOptions.guideEnabled) {
                    subdivisionOffsets.forEachIndexed { step, startFrame ->
                        val guideSample =
                            when (currentOptions.guideSound) {
                                GuideSoundMode.WOOD ->
                                    sampleBank.guideWood

                                GuideSoundMode.SNARE ->
                                    sampleBank.guideSnare

                                GuideSoundMode.SYLLABLES ->
                                    guideSyllables[step]
                            }

                        mixSample(
                            target = mixBuffer,
                            startFrame = startFrame,
                            sample = guideSample,
                            gain = GUIDE_GAIN
                        )
                    }
                }

                val completed = writeBeat(
                    track = track,
                    runId = runId,
                    mixBuffer = mixBuffer,
                    beatFrames = beatFrames,
                    writeBuffer = writeBuffer
                )

                if (!completed) {
                    break
                }

                for (index in carry.indices) {
                    carry[index] =
                        mixBuffer[beatFrames + index]
                }

                val nextBeatIndex =
                    RhythmAudioTiming.nextBeatInMeasure(
                        currentBeatIndex = beatIndex,
                        timeSignature = timeSignature
                    )

                if (
                    nextBeatIndex == 0 &&
                    exerciseMeasures != null &&
                    customExerciseSequence != null
                ) {
                    val nextProgress =
                        RhythmAudioTiming
                            .nextCustomExerciseProgress(
                                subdivisions =
                                    customExerciseSequence,
                                currentSubdivision =
                                    currentSubdivision,
                                currentMeasure =
                                    exerciseMeasure,
                                measuresPerSubdivision =
                                    exerciseMeasures,
                                currentDirection =
                                    exerciseDirection
                            )

                    currentSubdivision =
                        nextProgress.subdivision

                    exerciseMeasure =
                        nextProgress.measure

                    exerciseDirection =
                        nextProgress.direction

                    if (nextProgress.completed) {
                        playbackState.set(
                            RhythmPlaybackState(
                                subdivision =
                                    currentSubdivision,
                                beatIndex = 0,
                                exerciseMeasure =
                                    exerciseMeasure,
                                exerciseDirection = null,
                                exerciseComplete = true
                            )
                        )

                        break
                    }

                    guideSyllables =
                        syllablesFor(
                            currentSubdivision
                        ).map { syllable ->
                            sampleBank.syllables
                                .getValue(syllable)
                        }
                }

                beatIndex = nextBeatIndex

                playbackState.set(
                    RhythmPlaybackState(
                        subdivision = currentSubdivision,
                        beatIndex = beatIndex,
                        exerciseMeasure =
                            if (exerciseMeasures != null) {
                                exerciseMeasure
                            } else {
                                null
                            },
                        exerciseDirection =
                            if (
                                exerciseMeasures != null &&
                                customExerciseSequence == null
                            ) {
                                exerciseDirection
                            } else {
                                null
                            },
                        exerciseComplete = false
                    )
                )
            }
        } finally {
            runCatching {
                track.pause()
            }

            runCatching {
                track.flush()
            }

            runCatching {
                track.stop()
            }

            runCatching {
                track.release()
            }

            if (currentTrack === track) {
                currentTrack = null
            }
        }
    }


    private fun renderPolyrhythmLoop(
        runId: Int,
        layerA: Int,
        layerB: Int,
        timeSignature: TimeSignature
    ) {
        val maxSampleFrames =
            sampleBank.maxSampleFrames

        val carry =
            IntArray(maxSampleFrames)

        val writeBuffer =
            ShortArray(WRITE_CHUNK_FRAMES)

        var beatIndex = 0

        val track = createAudioTrack()

        currentTrack = track

        try {
            if (!isCurrent(runId)) {
                return
            }

            track.play()

            while (isCurrent(runId)) {
                val beatFrames =
                    RhythmAudioTiming.beatFrames(
                        bpm = currentBpm.get(),
                        denominator =
                            timeSignature.denominator
                    )

                val layerAOffsets =
                    RhythmAudioTiming
                        .polyrhythmOffsets(
                            beatFrames = beatFrames,
                            pulseCount = layerA
                        )

                val layerBOffsets =
                    RhythmAudioTiming
                        .polyrhythmOffsets(
                            beatFrames = beatFrames,
                            pulseCount = layerB
                        )

                val mixBuffer =
                    IntArray(
                        beatFrames +
                                maxSampleFrames
                    )

                carry.copyInto(
                    destination = mixBuffer
                )

                val currentOptions =
                    polyrhythmOptions.get()

                if (
                    currentOptions
                        .metronomeEnabled
                ) {
                    val metronomeSample =
                        if (beatIndex == 0) {
                            sampleBank
                                .polyMetronomeAccent
                        } else {
                            sampleBank
                                .polyMetronomeClick
                        }

                    mixSample(
                        target = mixBuffer,
                        startFrame = 0,
                        sample = metronomeSample,
                        gain =
                            POLYRHYTHM_METRONOME_GAIN
                    )
                }

                if (
                    currentOptions.layerAEnabled
                ) {
                    layerAOffsets.forEach { startFrame ->
                        mixSample(
                            target = mixBuffer,
                            startFrame = startFrame,
                            sample =
                                sampleBank
                                    .polyLayerAWood,
                            gain =
                                POLYRHYTHM_LAYER_GAIN
                        )
                    }
                }

                if (
                    currentOptions.layerBEnabled
                ) {
                    layerBOffsets.forEach { startFrame ->
                        mixSample(
                            target = mixBuffer,
                            startFrame = startFrame,
                            sample =
                                sampleBank
                                    .polyLayerBBlock,
                            gain =
                                POLYRHYTHM_LAYER_GAIN
                        )
                    }
                }

                val completed =
                    writeBeat(
                        track = track,
                        runId = runId,
                        mixBuffer = mixBuffer,
                        beatFrames = beatFrames,
                        writeBuffer = writeBuffer
                    )

                if (!completed) {
                    break
                }

                for (index in carry.indices) {
                    carry[index] =
                        mixBuffer[
                            beatFrames + index
                        ]
                }

                beatIndex =
                    RhythmAudioTiming
                        .nextBeatInMeasure(
                            currentBeatIndex =
                                beatIndex,
                            timeSignature =
                                timeSignature
                        )

                playbackState.set(
                    RhythmPlaybackState(
                        subdivision = 1,
                        beatIndex = beatIndex,
                        exerciseMeasure = null,
                        exerciseDirection = null,
                        exerciseComplete = false
                    )
                )
            }
        } finally {
            runCatching {
                track.pause()
            }

            runCatching {
                track.flush()
            }

            runCatching {
                track.stop()
            }

            runCatching {
                track.release()
            }

            if (currentTrack === track) {
                currentTrack = null
            }
        }
    }

    private fun writeBeat(
        track: AudioTrack,
        runId: Int,
        mixBuffer: IntArray,
        beatFrames: Int,
        writeBuffer: ShortArray
    ): Boolean {
        var frameOffset = 0

        while (
            frameOffset < beatFrames &&
            isCurrent(runId)
        ) {
            val frameCount = minOf(
                writeBuffer.size,
                beatFrames - frameOffset
            )

            for (index in 0 until frameCount) {
                writeBuffer[index] =
                    mixBuffer[frameOffset + index]
                        .coerceIn(
                            Short.MIN_VALUE.toInt(),
                            Short.MAX_VALUE.toInt()
                        )
                        .toShort()
            }

            val written = track.write(
                writeBuffer,
                0,
                frameCount,
                AudioTrack.WRITE_BLOCKING
            )

            if (written <= 0) {
                return false
            }

            frameOffset += written
        }

        return frameOffset == beatFrames
    }

    private fun mixSample(
        target: IntArray,
        startFrame: Int,
        sample: ShortArray,
        gain: Float
    ) {
        if (startFrame >= target.size) {
            return
        }

        val availableFrames = minOf(
            sample.size,
            target.size - startFrame
        )

        for (index in 0 until availableFrames) {
            target[startFrame + index] +=
                (sample[index] * gain).roundToInt()
        }
    }

    private fun createAudioTrack(): AudioTrack {
        val minBufferBytes = AudioTrack.getMinBufferSize(
            RhythmAudioTiming.SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        val bufferBytes = maxOf(
            if (minBufferBytes > 0) {
                minBufferBytes
            } else {
                0
            },
            WRITE_CHUNK_FRAMES * BYTES_PER_FRAME * 2
        )

        return AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(
                        AudioAttributes.CONTENT_TYPE_MUSIC
                    )
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(
                        AudioFormat.ENCODING_PCM_16BIT
                    )
                    .setSampleRate(
                        RhythmAudioTiming.SAMPLE_RATE
                    )
                    .setChannelMask(
                        AudioFormat.CHANNEL_OUT_MONO
                    )
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STREAM)
            .setPerformanceMode(
                AudioTrack.PERFORMANCE_MODE_LOW_LATENCY
            )
            .setBufferSizeInBytes(bufferBytes)
            .build()
    }

    private fun isCurrent(
        runId: Int
    ): Boolean {
        return generation.get() == runId &&
                !Thread.currentThread().isInterrupted
    }

    companion object {
        private const val WRITE_CHUNK_FRAMES = 1024
        private const val BYTES_PER_FRAME = 2

        private const val BEAT_GAIN = 0.68f
        private const val GUIDE_GAIN = 0.62f

        private const val POLYRHYTHM_METRONOME_GAIN =
            0.42f

        private const val POLYRHYTHM_LAYER_GAIN =
            0.40f
    }
}
