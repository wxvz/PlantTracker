package com.example.planttracker.ui

import kotlin.math.sqrt

// What the sensor reads when the phone lies still, in metres per second squared.
private const val GRAVITY = 9.81f

// How hard a shake has to be, compared with lying still. Raise it if shakes are found by accident.
private const val SHAKE_FORCE = 2.5f

// One shake gives many strong readings, so the rest are ignored for this long.
private const val PAUSE_AFTER_SHAKE = 2_000L

/** Works out from accelerometer readings when the phone has been shaken. */
class ShakeDetector {
    private var lastShake: Long? = null

    /** Returns true once per shake. values holds the x, y and z readings, and now is the time. */
    fun isShake(values: FloatArray, now: Long): Boolean {
        val (x, y, z) = values
        // The total force from all three directions, so it does not matter how the phone is held.
        val force = sqrt(x * x + y * y + z * z) / GRAVITY
        if (force < SHAKE_FORCE) return false

        val previousShake = lastShake
        if (previousShake != null && now - previousShake < PAUSE_AFTER_SHAKE) return false
        lastShake = now
        return true
    }
}
