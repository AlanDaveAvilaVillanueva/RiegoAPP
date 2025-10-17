package com.example.riegocliente

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlinx.coroutines.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Socket

class MainActivity : AppCompatActivity() {

    private lateinit var radioGroup: RadioGroup
    private lateinit var radioSeco: RadioButton
    private lateinit var radioHumedo: RadioButton
    private lateinit var btnEnviar: Button
    private lateinit var txtBomba: TextView

    // Reemplaza esta IP con la IP del Dashboard real
    private val DASHBOARD_IP = "192.168.1.10" // o "10.0.2.2" si usas emulador

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        radioGroup = findViewById(R.id.radioGroup)
        radioSeco = findViewById(R.id.radioSeco)
        radioHumedo = findViewById(R.id.radioHumedo)
        btnEnviar = findViewById(R.id.btnEnviar)
        txtBomba = findViewById(R.id.txtBomba)

        btnEnviar.setOnClickListener {
            val estado = when {
                radioSeco.isChecked -> "Seco"
                radioHumedo.isChecked -> "Húmedo"
                else -> null
            }

            if (estado != null) {
                enviarEstadoAlDashboard(estado)
            } else {
                Toast.makeText(this, "Selecciona un estado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun enviarEstadoAlDashboard(estado: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val socket = Socket(DASHBOARD_IP, 5000)
                val salida = PrintWriter(socket.getOutputStream(), true)
                val entrada = BufferedReader(InputStreamReader(socket.getInputStream()))

                salida.println(estado) // Enviar "Seco" o "Húmedo"

                val respuesta = entrada.readLine() // Recibir respuesta del Dashboard

                withContext(Dispatchers.Main) {
                    txtBomba.text = when (respuesta) {
                        "Encender Bomba" -> "💧 Bomba Encendida"
                        "No Accion" -> "✅ No se requiere riego"
                        else -> "⚠ Respuesta desconocida"
                    }
                }

                socket.close()
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    txtBomba.text = "❌ Error de conexión: ${e.message}"
                }
            }
        }
    }
}