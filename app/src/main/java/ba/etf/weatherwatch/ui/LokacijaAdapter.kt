package ba.etf.weatherwatch.ui

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import ba.etf.weatherwatch.R
import ba.etf.weatherwatch.data.WeatherStaticData
import ba.etf.weatherwatch.model.Lokacija

class LokacijaAdapter(
    private val context: Context,
    private val onClick: (Lokacija) -> Unit
) : ListAdapter<Lokacija, LokacijaAdapter.ViewHolder>(DIFF) {

    var fahrenheit: Boolean = false

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Lokacija>() {
            override fun areItemsTheSame(a: Lokacija, b: Lokacija) = a.naziv == b.naziv
            override fun areContentsTheSame(a: Lokacija, b: Lokacija) = a == b
        }

        fun weatherIconDrawable(vrijemeTipa: String) = when (vrijemeTipa) {
            "sunny"         -> R.drawable.ic_weather_sunny
            "partly_cloudy" -> R.drawable.ic_weather_partly_cloudy
            "cloudy"        -> R.drawable.ic_weather_cloudy
            "rainy"         -> R.drawable.ic_weather_rainy
            "snowy"         -> R.drawable.ic_weather_snowy
            "stormy"        -> R.drawable.ic_weather_stormy
            "foggy"         -> R.drawable.ic_weather_foggy
            else            -> R.drawable.ic_weather_cloudy
        }
    }

    inner class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val statusIndikator: ImageView = v.findViewById(R.id.statusIndikator)
        val ivWeatherIcon:   ImageView = v.findViewById(R.id.ivWeatherIcon)
        val tvNaziv:         TextView  = v.findViewById(R.id.tvNaziv)
        val tvDrzava:        TextView  = v.findViewById(R.id.tvDrzava)
        val tvOpis:          TextView  = v.findViewById(R.id.tvOpis)
        val tvTip:           TextView  = v.findViewById(R.id.tvTip)
        val tvTemperatura:   TextView  = v.findViewById(R.id.tvTemperatura)
        val tvMinMax:        TextView  = v.findViewById(R.id.tvMinMax)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_lokacija, parent, false)
        return ViewHolder(v)
    }

    override fun onBindViewHolder(h: ViewHolder, position: Int) {
        val lok = getItem(position)
        val prognoza = WeatherStaticData.getPrognozu(lok.naziv)
        val status = WeatherStaticData.getStatus(lok.naziv)

        h.tvNaziv.text   = lok.naziv
        h.tvDrzava.text  = lok.drzava
        h.tvTip.text     = lok.tipPrikaza

        // Status dot
        h.statusIndikator.setImageResource(statusDrawable(status))
        h.statusIndikator.contentDescription = status

        if (prognoza != null) {
            h.ivWeatherIcon.setImageResource(LokacijaAdapter.weatherIconDrawable(prognoza.vrijemeTipa))
            h.tvOpis.text = prognoza.opisVremena
            h.tvTemperatura.text = formatTemp(prognoza.temperatura)
            h.tvMinMax.text      = formatMinMax(prognoza.maxTemp, prognoza.minTemp)
        } else {
            h.ivWeatherIcon.setImageResource(R.drawable.ic_weather_cloudy)
            h.tvOpis.text = ""
            h.tvTemperatura.text = if (fahrenheit) "--°F" else "--°"
            h.tvMinMax.text = ""
        }

        h.itemView.setOnClickListener { onClick(lok) }
    }

    private fun formatTemp(c: Float): String =
        if (fahrenheit) "${(c * 9f / 5f + 32f).toInt()}°F"
        else "${c.toInt()}°"

    private fun formatMinMax(max: Float, min: Float): String =
        if (fahrenheit) "${(max * 9f / 5f + 32f).toInt()}°F / ${(min * 9f / 5f + 32f).toInt()}°F"
        else "${max.toInt()}° / ${min.toInt()}°"

    private fun statusDrawable(status: String) = when (status) {
        "Vedro"    -> R.drawable.ic_dot_green
        "Toplo"    -> R.drawable.ic_dot_yellow
        "Vruće"    -> R.drawable.ic_dot_orange
        "Padavine" -> R.drawable.ic_dot_blue
        "Mraz"     -> R.drawable.ic_dot_blue
        "Oluja"    -> R.drawable.ic_dot_red
        else       -> R.drawable.ic_dot_green
    }

}
