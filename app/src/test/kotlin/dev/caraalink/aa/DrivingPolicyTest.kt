package dev.caraalink.aa

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrivingPolicyTest {
    @Test
    fun startsParkedWithLocationAndLockedWithoutIt() {
        assertFalse(DrivingPolicy(true).restricted)
        assertTrue(DrivingPolicy(false).restricted)
    }

    @Test
    fun movingLocksAtOnce() {
        val p = DrivingPolicy(true)
        p.onSpeed(2.5f, 0)
        assertTrue(p.restricted)
    }

    @Test
    fun unlocksOnlyAfterFiveSecondsStopped() {
        val p = DrivingPolicy(true)
        p.onSpeed(10f, 0)
        p.onSpeed(0f, 1_000)
        p.onSpeed(0f, 5_900)
        assertTrue(p.restricted)
        p.onSpeed(0f, 6_000)
        assertFalse(p.restricted)
    }

    @Test
    fun crawlingRestartsTheWait() {
        val p = DrivingPolicy(true)
        p.onSpeed(10f, 0)
        p.onSpeed(0f, 1_000)
        p.onSpeed(1.5f, 4_000)
        p.onSpeed(0f, 5_000)
        p.onSpeed(0f, 7_000)
        assertTrue(p.restricted)
        p.onSpeed(0f, 10_000)
        assertFalse(p.restricted)
    }

    @Test
    fun losingLocationLocksAndRegainingItNeedsAStandstill() {
        val p = DrivingPolicy(true)
        p.onAccess(false)
        assertTrue(p.restricted)
        p.onSpeed(0f, 0)
        p.onSpeed(0f, 60_000)
        assertTrue(p.restricted)
        p.onAccess(true)
        assertTrue(p.restricted)
        p.onSpeed(0f, 61_000)
        p.onSpeed(0f, 66_000)
        assertFalse(p.restricted)
    }
}
