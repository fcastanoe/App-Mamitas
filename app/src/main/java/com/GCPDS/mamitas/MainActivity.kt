package com.GCPDS.mamitas

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import com.GCPDS.mamitas.databinding.ActivityMainBinding
import com.google.android.material.navigation.NavigationView
import android.widget.Toast
import android.content.ActivityNotFoundException
import android.widget.ImageButton
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import android.content.Context

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inflar el layout con ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Listeners de los botones del layout principal
        binding.btnForm.setOnClickListener {
            startActivity(Intent(this, FormularioActivity::class.java))
        }
        binding.btnImages.setOnClickListener {
            startActivity(Intent(this, MamitasAppActivity::class.java))
        }
        binding.btnResults.setOnClickListener {
            startActivity(Intent(this, ResultadosActivity::class.java))
        }
        binding.btnDb.setOnClickListener {
            startActivity(Intent(this, BaseDeDatosActivity::class.java))
        }

        // Botón inicio: vuelve a MainActivity (útil en otras actividades)
        findViewById<ImageButton>(R.id.btn_home).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            startActivity(intent)
        }

        findViewById<ImageButton>(R.id.btn_help).setOnClickListener {
            mostrarManualPDF()
        }

        // Botón configuración: abre SettingsActivity
        findViewById<ImageButton>(R.id.btn_ajustes).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun mostrarManualPDF() {
        // 1. Copiar el PDF de res/raw a cache
        val input = resources.openRawResource(R.raw.manual)
        val outFile = File(cacheDir, "manual.pdf")
        FileOutputStream(outFile).use { it.write(input.readBytes()) }

        // 2. Obtener URI protegido
        val uri = FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            outFile
        )

        // 3. Construir Intent de visualización mediante chooser
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val chooser = Intent.createChooser(viewIntent, "Abrir Manual PDF")

        // 4. Lanzar con manejo de excepción
        try {
            startActivity(chooser)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this,
                "No se encontró ninguna app para abrir PDF. Instala un lector de PDF.",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}