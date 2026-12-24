package com.nexrhythm.app.audio

import kotlin.math.roundToInt
import kotlin.math.roundToLong

internal object RhythmAudioTiming {

    const val SAMPLE_RATE = 48_000

    fun beatFrames(
        bpm: Int,
        denominator: Int = 4
    ): Int {
        val safeBpm =
            bpm.coerceAtLeast(1)

        require(
            denominator in
                    TimeSignature.SUPPORTED_DENOMINATORS
        )

        return (
                SAMPLE_RATE *
                        60.0 /
                        safeBpm *
                        4.0 /
                        denominator
                ).roundToInt()
            .coerceAtLeast(1)
    }

    fun beatDurationNanos(
        bpm: Int,
        denominator: Int = 4
    ): Long {
        val safeBpm =
            bpm.coerceAtLeast(1)

        require(
            denominator in
                    TimeSignature.SUPPORTED_DENOMINATORS
        )

        return (
                60_000_000_000.0 /
                        safeBpm *
                        4.0 /
                        denominator
                ).roundToLong()
            .coerceAtLeast(1L)
    }

    fun subdivisionOffsets(
        beatFrames: Int,
        subdivision: Int
    ): IntArray {
        val safeSubdivision = subdivision.coerceAtLeast(1)

        return IntArray(safeSubdivision) { index ->
            (
                    beatFrames.toLong() * index / safeSubdivision
                    ).toInt()
        }
    }

    fun polyrhythmOffsets(
        beatFrames: Int,
        pulseCount: Int
    ): IntArray {
        require(pulseCount in 2..8)

        return IntArray(pulseCount) { index ->
            (
                    beatFrames.toLong() *
                            index /
                            pulseCount
                    ).toInt()
        }
    }

    fun nextBeatInMeasure(
        currentBeatIndex: Int,
        timeSignature: TimeSignature
    ): Int {
        return (
                currentBeatIndex + 1
                ) % timeSignature.numerator
    }

    fun nextCustomExerciseProgress(
        subdivisions: List<Int>,
        currentSubdivision: Int,
        currentMeasure: Int,
        measuresPerSubdivision: Int,
        currentDirection: ExerciseDirection
    ): RhythmExerciseProgress {
        val safeSubdivisions =
            subdivisions
                .map {
                    it.coerceIn(1, 8)
                }
                .distinct()
                .sorted()

        if (safeSubdivisions.isEmpty()) {
            return RhythmExerciseProgress(
                subdivision = 1,
                measure = 1,
                direction = ExerciseDirection.ASCENDING,
                completed = true
            )
        }

        val currentIndex =
            safeSubdivisions
                .indexOf(currentSubdivision)
                .let { index ->
                    if (index >= 0) {
                        index
                    } else {
                        0
                    }
                }

        val safeMeasuresPerSubdivision =
            measuresPerSubdivision.coerceAtLeast(1)

        val safeMeasure =
            currentMeasure.coerceIn(
                1,
                safeMeasuresPerSubdivision
            )

        if (
            safeMeasure <
            safeMeasuresPerSubdivision
        ) {
            return RhythmExerciseProgress(
                subdivision =
                    safeSubdivisions[currentIndex],
                measure = safeMeasure + 1,
                direction = currentDirection,
                completed = false
            )
        }

        if (safeSubdivisions.size == 1) {
            return RhythmExerciseProgress(
                subdivision =
                    safeSubdivisions.first(),
                measure = 1,
                direction = currentDirection,
                completed = false
            )
        }

        return when (currentDirection) {
            ExerciseDirection.ASCENDING -> {
                if (
                    currentIndex <
                    safeSubdivisions.lastIndex
                ) {
                    RhythmExerciseProgress(
                        subdivision =
                            safeSubdivisions[
                                currentIndex + 1
                            ],
                        measure = 1,
                        direction =
                            ExerciseDirection.ASCENDING,
                        completed = false
                    )
                } else {
                    RhythmExerciseProgress(
                        subdivision =
                            safeSubdivisions[
                                currentIndex - 1
                            ],
                        measure = 1,
                        direction =
                            ExerciseDirection.DESCENDING,
                        completed = false
                    )
                }
            }

            ExerciseDirection.DESCENDING -> {
                if (currentIndex > 0) {
                    RhythmExerciseProgress(
                        subdivision =
                            safeSubdivisions[
                                currentIndex - 1
                            ],
                        measure = 1,
                        direction =
                            ExerciseDirection.DESCENDING,
                        completed = false
                    )
                } else {
                    RhythmExerciseProgress(
                        subdivision =
                            safeSubdivisions[1],
                        measure = 1,
                        direction =
                            ExerciseDirection.ASCENDING,
                        completed = false
                    )
                }
            }
        }
    }

}
