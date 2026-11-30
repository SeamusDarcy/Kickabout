package com.group24_msd_project.components
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.group24_msd_project.util.ShakeDetector

// Listens to the accelerometer (the second sensor after GPS) while its screen is open and calls onShake once per shake.
// components/ is Jonah's folder, this one was moved to Seamus. MapScreen calls it, so a shake opens Quick Book.
// ShakeDetector (util/) decides what counts as a shake, this file only reads the sensor and hands it the numbers
@Composable
fun ShakeEffect(onShake: () -> Unit) {
    // LocalContext.current is the Context inside a composable, needed to reach the sensors
    val context = LocalContext.current

    // the listener below is made once, this keeps it calling the newest lambda
    // (the Quick Book suggestion changes while the map is open)
    val latestOnShake by rememberUpdatedState(onShake)

    // DisposableEffect runs the block when the composable appears and onDispose when it goes away.
    // Unit as the key means it only runs once, not again on every redraw
    DisposableEffect(Unit) {
        // SensorManager is androids way to reach the sensors
        val sensorManager = context.getSystemService(SensorManager::class.java)
        // null on a phone with no accelerometer, so the shake just never fires there
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        var lastShakeMillis = 0L

        // SensorEventListener is an interface with two callbacks, same as a java listener.
        // object : is kotlin for an anonymous class, like new SensorEventListener() { ... } in java
        val listener = object : SensorEventListener {
            // called many times a second with the three axis readings
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val now = System.currentTimeMillis()
                if (ShakeDetector.isShake(x, y, z) && ShakeDetector.cooledDown(now, lastShakeMillis)) {
                    lastShakeMillis = now
                    latestOnShake()
                }
            }

            // required by the interface, we dont care how accurate the sensor says it is
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            }
        }

        if (accelerometer != null) {
            // SENSOR_DELAY_UI is a medium speed, plenty for a shake and easier on the battery than the fastest
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }

        // onDispose runs when the screen goes away, so the sensor is never left running (battery, and the brief's performance point)
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }
}
