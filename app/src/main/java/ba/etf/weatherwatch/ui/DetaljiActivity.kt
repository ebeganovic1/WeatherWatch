package ba.etf.weatherwatch.ui

import android.content.Context
import android.os.Bundle
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import ba.etf.weatherwatch.R
import ba.etf.weatherwatch.data.WeatherStaticData
import ba.etf.weatherwatch.model.Prognoza
import ba.etf.weatherwatch.viewmodel.DetaljiViewModel

class DetaljiActivity : AppCompatActivity() {

    private val vm: DetaljiViewModel by viewModels()
    private lateinit var naziv: String
    private lateinit var progressBarDetalji: ProgressBar

    private lateinit var tvGlavnaTemp: TextView
    private lateinit var tvGlavniOpis: TextView
    private lateinit var tvOsjecaj: TextView
    private lateinit var tvMinMaxGl: TextView
    private lateinit var ivBg: ImageView
    private lateinit var ivIcon: ImageView
    private lateinit var rvSatna: RecyclerView
    private lateinit var rvDnevna: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalji)

        naziv = intent.getStringExtra("LOKACIJA") ?: ""

        val toolbar = findViewById<Toolbar>(R.id.toolbarDetalji)
        setSupportActionBar(toolbar)
        supportActionBar?.title = naziv
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        progressBarDetalji = findViewById(R.id.progressBarDetalji)
        tvGlavnaTemp  = findViewById(R.id.tvGlavnaTemp)
        tvGlavniOpis  = findViewById(R.id.tvGlavniOpis)
        tvOsjecaj     = findViewById(R.id.tvOsjecaj)
        tvMinMaxGl    = findViewById(R.id.tvMinMaxGlavni)
        ivBg          = findViewById(R.id.ivBgGradient)
        ivIcon        = findViewById(R.id.ivMainWeatherIcon)
        rvSatna       = findViewById(R.id.rvSatnaPrognoza)
        rvDnevna      = findViewById(R.id.rvDnevnaPrognoza)

        vm.prognoza.observe(this) { populateUI(it) }
        vm.isLoading.observe(this) { loading ->
            progressBarDetalji.visibility = if (loading) android.view.View.VISIBLE else android.view.View.GONE
        }
        vm.greska.observe(this) { poruka ->
            if (poruka != null) {
                Snackbar.make(tvGlavnaTemp, poruka, Snackbar.LENGTH_LONG).show()
            }
        }

        // Odmah prikazati mock/keširanu prognozu (sinhrono, bez čekanja na mrežu), pa je
        // osvježiti stvarnim API podacima čim stignu (vm.prognoza observer iznad).
        populateUI(WeatherStaticData.getPrognozu(naziv))

        val lokacija = WeatherStaticData.getSveLokacije().firstOrNull { it.naziv == naziv }
        if (lokacija != null) {
            vm.ucitajPrognozu(lokacija)
        }
    }

    private fun populateUI(prognoza: Prognoza?) {
        val prefs = getSharedPreferences("ww_prefs", Context.MODE_PRIVATE)
        val fahrenheit = prefs.getString("jedinice", "celsius") == "fahrenheit"

        if (prognoza != null) {
            val tempStr = if (fahrenheit)
                "${(prognoza.temperatura * 9f / 5f + 32f).toInt()}°F"
            else "${prognoza.temperatura.toInt()}°"

            val osjecajStr = if (fahrenheit)
                "${getString(R.string.osjecaj_prefix)} ${(prognoza.osjecajTemperature * 9f / 5f + 32f).toInt()}°F"
            else "${getString(R.string.osjecaj_prefix)} ${prognoza.osjecajTemperature.toInt()}°"

            val minMaxStr = if (fahrenheit)
                "${(prognoza.maxTemp * 9f / 5f + 32f).toInt()}°F / ${(prognoza.minTemp * 9f / 5f + 32f).toInt()}°F"
            else "${prognoza.maxTemp.toInt()}° / ${prognoza.minTemp.toInt()}°"

            tvGlavnaTemp.text = tempStr
            tvGlavniOpis.text = prognoza.opisVremena
            tvOsjecaj.text    = osjecajStr
            tvMinMaxGl.text   = minMaxStr

            ivIcon.setImageResource(LokacijaAdapter.weatherIconDrawable(prognoza.vrijemeTipa))
            ivBg.setImageResource(bgDrawable(prognoza.vrijemeTipa))

            rvSatna.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
            rvSatna.adapter = SatnaPrognozeAdapter(prognoza.prognozaPoSatima, fahrenheit)

            rvDnevna.layoutManager = LinearLayoutManager(this)
            rvDnevna.adapter = DnevnaPrognozeAdapter(prognoza.prognozaDani, fahrenheit)

            // Detail fields
            val windStr   = "${prognoza.brzinaVjetra.toInt()} km/h ${prognoza.smjerVjetra}"
            val humStr    = "${prognoza.vlaznost}%"
            val uvStr     = "${prognoza.uvIndeks.toInt()} — ${uvOpis(prognoza.uvIndeks)}"
            val pressStr  = "${prognoza.pritisak} hPa"
            val visStr    = "${prognoza.vidljivost} km"
            val cloudStr  = "${prognoza.oblacnost}%"
            val rainStr   = if (prognoza.padavine != null) "${prognoza.padavine.toInt()} mm" else "0 mm"

            findViewById<TextView>(R.id.tvVjetar).text    = windStr
            findViewById<TextView>(R.id.tvVlaznost).text  = humStr
            findViewById<TextView>(R.id.tvUvIndeks).text  = uvStr
            findViewById<TextView>(R.id.tvPritisak).text  = pressStr
            findViewById<TextView>(R.id.tvVidljivost).text = visStr
            findViewById<TextView>(R.id.tvOblacnost).text = cloudStr
            findViewById<TextView>(R.id.tvPadavine).text  = rainStr
        } else {
            tvGlavnaTemp.text = if (fahrenheit) "--°F" else "--°"
            tvGlavniOpis.text = ""
            tvOsjecaj.text    = ""
            tvMinMaxGl.text   = ""
        }
    }

    private fun bgDrawable(vrijemeTipa: String) = when (vrijemeTipa) {
        "sunny"         -> R.drawable.bg_sunny
        "partly_cloudy" -> R.drawable.bg_partly_cloudy
        "cloudy"        -> R.drawable.bg_cloudy
        "rainy"         -> R.drawable.bg_rainy
        "snowy"         -> R.drawable.bg_snowy
        "stormy"        -> R.drawable.bg_stormy
        "foggy"         -> R.drawable.bg_foggy
        else            -> R.drawable.bg_cloudy
    }

    private fun uvOpis(uv: Float) = when {
        uv <= 2 -> "Nizak"
        uv <= 5 -> "Umjeren"
        uv <= 7 -> "Visok"
        uv <= 10 -> "Veoma visok"
        else -> "Ekstreman"
    }
}
