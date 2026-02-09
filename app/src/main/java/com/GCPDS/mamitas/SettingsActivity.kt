package com.GCPDS.mamitas

import android.content.Intent
import android.os.Bundle
import android.preference.PreferenceManager
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import java.io.File
import androidx.appcompat.app.AppCompatDelegate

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

        // Botón para elegir modo claro/oscuro
        val btnMode: Button = findViewById(R.id.btn_mode)
        btnMode.setOnClickListener {
            val options = arrayOf(
                getString(R.string.light_mode),
                getString(R.string.dark_mode)
            )
            AlertDialog.Builder(this)
                .setTitle(R.string.select_theme)
                .setItems(options) { _, index ->
                    val isDark = index == 1
                    val mode = if (isDark)
                        AppCompatDelegate.MODE_NIGHT_YES
                    else
                        AppCompatDelegate.MODE_NIGHT_NO
                    AppCompatDelegate.setDefaultNightMode(mode)
                    // Guarda la preferencia con PreferenceManager
                    val prefs = PreferenceManager.getDefaultSharedPreferences(this)
                    prefs.edit().putBoolean("dark_mode", isDark).apply()
                    recreate()  // recarga la actividad para aplicar el tema
                }
                .show()
        }
    }

    private fun clearAppData() {
        // Usa el mismo prefs que el formulario
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        // Obtiene la lista de carpetas de pacientes
        val patientsSet = prefs.getStringSet("patients", emptySet()) ?: emptySet()
        // Borra cada carpeta física y las entradas asociadas
        for (fname in patientsSet) {
            File(filesDir, fname).deleteRecursively()
            prefs.edit().remove("patient_$fname").apply()
        }
        // Borra el listado de pacientes del prefs
        prefs.edit().remove("patients").apply()

        Toast.makeText(this, getString(R.string.data_deleted), Toast.LENGTH_SHORT).show()

        // Reinicia MainActivity para refrescar la lista
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}
