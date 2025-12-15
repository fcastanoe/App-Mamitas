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

class MainActivity : AppCompatActivity(),
    NavigationView.OnNavigationItemSelectedListener {

    // ViewBinding
    private lateinit var binding: ActivityMainBinding

    // Toggle para el DrawerLayout ↔ hamburguesa
    private lateinit var toggle: ActionBarDrawerToggle

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Inflar el layout con ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Configurar la Toolbar como ActionBar
        setSupportActionBar(binding.toolbar)

        // Inicializar y sincronizar el toggle (Drawer ↔ hamburguesa)
        toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            binding.toolbar,
            R.string.navigation_drawer_open,
            R.string.navigation_drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Asignar listener al NavigationView
        binding.navView.setNavigationItemSelectedListener(this)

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

        // Botón análisis: abre la pantalla de análisis (por ejemplo AnalisisActivity)
        findViewById<ImageButton>(R.id.btn_mas).setOnClickListener {
            startActivity(Intent(this, MamitasAppActivity::class.java))
        }

        // Botón configuración: abre SettingsActivity
        findViewById<ImageButton>(R.id.btn_ajustes).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Permite que el toggle controle la apertura/cierre del Drawer
        if (toggle.onOptionsItemSelected(item)) {
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        // Manejo de selección de ítems del drawer
        when (item.itemId) {
            R.id.nav_home-> {
                // Si quisieras refrescar la misma Activity:
                // recreate()
            }
            R.id.nav_pacientes-> startActivity(Intent(this, FormularioActivity::class.java))
            R.id.nav_analisis   -> startActivity(Intent(this, MamitasAppActivity::class.java))
            R.id.nav_resultados  -> startActivity(Intent(this, ResultadosActivity::class.java))
            R.id.nav_database-> startActivity(Intent(this, BaseDeDatosActivity::class.java))
            R.id.nav_help -> mostrarManualPDF()
        }
        binding.drawerLayout.closeDrawers()
        return true
    }

    override fun onBackPressed() {
        // Si el drawer está abierto, ciérralo en lugar de salir
        if (binding.drawerLayout.isDrawerOpen(binding.navView)) {
            binding.drawerLayout.closeDrawers()
        } else {
            super.onBackPressed()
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