package ba.etf.weatherwatch.data

import ba.etf.weatherwatch.model.Grad

object GradStaticData {

    private val gradovi: List<Grad> = listOf(
        // Bosna i Hercegovina
        Grad("Sarajevo",     "Bosna i Hercegovina", 43.85, 18.39),
        Grad("Mostar",       "Bosna i Hercegovina", 43.34, 17.81),
        Grad("Banja Luka",   "Bosna i Hercegovina", 44.77, 17.19),
        Grad("Tuzla",        "Bosna i Hercegovina", 44.53, 18.67),
        Grad("Zenica",       "Bosna i Hercegovina", 44.20, 17.91),
        // Srbija
        Grad("Beograd",      "Srbija", 44.80, 20.47),
        Grad("Novi Sad",     "Srbija", 45.25, 19.83),
        Grad("Niš",          "Srbija", 43.32, 21.90),
        Grad("Kragujevac",   "Srbija", 44.01, 20.91),
        // Hrvatska
        Grad("Zagreb",       "Hrvatska", 45.81, 15.98),
        Grad("Split",        "Hrvatska", 43.51, 16.44),
        Grad("Rijeka",       "Hrvatska", 45.33, 14.44),
        Grad("Osijek",       "Hrvatska", 45.55, 18.69),
        // Slovenija
        Grad("Ljubljana",    "Slovenija", 46.06, 14.51),
        Grad("Maribor",      "Slovenija", 46.55, 15.65),
        Grad("Celje",        "Slovenija", 46.23, 15.27),
        Grad("Kranj",        "Slovenija", 46.23, 14.35),
        // Crna Gora
        Grad("Podgorica",    "Crna Gora", 42.44, 19.26),
        Grad("Nikšić",       "Crna Gora", 42.77, 18.94),
        Grad("Bar",          "Crna Gora", 42.09, 19.10),
        Grad("Bijelo Polje", "Crna Gora", 43.03, 19.74),
        // Sjeverna Makedonija
        Grad("Skoplje",      "Sjeverna Makedonija", 42.00, 21.43),
        Grad("Bitola",       "Sjeverna Makedonija", 41.03, 21.33),
        Grad("Kumanovo",     "Sjeverna Makedonija", 42.13, 21.72),
        Grad("Tetovo",       "Sjeverna Makedonija", 42.01, 20.97)
    )

    fun getGradoviIzDrzave(nazivDrzave: String): List<Grad> =
        gradovi.filter { it.nazivDrzave == nazivDrzave }

    fun getGradoviZaDodavanje(nazivDrzave: String): List<Grad> {
        val korisnickiNazivi = WeatherStaticData.getLokacijeKorisnika().map { it.naziv }.toSet()
        return getGradoviIzDrzave(nazivDrzave).filter { it.naziv !in korisnickiNazivi }
    }
}
