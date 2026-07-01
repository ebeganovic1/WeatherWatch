package ba.etf.weatherwatch.repository

import ba.etf.weatherwatch.data.local.LokacijaDao
import ba.etf.weatherwatch.data.local.LokacijaEntity
import ba.etf.weatherwatch.data.local.PrognozaDao
import ba.etf.weatherwatch.data.local.PrognozaEntity
import ba.etf.weatherwatch.data.local.PrognozaEntityMapper
import ba.etf.weatherwatch.model.Lokacija
import ba.etf.weatherwatch.model.Prognoza
import ba.etf.weatherwatch.network.WeatherApiService
import ba.etf.weatherwatch.network.WeatherMapper
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import java.io.IOException

class WeatherRepository(
    private val apiService: WeatherApiService,
    private val prognozaDao: PrognozaDao,
    private val lokacijaDao: LokacijaDao
) {

    /** true ako je posljednji poziv dohvatiPrognozu() vratio podatke iz Room keša (API nije uspio). */
    var posljednjiPozivIzKesa: Boolean = false
        private set

    suspend fun dohvatiPrognozu(lokacija: Lokacija): Prognoza? {
        return try {
            val response = apiService.getForecast(
                latitude = lokacija.latitude,
                longitude = lokacija.longitude,
                current = CURRENT_PARAMS,
                hourly = HOURLY_PARAMS,
                daily = DAILY_PARAMS
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val prognoza = WeatherMapper.mapirajResponse(lokacija.naziv, body)
                prognozaDao.spremi(PrognozaEntityMapper.prognozaUEntity(prognoza))
                posljednjiPozivIzKesa = false
                prognoza
            } else {
                fallbackIzKesa(lokacija.naziv)
            }
        } catch (e: IOException) {
            fallbackIzKesa(lokacija.naziv)
        }
    }

    private suspend fun fallbackIzKesa(naziv: String): Prognoza? {
        posljednjiPozivIzKesa = true
        return prognozaDao.getByNaziv(naziv)?.let { PrognozaEntityMapper.entityUPrognoza(it) }
    }

    suspend fun osvjeziSveLokacije(lokacije: List<Lokacija>) {
        coroutineScope {
            lokacije.map { lokacija -> async { dohvatiPrognozu(lokacija) } }.awaitAll()
        }
    }

    suspend fun salvaLokaciju(lokacija: Lokacija) {
        lokacijaDao.salva(
            LokacijaEntity(
                naziv = lokacija.naziv,
                drzava = lokacija.drzava,
                latitude = lokacija.latitude,
                longitude = lokacija.longitude,
                tipPrikaza = lokacija.tipPrikaza,
                korisnikUpisan = true
            )
        )
    }

    suspend fun getSacuvaneLokacije(): List<Lokacija> =
        lokacijaDao.getAll().map {
            Lokacija(
                naziv = it.naziv,
                drzava = it.drzava,
                latitude = it.latitude,
                longitude = it.longitude,
                tipPrikaza = it.tipPrikaza,
                korisnikUpisan = it.korisnikUpisan
            )
        }

    fun getKeširanePrognoze(): Flow<List<PrognozaEntity>> = prognozaDao.getAll()

    suspend fun obrisiKes() = prognozaDao.obrisiSve()

    fun getBrojKesiranih(): Flow<Int> = prognozaDao.getBrojKesiranih()

    companion object {
        const val CURRENT_PARAMS = "temperature_2m,apparent_temperature,precipitation," +
            "weather_code,wind_speed_10m,wind_direction_10m," +
            "relative_humidity_2m,pressure_msl,cloud_cover,uv_index"
        const val HOURLY_PARAMS = "temperature_2m,weather_code,precipitation_probability"
        const val DAILY_PARAMS = "weather_code,temperature_2m_max,temperature_2m_min," +
            "precipitation_probability_max"
    }
}
