package com.example.datalab

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.datalab.databinding.ActivityLevelBinding

class LevelActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var binding: ActivityLevelBinding
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var rotationVector: Sensor? = null
    private val rotation = FloatArray(9)
    private val angles = FloatArray(3)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLevelBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarPadding()

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (accelerometer == null) binding.tvTilt.text = "No accelerometer"
        if (rotationVector == null) binding.tvHeading.text = "No rotation vector sensor"
    }

    // TODO 4: write onResume() that registers accelerometer and rotationVector
    //         (SENSOR_DELAY_UI), and onPause() that unregisters them
    override fun onResume() {
        super.onResume()
        accelerometer?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
        rotationVector?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER ->
                showTilt(event.values[0], event.values[1], event.values[2])
            Sensor.TYPE_ROTATION_VECTOR -> showHeading(event.values)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}

    private fun showTilt(ax: Float, ay: Float, az: Float) {
        val pitch = SensorMath.pitchDeg(ax, ay, az)
        val roll = SensorMath.rollDeg(ax, az)
        binding.tvTilt.text =
            "ax %.2f  ay %.2f  az %.2f\nPitch %.1f°  Roll %.1f°"
                .format(ax, ay, az, pitch, roll)
        moveBubble(pitch, roll)
    }

    private fun moveBubble(pitch: Double, roll: Double) {
        val maxShift = (binding.levelRing.width - binding.ivBubble.width) / 2f
        // TODO 5: set ivBubble.translationX from roll
        //         and ivBubble.translationY from pitch.
        //         45° or more = bubble at the edge (maxShift)
        binding.ivBubble.translationX = ((roll / 45).coerceIn(-1.0, 1.0) * maxShift).toFloat()
        binding.ivBubble.translationY = (-(pitch / 45).coerceIn(-1.0, 1.0) * maxShift).toFloat()
    }

    private fun showHeading(values: FloatArray) {
        SensorManager.getRotationMatrixFromVector(rotation, values)
        SensorManager.getOrientation(rotation, angles)
        val heading = SensorMath.headingDeg(angles[0])
        binding.tvHeading.text = "Heading %.0f°".format(heading)
        // TODO 6: rotate ivNeedle so the red needle always points north
        binding.ivNeedle.rotation = -heading.toFloat()
    }
}
