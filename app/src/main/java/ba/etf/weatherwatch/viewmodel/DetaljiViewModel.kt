package ba.etf.weatherwatch.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ba.etf.weatherwatch.WeatherWatchApplication
import ba.etf.weatherwatch.model.Lokacija
import ba.etf.weatherwatch.model.Prognoza
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetaljiViewModel : ViewModel() {

    private val repository get() = WeatherWatchApplication.instance.repository

    private val _prognoza = MutableLiveData<Prognoza?>(null)
    val prognoza: LiveData<Prognoza?> = _prognoza

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _greska = MutableLiveData<String?>(null)
    val greska: LiveData<String?> = _greska

    fun ucitajPrognozu(lokacija: Lokacija) {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            val rezultat = repository.dohvatiPrognozu(lokacija)
            val izKesa = repository.posljednjiPozivIzKesa
            withContext(Dispatchers.Main) {
                _isLoading.value = false
                _prognoza.value = rezultat
                _greska.value = when {
                    rezultat == null -> "Nema dostupnih podataka"
                    izKesa -> "Prikazuju se keširani podaci"
                    else -> null
                }
            }
        }
    }
}
