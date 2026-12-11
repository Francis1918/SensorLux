package com.example.sensorlux

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var sensorLuz: Sensor? = null
    private lateinit var txtLux: TextView
    private lateinit var txtEstado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        txtLux = findViewById(R.id.txt_lux)
        txtEstado = findViewById(R.id.txt_estado)

        //obtener el sensor manager
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        //obtener el sensor de luz
        sensorLuz = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
        //validar que si exista el sensor
        if (sensorLuz == null) {
            val msg = "Este dispositivo no tiene sensor de luz"
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            txtEstado.text = msg
        }
    }

    //activar el sensor
    override fun onResume() {
        super.onResume()
        sensorLuz?.also { sensor ->
            sensorManager.registerListener(
                this,
                sensor,
                SensorManager.SENSOR_DELAY_NORMAL
            )
        }
    }

    //desactivar el sensor para no consumir bateria
    override fun onPause() {
        super.onPause()
        //ahorro de bateria
        sensorManager.unregisterListener(this)
    }
    //cambios del sensor
    override fun onSensorChanged(event: SensorEvent?) {
        //inicializo las vistas
        if (event == null || event.sensor.type != Sensor.TYPE_LIGHT) return

        val lux = event.values[0]
        txtLux.text = getString(R.string.valor_lux, lux)
        txtEstado.text = when {
            lux < 10f -> getString(R.string.estado_oscuro)
            lux < 100f -> getString(R.string.estado_tenue)
            lux < 1000f -> getString(R.string.estado_normal)
            else -> getString(R.string.estado_brillante)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        //no se requiere accion para el sensor de luz
    }
}
