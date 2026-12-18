package com.deenora.app.qibla

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

enum class SensorAccuracy { UNRELIABLE, LOW, MEDIUM, HIGH }

data class HeadingState(
    val available: Boolean,
    /** Degrees clockwise from true north that the top of the screen points to. */
    val heading: Float = 0f,
    val accuracy: SensorAccuracy = SensorAccuracy.MEDIUM,
)

/**
 * Device heading from the rotation-vector sensor (or accelerometer + magnetometer), corrected
 * for magnetic declination at the user's location and smoothed to avoid jitter.
 */
@Composable
fun rememberHeading(lat: Double?, lng: Double?): State<HeadingState> {
    val context = LocalContext.current
    val sm = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val rotation = remember { sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) }
    val accel = remember { sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val magnet = remember { sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) }
    val available = rotation != null || (accel != null && magnet != null)
    val state = remember { mutableStateOf(HeadingState(available = available)) }

    DisposableEffect(lat, lng) {
        if (!available) return@DisposableEffect onDispose { }
        val declination = if (lat != null && lng != null) {
            GeomagneticField(lat.toFloat(), lng.toFloat(), 0f, System.currentTimeMillis()).declination
        } else 0f
        val r = FloatArray(9)
        val remapped = FloatArray(9)
        val orientation = FloatArray(3)
        val gravity = FloatArray(3)
        val geo = FloatArray(3)
        var hasG = false
        var hasM = false
        var smoothSin = 0f
        var smoothCos = 1f
        var initialised = false

        @Suppress("DEPRECATION")
        fun displayRotation(): Int = runCatching {
            (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.rotation
        }.getOrDefault(Surface.ROTATION_0)

        fun publish() {
            val (x, y) = when (displayRotation()) {
                Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
                Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
                Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
                else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
            }
            SensorManager.remapCoordinateSystem(r, x, y, remapped)
            SensorManager.getOrientation(remapped, orientation)
            val azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat() + declination
            val rad = Math.toRadians(azimuth.toDouble())
            val alpha = 0.18f
            if (!initialised) {
                smoothSin = sin(rad).toFloat(); smoothCos = cos(rad).toFloat(); initialised = true
            } else {
                smoothSin += alpha * (sin(rad).toFloat() - smoothSin)
                smoothCos += alpha * (cos(rad).toFloat() - smoothCos)
            }
            val heading = ((Math.toDegrees(atan2(smoothSin, smoothCos).toDouble()) + 360.0) % 360.0).toFloat()
            state.value = state.value.copy(heading = heading)
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(r, event.values)
                        publish()
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3); hasG = true
                        if (rotation == null && hasM && SensorManager.getRotationMatrix(r, null, gravity, geo)) publish()
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geo, 0, 3); hasM = true
                        if (rotation == null && hasG && SensorManager.getRotationMatrix(r, null, gravity, geo)) publish()
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {
                if (sensor.type != Sensor.TYPE_MAGNETIC_FIELD) return
                val a = when (accuracy) {
                    SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> SensorAccuracy.HIGH
                    SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> SensorAccuracy.MEDIUM
                    SensorManager.SENSOR_STATUS_ACCURACY_LOW -> SensorAccuracy.LOW
                    else -> SensorAccuracy.UNRELIABLE
                }
                state.value = state.value.copy(accuracy = a)
            }
        }
        if (rotation != null) sm.registerListener(listener, rotation, SensorManager.SENSOR_DELAY_GAME)
        else sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_GAME)
        // The magnetometer is always registered so we receive calibration-accuracy updates.
        if (magnet != null) sm.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)
        onDispose { sm.unregisterListener(listener) }
    }
    return state
}
