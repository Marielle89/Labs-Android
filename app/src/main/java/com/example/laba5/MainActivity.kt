package com.example.laba5

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private lateinit var levelView: LevelView
    private lateinit var tvPitch: TextView
    private lateinit var tvRoll: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        levelView = findViewById(R.id.levelView)
        tvPitch = findViewById(R.id.tvPitch)
        tvRoll = findViewById(R.id.tvRoll)

        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]

            val rollDegrees = Math.toDegrees(Math.atan2(x.toDouble(), z.toDouble())).toFloat()
            val pitchDegrees = Math.toDegrees(Math.atan2(y.toDouble(), z.toDouble())).toFloat()

            levelView.updateData(pitchDegrees, rollDegrees)

            tvPitch.text = "Нахил X: ${String.format("%.1f", pitchDegrees)}°"
            tvRoll.text = "Нахил Y: ${String.format("%.1f", rollDegrees)}°"
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}