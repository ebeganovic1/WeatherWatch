package ba.etf.weatherwatch.network

import ba.etf.weatherwatch.model.DnevnaPrognoza
import ba.etf.weatherwatch.model.Prognoza
import ba.etf.weatherwatch.model.SatnaPrognoza
import ba.etf.weatherwatch.model.api.DailyData
import ba.etf.weatherwatch.model.api.HourlyData
import ba.etf.weatherwatch.model.api.OpenMeteoResponse
import java.time.DayOfWeek
import java.time.LocalDate

object WeatherMapper {

    private val KOMPASNI_SMJEROVI = listOf("S", "SI", "I", "JI", "J", "JZ", "Z", "SZ")

    private val DANI_SEDMICE = mapOf(
        DayOfWeek.MONDAY to "Pon",
        DayOfWeek.TUESDAY to "Uto",
        DayOfWeek.WEDNESDAY to "Sri",
        DayOfWeek.THURSDAY to "Čet",
        DayOfWeek.FRIDAY to "Pet",
        DayOfWeek.SATURDAY to "Sub",
        DayOfWeek.SUNDAY to "Ned"
    )

    fun wmoUVrijemeTip(kod: Int): String = when (kod) {
        0, 1 -> "sunny"
        2 -> "partly_cloudy"
        3 -> "cloudy"
        45, 48 -> "foggy"
        51, 53, 55, 61, 63, 65, 80, 81, 82 -> "rainy"
        71, 73, 75, 77, 85, 86 -> "snowy"
        95, 96, 99 -> "stormy"
        else -> "cloudy"
    }

    fun wmoUOpis(kod: Int): String = when (kod) {
        0 -> "Vedro nebo"
        1 -> "Pretežno vedro"
        2 -> "Djelimično oblačno"
        3 -> "Oblačno"
        45 -> "Magla"
        48 -> "Mraz magla"
        51 -> "Lagana rosulja"
        53 -> "Umjerena rosulja"
        55 -> "Gusta rosulja"
        61 -> "Lagana kiša"
        63 -> "Umjerena kiša"
        65 -> "Jaka kiša"
        71 -> "Lagani snijeg"
        73 -> "Umjeren snijeg"
        75 -> "Jaki snijeg"
        77 -> "Zrna snijega"
        80 -> "Lagani pljuskovi"
        81 -> "Umjereni pljuskovi"
        82 -> "Jaki pljuskovi"
        85 -> "Lagani snježni pljuskovi"
        86 -> "Jaki snježni pljuskovi"
        95 -> "Grmljavinska oluja"
        96 -> "Grmljavina s laganim gradom"
        99 -> "Grmljavina s jakim gradom"
        else -> "Nepoznato vrijeme"
    }

    fun stupnjeviUSmjer(stepeni: Int): String {
        val normalizovano = ((stepeni % 360) + 360) % 360
        val indeks = ((normalizovano + 22) / 45) % 8
        return KOMPASNI_SMJEROVI[indeks]
    }

    fun mapirajSatnuPrognozu(hourly: HourlyData): List<SatnaPrognoza> =
        (0 until 24).map { i ->
            SatnaPrognoza(
                sat = hourly.time[i].substringAfter('T'),
                temperatura = hourly.temperatura[i],
                vrijemeTipa = wmoUVrijemeTip(hourly.weatherCode[i]),
                padavinePostotak = hourly.padavinePosto[i]
            )
        }

    fun mapirajDnevnuPrognozu(daily: DailyData): List<DnevnaPrognoza> =
        (0 until 7).map { i ->
            DnevnaPrognoza(
                dan = DANI_SEDMICE[LocalDate.parse(daily.time[i]).dayOfWeek] ?: "",
                minTemp = daily.minTemp[i],
                maxTemp = daily.maxTemp[i],
                vrijemeTipa = wmoUVrijemeTip(daily.weatherCode[i]),
                padavinePostotak = daily.padavinePosto[i]
            )
        }

    fun mapirajResponse(nazivLokacije: String, response: OpenMeteoResponse): Prognoza {
        val current = response.current
        return Prognoza(
            nazivLokacije = nazivLokacije,
            temperatura = current.temperatura,
            osjecajTemperature = current.osjecajTemperature,
            opisVremena = wmoUOpis(current.weatherCode),
            brzinaVjetra = current.brzinaVjetra,
            smjerVjetra = stupnjeviUSmjer(current.smjerVjetraStupnjevi),
            uvIndeks = current.uvIndeks,
            padavine = if (current.padavine == 0f) null else current.padavine,
            vlaznost = current.vlaznost,
            pritisak = current.pritisak.toInt(),
            vidljivost = 10,
            oblacnost = current.oblacnost,
            minTemp = response.daily.minTemp[0],
            maxTemp = response.daily.maxTemp[0],
            vrijemeTipa = wmoUVrijemeTip(current.weatherCode),
            prognozaPoSatima = mapirajSatnuPrognozu(response.hourly),
            prognozaDani = mapirajDnevnuPrognozu(response.daily)
        )
    }
}
