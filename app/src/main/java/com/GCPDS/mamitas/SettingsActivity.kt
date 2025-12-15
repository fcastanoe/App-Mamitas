package com.GCPDS.mamitas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val toolbar = findViewById<MaterialToolbar>(R.id.settings_toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener {
            finish()  // cierra SettingsActivity y vuelve a la actividad anterior (MainActivity)
        }

        // Botón Cambiar idioma (placeholder)
        val btnChangeLang: Button = findViewById(R.id.btn_change_language)
        btnChangeLang.setOnClickListener {
            // idiomas y códigos
            val languages: Array<CharSequence> = arrayOf(
                getString(R.string.spanish),
                getString(R.string.english)
            )
            val codes: Array<String> = arrayOf("es", "en")

            AlertDialog.Builder(this)
                .setTitle(R.string.change_language_title)
                .setItems(languages) { _, index ->
                    val selectedLang = languages[index]      // nombre para el mensaje
                    val selectedCode = codes[index]
                    // segunda alerta: confirmación de cambio
                    AlertDialog.Builder(this)
                        .setTitle(R.string.confirm_change_language_title)
                        .setMessage(getString(R.string.confirm_change_language_message, selectedLang))
                        .setPositiveButton(android.R.string.ok) { _, _ ->
                            // aplica el idioma y vuelve a MainActivity
                            LocaleHelper.setLocale(this, selectedCode)
                            val intent = Intent(this, MainActivity::class.java)
                            // limpiamos la pila y lanzamos MainActivity con el nuevo idioma
                            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
                            startActivity(intent)
                            finish() // cierra SettingsActivity
                        }
                        .setNegativeButton(android.R.string.cancel, null)
                        .show()
                }
                .show()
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
