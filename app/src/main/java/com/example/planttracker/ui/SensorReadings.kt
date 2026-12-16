package com.example.planttracker.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect

/** Not every phone has every sensor, so check before relying on one. */
fun hasSensor(context: Context, sensorType: Int): Boolean {
    val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    return sensorManager.getDefaultSensor(sensorType) != null
}

/**
 * Calls onReading each time the sensor has a new value, for as long as this screen is open.
 * Does nothing if the phone does not have the sensor.
 */
@Composable
fun SensorReadings(sensorType: Int, onReading: (FloatArray) -> Unit) {
    val context = LocalContext.current
    // Makes sure the listener always calls the newest version of onReading.
    val currentOnReading by rememberUpdatedState(onReading)

    LifecycleResumeEffect(sensorType) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) = currentOnReading(event.values)
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.getDefaultSensor(sensorType)?.let { sensor ->
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }
        // Stop listening when the user leaves, because sensors use battery.
        onPauseOrDispose { sensorManager.unregisterListener(listener) }
    }
}
