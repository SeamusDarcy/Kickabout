package com.group24_msd_project.util

import kotlin.math.sqrt

// The shake rule for the Map (second sensor after GPS). Plain Kotlin with no Android in it, so it can be unit tested on its own.
// Same idea as RainCheck, it only looks at the numbers it is given and says what should happen.
// The accelerometer listener (ShakeEffect) reads the numbers and hands them to this.
object ShakeDetector {

    // 2.5 g or more counts as a shake, a normal hold is about 1 g. const val is a constant, same as public static final in java
    const val SHAKE_LIMIT = 2.5f

    // my own constant instead of SensorManager.GRAVITY_EARTH, so this file has no Android in it.
    // the f on the end makes it a Float, android sensors give Float not Double
    const val GRAVITY = 9.81f

    // one second between shakes. L on the end makes it a Long, millis do not fit in an Int
    const val COOLDOWN_MILLIS = 1000L

    // true if the three accelerometer readings add up to a hard shake.
    // the phone reads 9.81 on one axis even when still (gravity), so the total is divided by gravity to get g, and only 2.5 g or more counts
    // sqrt of x squared plus y squared plus z squared is the total size of the pull whatever way the phone is pointing
    fun isShake(x: Float, y: Float, z: Float): Boolean {
        val total = sqrt(x * x + y * y + z * z)
        return total / GRAVITY >= SHAKE_LIMIT
    }

    // true if enough time has passed since the last shake.
    // one shake sends many readings, without this one shake would open Quick Book several times
    // >= so exactly one second counts, the boundary is the one the test checks
    fun cooledDown(nowMillis: Long, lastShakeMillis: Long): Boolean {
        return nowMillis - lastShakeMillis >= COOLDOWN_MILLIS
    }
}
