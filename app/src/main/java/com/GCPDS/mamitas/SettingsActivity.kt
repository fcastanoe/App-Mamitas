package com.GCPDS.mamitas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        // Botón Cambiar idioma (placeholder)
        val btnChangeLang = findViewById<Button>(R.id.btn_change_language)
        btnChangeLang.setOnClickListener {
            // Por ahora solo muestra un mensaje. Implementa aquí el selector de idioma.
            Toast.makeText(this, "Función de cambiar idioma pendiente", Toast.LENGTH_SHORT).show()
        }

        // Botón Borrar datos: muestra una alerta de confirmación
        val btnClearData = findViewById<Button>(R.id.btn_clear_data)
        btnClearData.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Borrar datos")
                .setMessage("¿Desea borrar todos los datos de la aplicación?")
                .setPositiveButton("Sí") { _, _ ->
                    clearAppData()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun clearAppData() {
        // Limpia las preferencias compartidas; personalízalo según tu almacenamiento.
        val prefs = getSharedPreferences("prefs_name", MODE_PRIVATE)
        prefs.edit().clear().apply()
        Toast.makeText(this, "Datos eliminados", Toast.LENGTH_SHORT).show()
    }
}
