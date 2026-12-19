package com.subtrack.app.feedback

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlayReviewUsageTest {

    @Test
    fun addsForegroundSessionsAndSkipsBackgroundTime() = runTest {
        var elapsed = 0L
        val firstSession = launch {
            awaitReviewUsage({ testScheduler.currentTime }, { elapsed }, { elapsed = it })
        }

        advanceTimeBy(12 * 60_000L + 15_000L)
        firstSession.cancelAndJoin()
        assertEquals(12 * 60_000L + 15_000L, elapsed)

        advanceTimeBy(30 * 60_000L)
        val secondSession = launch {
            awaitReviewUsage({ testScheduler.currentTime }, { elapsed }, { elapsed = it })
        }

        advanceTimeBy(7 * 60_000L + 45_000L)
        assertFalse(secondSession.isCompleted)
        runCurrent()
        assertTrue(secondSession.isCompleted)
        assertEquals(20 * 60_000L, elapsed)
    }

    @Test
    fun checkpointsUsageWhileAppStaysOpen() = runTest {
        var elapsed = 0L
        val session = launch {
            awaitReviewUsage({ testScheduler.currentTime }, { elapsed }, { elapsed = it })
        }

        advanceTimeBy(60_000L)
        runCurrent()
        assertEquals(60_000L, elapsed)
        assertFalse(session.isCompleted)
        session.cancelAndJoin()
    }
}
