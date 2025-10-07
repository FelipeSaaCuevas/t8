package com.example.monitoreotemperatura

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import com.example.firebase_temp.data.AppDatabase
import com.example.firebase_temp.data.TemperaturaRango
import com.google.firebase.database.*
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var textTemp: TextView
    private lateinit var textCelsius: TextView
    private lateinit var textEstado: TextView
    private lateinit var dbRef: DatabaseReference
    private lateinit var localDb: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ajuste visual para barras del sistema
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inicialización de vistas
        textTemp = findViewById(R.id.textTemp)
        textCelsius = findViewById(R.id.textCelsius)
        textEstado = findViewById(R.id.textEstado)

        // Conexión a Firebase
        dbRef = FirebaseDatabase.getInstance().getReference("temperatura")

        // Base local Room
        localDb = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "temperatura_db"
        ).build()

        // Insertar rango por defecto si no existe
        lifecycleScope.launch {
            val rango = localDb.rangoDao().obtenerRango()
            if (rango == null) {
                localDb.rangoDao().guardarRango(TemperaturaRango(tempMin = 20.0, tempMax = 30.0))
            }
        }

        // Escuchar cambios en Firebase
        dbRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val tempValue = snapshot.getValue(Double::class.java) ?: return
                    val tempCelsius = tempValue - 273.15

                    textTemp.text = "Temperatura (K): $tempValue"
                    textCelsius.text = String.format("%.2f °C", tempCelsius)

                    lifecycleScope.launch {
                        val rango = localDb.rangoDao().obtenerRango()
                        rango?.let {
                            runOnUiThread {
                                if (tempCelsius < it.tempMin || tempCelsius > it.tempMax) {
                                    textEstado.text = "⚠️ Fuera de rango!"
                                    textEstado.setTextColor(Color.RED)
                                } else {
                                    textEstado.text = "✅ Dentro de rango"
                                    textEstado.setTextColor(Color.GREEN)
                                }
                            }
                        }
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                textTemp.text = "Error al leer temperatura"
            }
        })
    }
}
