package ba.etf.weatherwatch.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ba.etf.weatherwatch.R
import ba.etf.weatherwatch.model.DnevnaPrognoza

class DnevnaPrognozeAdapter(
    private val items: List<DnevnaPrognoza>,
    private val fahrenheit: Boolean
) : RecyclerView.Adapter<DnevnaPrognozeAdapter.VH>() {

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvDan:      TextView  = v.findViewById(R.id.tvDan)
        val ivIcon:     ImageView = v.findViewById(R.id.ivDnevnaIkona)
        val tvPadavine: TextView  = v.findViewById(R.id.tvDnevnaPadavine)
        val tvMin:      TextView  = v.findViewById(R.id.tvDnevnaMin)
        val tvMax:      TextView  = v.findViewById(R.id.tvDnevnaMax)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_dnevna_prognoza, parent, false)
        return VH(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = items[pos]
        h.tvDan.text = item.dan
        h.tvPadavine.text = if (item.padavinePostotak > 0) "${item.padavinePostotak}%" else ""
        if (fahrenheit) {
            h.tvMin.text = "${(item.minTemp * 9f / 5f + 32f).toInt()}°F"
            h.tvMax.text = "${(item.maxTemp * 9f / 5f + 32f).toInt()}°F"
        } else {
            h.tvMin.text = "${item.minTemp.toInt()}°"
            h.tvMax.text = "${item.maxTemp.toInt()}°"
        }
        h.ivIcon.setImageResource(iconForType(item.vrijemeTipa))
    }

    private fun iconForType(t: String) = when (t) {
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
