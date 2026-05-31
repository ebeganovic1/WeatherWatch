package ba.etf.weatherwatch.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import ba.etf.weatherwatch.R
import ba.etf.weatherwatch.model.SatnaPrognoza

class SatnaPrognozeAdapter(
    private val items: List<SatnaPrognoza>,
    private val fahrenheit: Boolean
) : RecyclerView.Adapter<SatnaPrognozeAdapter.VH>() {

    inner class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvSat:       TextView  = v.findViewById(R.id.tvSat)
        val ivIcon:      ImageView = v.findViewById(R.id.ivSatnaIkona)
        val tvTemp:      TextView  = v.findViewById(R.id.tvSatnaTemp)
        val tvPadavine:  TextView  = v.findViewById(R.id.tvSatnaPadavine)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_satna_prognoza, parent, false)
        return VH(v)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(h: VH, pos: Int) {
        val item = items[pos]
        h.tvSat.text = item.sat
        h.tvTemp.text = if (fahrenheit)
            "${(item.temperatura * 9f / 5f + 32f).toInt()}°F"
        else "${item.temperatura.toInt()}°"
        h.tvPadavine.text = if (item.padavinePostotak > 0) "${item.padavinePostotak}%" else ""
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
