package com.GCPDS.mamitas

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.navigation.NavigationView
import java.io.File
import java.io.FileOutputStream
import android.content.Context
import com.google.android.material.appbar.MaterialToolbar

class BaseDeDatosActivity : AppCompatActivity() {

    private lateinit var toggle: ActionBarDrawerToggle

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_base_de_datos)

        // 1) Toolbar + Drawer
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        // Asignamos un icono de flecha (usa el que tienes en drawable, por ejemplo ic_arrow_back)
        toolbar.setNavigationIcon(R.drawable.ic_arrow_back)
        // Cuando se pulse la flecha, se vuelve a la actividad anterior
        toolbar.setNavigationOnClickListener {
            finish()
        }


        // 2) Listar “assets/Database” y ordenar naturalmente
        val assetMgr = assets
        val rawCases = assetMgr.list("Database")?.toList() ?: emptyList()
        val cases = rawCases.sortedWith(compareBy { name ->
            // extrae el número tras "Caso_" y lo convierte a Int
            name.substringAfterLast(' ').toIntOrNull() ?: Int.MAX_VALUE
        })


        // 3) RecyclerView con AssetAdapter
        val rvCases = findViewById<RecyclerView>(R.id.rvCases)
        rvCases.layoutManager = LinearLayoutManager(this)
        rvCases.adapter = AssetAdapter(
            items     = cases,
            assetBase = "Database"
        ) { name ->
            // al pulsar “Caso_X” (siempre carpeta), abrimos AssetBrowserActivity
            startActivity(Intent(this, AssetBrowserActivity::class.java).apply {
                putExtra(AssetBrowserActivity.EXTRA_ASSET_PATH, "Database/$name")
            })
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