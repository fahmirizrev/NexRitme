package com.nexritme.app.tempo

import kotlin.math.roundToInt

internal object TapTempo {

    const val MIN_BPM = 40
    const val MAX_BPM = 240
    const val INTERVAL_WINDOW_SIZE = 6
    const val RESET_GAP_MILLIS = 2_000L

    data class Session(
        val tapTimestampsMillis: List<Long> = emptyList()
    ) {
        val tapCount: Int
            get() = tapTimestampsMillis.size
    }

    fun registerTap(
        session: Session,
        timestampMillis: Long
    ): Session {
        val reset =
            session.tapTimestampsMillis.isNotEmpty() &&
                    timestampMillis - session.tapTimestampsMillis.last() > RESET_GAP_MILLIS

        return Session(
            if (reset) {
                listOf(timestampMillis)
            } else {
                session.tapTimestampsMillis + timestampMillis
            }
        )
    }

    fun intervalsMillis(
        tapTimestampsMillis: List<Long>
    ): List<Long> {
        return tapTimestampsMillis
            .zip(tapTimestampsMillis.drop(1)) { previous, current ->
                current - previous
            }
            .filter { it > 0L }
    }

    fun bpmFromIntervals(
        intervalsMillis: List<Long>,
        windowSize: Int = INTERVAL_WINDOW_SIZE
    ): Int? {
        val recent =
            intervalsMillis
                .filter { it > 0L }
                .takeLast(windowSize.coerceAtLeast(1))

        if (recent.isEmpty()) {
            return null
        }

        val averageIntervalMillis =
            recent.sum() / recent.size.toDouble()

        return (60_000.0 / averageIntervalMillis)
            .roundToInt()
            .coerceIn(MIN_BPM, MAX_BPM)
    }

    fun bpmForSession(
        session: Session
    ): Int? {
        return bpmFromIntervals(
            intervalsMillis(session.tapTimestampsMillis)
        )
    }
}
