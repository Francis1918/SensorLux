package com.example.sensorlux

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var sensorLuz: Sensor? = null
    private lateinit var root: View
    private lateinit var txtTitulo: TextView
    private lateinit var txtLux: TextView
    private lateinit var txtEstado: TextView
    private lateinit var divisor: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        root = findViewById(R.id.lyt_main)
        txtTitulo = findViewById(R.id.txt_titulo)
        txtLux = findViewById(R.id.txt_lux)
        txtEstado = findViewById(R.id.txt_estado)
        divisor = findViewById(R.id.divisor)

        //respetar las barras del sistema sin perder el margen del layout
        val basePadding = resources.getDimensionPixelSize(R.dimen.margen_pantalla)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                basePadding + bars.left,
                basePadding + bars.top,
                basePadding + bars.right,
                basePadding + bars.bottom
            )
            insets
        }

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

        //tres ambientes segun el brillo: fondo, letras y etiqueta
        val (colorFondo, colorTexto, etiqueta) = when {
            lux < 10f -> Triple(R.color.fondo_oscuro, R.color.texto_lux, R.string.estado_oscuro)
            lux < 1000f -> Triple(R.color.fondo_lux, R.color.texto_lux, R.string.estado_normal)
            else -> Triple(R.color.fondo_iluminado, R.color.texto_iluminado, R.string.estado_iluminado)
        }

        root.setBackgroundColor(ContextCompat.getColor(this, colorFondo))
        txtTitulo.setTextColor(ContextCompat.getColor(this, colorTexto))
        txtLux.setTextColor(ContextCompat.getColor(this, colorTexto))
        txtEstado.setTextColor(ContextCompat.getColor(this, colorTexto))
        divisor.setBackgroundColor(ContextCompat.getColor(this, colorTexto))
        txtEstado.text = getString(etiqueta)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        //no se requiere accion para el sensor de luz
    }
}
