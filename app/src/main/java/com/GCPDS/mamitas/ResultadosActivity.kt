package com.GCPDS.mamitas

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.chaquo.python.Python
import com.github.chrisbanes.photoview.PhotoView
import com.google.android.material.navigation.NavigationView
import com.chaquo.python.android.AndroidPlatform
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.bumptech.glide.load.resource.gif.GifDrawable
import androidx.vectordrawable.graphics.drawable.Animatable2Compat
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestOptions
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import android.content.Context

class ResultadosActivity : AppCompatActivity(),
    NavigationView.OnNavigationItemSelectedListener {

    private lateinit var toggle: ActionBarDrawerToggle
    private val prefs by lazy { getSharedPreferences("app_prefs", MODE_PRIVATE) }

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.onAttach(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!Python.isStarted()) {
            Python.start(AndroidPlatform(this))
        }
        setContentView(R.layout.activity_resultados)

        // Edge-to-edge padding
        val drawer = findViewById<androidx.drawerlayout.widget.DrawerLayout>(R.id.drawer_layout)
        ViewCompat.setOnApplyWindowInsetsListener(drawer) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom)
            insets
        }

        // Toolbar + drawer
        val toolbar = findViewById<com.google.android.material.appbar.MaterialToolbar>(R.id.toolbarResultados)
        setSupportActionBar(toolbar)
        toggle = ActionBarDrawerToggle(
            this, drawer, toolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close
        )
        drawer.addDrawerListener(toggle)
        toggle.syncState()
        findViewById<com.google.android.material.navigation.NavigationView>(R.id.nav_view)
            .setNavigationItemSelectedListener(this)

        // Vistas
        val btnSelect = findViewById<Button>(R.id.btnSelectPaciente)
        val ivGif      = findViewById<PhotoView>(R.id.ivGif)
        val chart      = findViewById<LineChart>(R.id.lineChart)
        val legendCont = findViewById<LinearLayout>(R.id.legendContainer)

        btnSelect.setOnClickListener {
            val patientDirs = prefs.getStringSet("patients", emptySet())!!
                .toMutableList().apply { add(getString(R.string.cancel)) }

            AlertDialog.Builder(this, R.style.AlertDialogCustom)
                .setTitle(R.string.title_select_patient)
                .setItems(patientDirs.toTypedArray()) { dialog, which ->
                    val choice = patientDirs[which]
                    if (choice != getString(R.string.cancel)) {
                        dialog.dismiss()
                        // 1) anim GIF
                        generarYMostrarGif(choice, ivGif)
                        // 2) gráfica de temperatura
                        generarYMostrarChart(choice, chart, legendCont)
                    }
                }
                .show()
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

    private fun generarYMostrarGif(folderName: String, ivGif: PhotoView) {
        val py = Python.getInstance()
        val patientPath = File(filesDir, folderName).absolutePath
        val gifPath = py.getModule("gif")
            .callAttr("make_gif", patientPath)
            .toString()

        // Carga con Glide como GIF
        Glide.with(this)
            .asGif()
            .load(File(gifPath))
            .listener(object : RequestListener<GifDrawable> {
                override fun onResourceReady(
                    resource: GifDrawable,
                    model: Any?,
                    target: Target<GifDrawable>?,
                    dataSource: com.bumptech.glide.load.DataSource?,
                    isFirstResource: Boolean
                ): Boolean {
                    // 1) Reproducir sólo 1 vez
                    resource.setLoopCount(1)
                    // 2) Cuando termine, detener en el último frame
                    resource.registerAnimationCallback(object : Animatable2Compat.AnimationCallback() {
                        override fun onAnimationEnd(drawable: Drawable?) {
                            resource.stop()
                        }
                    })
                    return false  // dejamos que Glide ponga el drawable en el ImageView
                }
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<GifDrawable>?,
                    isFirstResource: Boolean
                ) = false
            })
            .into(ivGif)

        // Al hacer click, recargar exactamente igual para reiniciar la animación
        ivGif.setOnClickListener {
            Glide.with(this)
                .asGif()
                .load(File(gifPath))
                .apply(RequestOptions().diskCacheStrategy(DiskCacheStrategy.NONE))
                .listener(object : RequestListener<GifDrawable> {
                    override fun onResourceReady(
                        resource: GifDrawable,
                        model: Any?,
                        target: Target<GifDrawable>?,
                        dataSource: com.bumptech.glide.load.DataSource?,
                        isFirstResource: Boolean
                    ): Boolean {
                        resource.setLoopCount(1)
                        resource.registerAnimationCallback(object : Animatable2Compat.AnimationCallback() {
                            override fun onAnimationEnd(drawable: Drawable?) {
                                resource.stop()
                            }
                        })
                        return false
                    }
                    override fun onLoadFailed(
                        e: GlideException?,
                        model: Any?,
                        target: Target<GifDrawable>?,
                        isFirstResource: Boolean
                    ) = false
                })
                .into(ivGif)
        }
    }

    private fun generarYMostrarChart(
        folderName: String,
        chart: LineChart,
        legendCont: LinearLayout
    ) {
        // 1) leemos todas las tN de Temperaturas
        val base = File(filesDir, folderName)
        val tempsDir = File(base, "Temperaturas")
        val tFolders = tempsDir.listFiles { f -> f.isDirectory }
            ?.sortedBy { it.name.removePrefix("t").toInt() } ?: return

        // 2) construimos series
        val seriesMap = mutableMapOf<String, MutableList<Entry>>()
        tFolders.forEachIndexed { idx, dir ->
            val js = JSONObject(File(dir, "data.json").readText())
            js.keys().forEach { key ->
                val temp = js.getDouble(key).toFloat()
                seriesMap.getOrPut(key) { mutableListOf() }
                    .add(Entry(idx.toFloat(), temp))
            }
        }

        // 3) LineDataSets
        val labels = tFolders.map { it.name } // ["t0","t1",...]
        val COLORS = ChartActivity.COLORS
        val dataSets = seriesMap.entries.mapIndexed { i, (label, entries) ->
            LineDataSet(entries, label).apply {
                color     = COLORS[i % COLORS.size]
                lineWidth = 2f
                setDrawValues(false)
            }
        }

        // 4) configurar chart
        chart.data = LineData(dataSets)
        chart.description.isEnabled = false
        chart.setTouchEnabled(true)
        chart.isDragEnabled   = true
        chart.setScaleEnabled(true)
        chart.setPinchZoom(true)
        chart.legend.isWordWrapEnabled = true

        chart.xAxis.apply {
            valueFormatter = IndexAxisValueFormatter(labels)
            granularity    = 1f
            setLabelCount(labels.size, true)
        }

        chart.invalidate()
        chart.visibility = View.VISIBLE

        // 5) legend interactiva
        legendCont.removeAllViews()
        dataSets.forEach { set ->
            val cb = CheckBox(this).apply {
                text      = set.label
                isChecked = true
                setTextColor(set.color)
                setOnCheckedChangeListener { _, checked ->
                    set.isVisible = checked
                    chart.data.notifyDataChanged()
                    chart.notifyDataSetChanged()
                    chart.invalidate()
                }
            }
            legendCont.addView(cb)
        }
        (legendCont.parent as View).visibility = View.VISIBLE
    }

    override fun onOptionsItemSelected(item: MenuItem) =
        if (toggle.onOptionsItemSelected(item)) true else super.onOptionsItemSelected(item)

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_home     -> startActivity(Intent(this, MainActivity::class.java))
            R.id.nav_pacientes  -> startActivity(Intent(this, FormularioActivity::class.java))
            R.id.nav_analisis   -> startActivity(Intent(this, MamitasAppActivity::class.java))
            R.id.nav_database -> startActivity(Intent(this, BaseDeDatosActivity::class.java))
            R.id.nav_resultados  -> { /* ya estás */ }
            R.id.nav_help -> mostrarManualPDF()
        }
        findViewById<androidx.drawerlayout.widget.DrawerLayout>(R.id.drawer_layout)
            .closeDrawers()
        return true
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
        val chooser = Intent.createChooser(viewIntent, getString(R.string.open_pdf_manual))

        // 4. Lanzar con manejo de excepción
        try {
            startActivity(chooser)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this,
                getString(R.string.no_pdf_app_found),
                Toast.LENGTH_LONG
            ).show()
        }
    }
}