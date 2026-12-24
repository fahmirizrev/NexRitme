package com.nexrhythm.app.audio

internal enum class MetronomeSoundMode(
    val label: String
) {
    CLICK("Click"),
    VOICE_COUNT("Voice Count")
}

internal enum class GuideSoundMode(
    val label: String
) {
    WOOD("Wood"),
    SNARE("Snare"),
    SYLLABLES("Syllables")
}

internal data class TimeSignature(
    val numerator: Int,
    val denominator: Int
) {
    init {
        require(
            numerator in MIN_NUMERATOR..MAX_NUMERATOR
        )

        require(
            denominator in SUPPORTED_DENOMINATORS
        )
    }

    val label: String
        get() = "$numerator/$denominator"

    companion object {
        const val MIN_NUMERATOR = 2
        const val MAX_NUMERATOR = 24

        val SUPPORTED_DENOMINATORS =
            listOf(2, 4, 8, 16)

        val TWO_FOUR = TimeSignature(2, 4)
        val THREE_FOUR = TimeSignature(3, 4)
        val FOUR_FOUR = TimeSignature(4, 4)
        val FIVE_FOUR = TimeSignature(5, 4)
        val SEVEN_FOUR = TimeSignature(7, 4)
    }
}

internal data class RhythmAudioOptions(
    val metronomeEnabled: Boolean,
    val metronomeSound: MetronomeSoundMode,
    val guideEnabled: Boolean,
    val guideSound: GuideSoundMode
)

internal data class PolyrhythmAudioOptions(
    val metronomeEnabled: Boolean,
    val layerAEnabled: Boolean,
    val layerBEnabled: Boolean
)

internal enum class ExerciseDirection {
    ASCENDING,
    DESCENDING
}

internal data class RhythmExerciseProgress(
    val subdivision: Int,
    val measure: Int,
    val direction: ExerciseDirection,
    val completed: Boolean
)

internal data class RhythmPlaybackState(
    val subdivision: Int,
    val beatIndex: Int,
    val exerciseMeasure: Int?,
    val exerciseDirection: ExerciseDirection?,
    val exerciseComplete: Boolean
)
