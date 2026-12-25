package com.nexritme.app

import com.nexritme.app.tempo.TapTempo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TapTempoTest {

    @Test
    fun firstTapStartsSessionWithoutProducingBpm() {
        val session = TapTempo.registerTap(
            session = TapTempo.Session(),
            timestampMillis = 1_000L
        )

        assertEquals(1, session.tapCount)
        assertNull(TapTempo.bpmForSession(session))
    }

    @Test
    fun stableTapsDeriveExpectedBpm() {
        val session =
            (0L..4_000L step 500L).fold(TapTempo.Session()) { current, timestamp ->
                TapTempo.registerTap(current, timestamp)
            }

        assertEquals(9, session.tapCount)
        assertEquals(120, TapTempo.bpmForSession(session))
    }

    @Test
    fun windowAverageUsesOnlyTheLastSixIntervals() {
        val intervals =
            List(4) { 1_000L } + List(6) { 500L }

        assertEquals(120, TapTempo.bpmFromIntervals(intervals))
    }

    @Test
    fun singleSlowTapIsDampenedByTheWindowAverage() {
        val intervals =
            List(5) { 500L } + listOf(1_000L)

        assertEquals(103, TapTempo.bpmFromIntervals(intervals))
    }

    @Test
    fun gapLongerThanResetThresholdStartsNewSession() {
        var session = TapTempo.Session()

        listOf(0L, 500L, 1_000L).forEach { timestamp ->
            session = TapTempo.registerTap(session, timestamp)
        }

        assertEquals(120, TapTempo.bpmForSession(session))

        session = TapTempo.registerTap(session, 3_500L)

        assertEquals(1, session.tapCount)
        assertNull(TapTempo.bpmForSession(session))

        session = TapTempo.registerTap(session, 4_000L)

        assertEquals(2, session.tapCount)
        assertEquals(120, TapTempo.bpmForSession(session))
    }

    @Test
    fun gapExactlyAtResetThresholdContinuesTheSession() {
        var session = TapTempo.Session()

        listOf(0L, 500L, 2_500L).forEach { timestamp ->
            session = TapTempo.registerTap(session, timestamp)
        }

        assertEquals(3, session.tapCount)
        assertEquals(48, TapTempo.bpmForSession(session))
    }

    @Test
    fun bpmIsClampedToLowerAndUpperBounds() {
        assertEquals(240, TapTempo.bpmFromIntervals(listOf(100L)))
        assertEquals(40, TapTempo.bpmFromIntervals(listOf(5_000L)))

        val fastSession =
            listOf(0L, 100L, 200L).fold(TapTempo.Session()) { current, timestamp ->
                TapTempo.registerTap(current, timestamp)
            }

        assertEquals(240, TapTempo.bpmForSession(fastSession))
    }

    @Test
    fun nonPositiveIntervalsAreIgnored() {
        val session =
            listOf(1_000L, 1_000L, 1_500L).fold(TapTempo.Session()) { current, timestamp ->
                TapTempo.registerTap(current, timestamp)
            }

        assertEquals(listOf(500L), TapTempo.intervalsMillis(session.tapTimestampsMillis))
        assertEquals(120, TapTempo.bpmForSession(session))
        assertNull(TapTempo.bpmFromIntervals(listOf(0L, -100L)))
    }
}
