package com.group24_msd_project.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Tests for the shake rule, one per rule.
class ShakeDetectorTest {

    // a still phone reads 9.81 on one axis (gravity) so it is 1 g and no shake, 2.5 g is the first that counts
    @Test
    fun isShake_stillPhoneNoButHardShakeYes() {
        assertFalse(ShakeDetector.isShake(0f, 0f, 9.81f))
        assertTrue(ShakeDetector.isShake(0f, 0f, 9.81f * 2.5f))
    }

    // 1999 is one millisecond short of a second since the last shake, 2000 is exactly a second
    @Test
    fun cooledDown_trueAtOneSecondNotBefore() {
        assertFalse(ShakeDetector.cooledDown(1999L, 1000L))
        assertTrue(ShakeDetector.cooledDown(2000L, 1000L))
    }
}
