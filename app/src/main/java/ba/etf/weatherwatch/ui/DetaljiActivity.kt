package ba.etf.weatherwatch.ui

import android.content.Context
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import ba.etf.weatherwatch.R
import ba.etf.weatherwatch.data.WeatherStaticData

class DetaljiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeHelper.apply(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalji)

        val naziv = intent.getStringExtra("LOKACIJA") ?: ""
        val prognoza = WeatherStaticData.getPrognozu(naziv)

        val toolbar = findViewById<Toolbar>(R.id.toolbarDetalji)
        setSupportActionBar(toolbar)
        supportActionBar?.title = naziv
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val prefs = getSharedPreferences("ww_prefs", Context.MODE_PRIVATE)
        val fahrenheit = prefs.getString("jedinice", "celsius") == "fahrenheit"

        val tvGlavnaTemp  = findViewById<TextView>(R.id.tvGlavnaTemp)
        val tvGlavniOpis  = findViewById<TextView>(R.id.tvGlavniOpis)
        val tvOsjecaj     = findViewById<TextView>(R.id.tvOsjecaj)
        val tvMinMaxGl    = findViewById<TextView>(R.id.tvMinMaxGlavni)
        val ivBg          = findViewById<ImageView>(R.id.ivBgGradient)
        val ivIcon        = findViewById<ImageView>(R.id.ivMainWeatherIcon)
        val rvSatna       = findViewById<RecyclerView>(R.id.rvSatnaPrognoza)
        val rvDnevna      = findViewById<RecyclerView>(R.id.rvDnevnaPrognoza)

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
