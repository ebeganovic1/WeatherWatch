package ba.etf.weatherwatch.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.etf.weatherwatch.WeatherWatchApplication
import ba.etf.weatherwatch.data.DrzavaStaticData
import ba.etf.weatherwatch.data.GradStaticData
import ba.etf.weatherwatch.data.WeatherStaticData
import ba.etf.weatherwatch.model.Drzava
import ba.etf.weatherwatch.model.Grad
import ba.etf.weatherwatch.model.Lokacija
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel : ViewModel() {

    private val repository get() = WeatherWatchApplication.instance.repository

    val filterOpcije = listOf(
        "Sve moje lokacije",
        "Sve lokacije",
        "Vedro",
        "Padavine",
        "Ekstremne temperature"
    )

    val tipOpcije = listOf("Po satu", "Po danu", "Sedmično")

    val sveDrzave: List<Drzava> = DrzavaStaticData.getAll()

    private val _filterovaneLokacije = MutableLiveData<List<Lokacija>>()
    val filterovaneLokacije: LiveData<List<Lokacija>> = _filterovaneLokacije

    private val _gradoviZaDrzavu = MutableLiveData<List<Grad>>(emptyList())
    val gradoviZaDrzavu: LiveData<List<Grad>> = _gradoviZaDrzavu

    private val _dugmeEnabled = MutableLiveData(false)
    val dugmeEnabled: LiveData<Boolean> = _dugmeEnabled

    private val _odabranaDrzava = MutableLiveData<Drzava?>(null)
    val odabranaDrzava: LiveData<Drzava?> = _odabranaDrzava

    private val _odabraniGrad = MutableLiveData<Grad?>(null)
    val odabraniGrad: LiveData<Grad?> = _odabraniGrad

    private val _odabraniTip = MutableLiveData<String?>(null)
    val odabraniTip: LiveData<String?> = _odabraniTip

    private val _odabraniFilter = MutableLiveData("Sve moje lokacije")
    val odabraniFilter: LiveData<String> = _odabraniFilter

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _greska = MutableLiveData<String?>(null)
    val greska: LiveData<String?> = _greska

    init {
        postaviFilter("Sve moje lokacije")
    }

    fun ucitajSacuvaneLokacije() {
        viewModelScope.launch(Dispatchers.IO) {
            val sacuvane = repository.getSacuvaneLokacije()
            sacuvane.forEach { WeatherStaticData.dodajLokaciju(it) }
            withContext(Dispatchers.Main) {
                postaviFilter(_odabraniFilter.value ?: "Sve moje lokacije")
            }
        }
    }

    fun osvjeziSveLokacije() {
        _isLoading.value = true
        _greska.value = null
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.osvjeziSveLokacije(WeatherStaticData.getLokacijeKorisnika())
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _greska.value = "Greška pri dohvatanju podataka. Prikazuju se keširani podaci."
                }
            }
            withContext(Dispatchers.Main) {
                _isLoading.value = false
                postaviFilter(_odabraniFilter.value ?: "Sve moje lokacije")
            }
        }
    }

    fun postaviFilter(filter: String) {
        _odabraniFilter.value = filter
        _filterovaneLokacije.value = when (filter) {
            "Sve moje lokacije"      -> WeatherStaticData.getLokacijeKorisnika()
            "Sve lokacije"           -> WeatherStaticData.getSveLokacije()
            "Vedro"                  -> WeatherStaticData.getLokacijeKorisnika()
                .filter { WeatherStaticData.getStatus(it.naziv) in listOf("Vedro", "Toplo") }
            "Padavine"               -> WeatherStaticData.getLokacijeKorisnika()
                .filter { WeatherStaticData.getStatus(it.naziv) in listOf("Padavine", "Oluja") }
            "Ekstremne temperature"  -> WeatherStaticData.getLokacijeKorisnika()
                .filter {
                    val p = WeatherStaticData.getPrognozu(it.naziv)
                    p != null && (p.temperatura < 0 || p.temperatura > 35)
                }
            else -> WeatherStaticData.getLokacijeKorisnika()
        }
    }

    fun odaberiDrzavu(drzava: Drzava?) {
        _odabranaDrzava.value = drzava
        _odabraniGrad.value = null
        _gradoviZaDrzavu.value = if (drzava != null)
            GradStaticData.getGradoviZaDodavanje(drzava.naziv)
        else emptyList()
        provjeriDugme()
    }

    fun odaberiGrad(grad: Grad?) {
        _odabraniGrad.value = grad
        provjeriDugme()
    }

    fun odaberiTip(tip: String?) {
        _odabraniTip.value = tip
        provjeriDugme()
    }

    fun dodajLokaciju() {
        val grad = _odabraniGrad.value ?: return
        val tip  = _odabraniTip.value  ?: return
        val lokacija = Lokacija(
            naziv       = grad.naziv,
            drzava      = grad.nazivDrzave,
            latitude    = grad.lat,
            longitude   = grad.lon,
            tipPrikaza  = tip
        )
        WeatherStaticData.dodajLokaciju(lokacija)
        _odabranaDrzava.value = null
        _odabraniGrad.value   = null
        _odabraniTip.value    = null
        _gradoviZaDrzavu.value = emptyList()
        _dugmeEnabled.value    = false
        postaviFilter(_odabraniFilter.value ?: "Sve moje lokacije")

        viewModelScope.launch(Dispatchers.IO) {
            repository.salvaLokaciju(lokacija)
            repository.dohvatiPrognozu(lokacija)
            withContext(Dispatchers.Main) {
                postaviFilter(_odabraniFilter.value ?: "Sve moje lokacije")
            }
        }
    }

    private fun provjeriDugme() {
        _dugmeEnabled.value =
            _odabranaDrzava.value != null &&
            _odabraniGrad.value   != null &&
            _odabraniTip.value    != null
    }
}
