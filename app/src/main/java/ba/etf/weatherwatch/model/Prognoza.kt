package ba.etf.weatherwatch.model

data class SatnaPrognoza(
    val sat: String,
    val temperatura: Float,
    val vrijemeTipa: String,
    val padavinePostotak: Int
)

data class DnevnaPrognoza(
    val dan: String,
    val minTemp: Float,
    val maxTemp: Float,
    val vrijemeTipa: String,
    val padavinePostotak: Int
)

data class Prognoza(
    val nazivLokacije: String,
    val temperatura: Float,
    val osjecajTemperature: Float,
    val opisVremena: String,
    val brzinaVjetra: Float,
    val smjerVjetra: String,
    val uvIndeks: Float,
    val padavine: Float?,
    val vlaznost: Int,
    val pritisak: Int,
    val vidljivost: Int,
    val oblacnost: Int,
    val minTemp: Float,
    val maxTemp: Float,
    val vrijemeTipa: String,
    val prognozaPoSatima: List<SatnaPrognoza>,
    val prognozaDani: List<DnevnaPrognoza>
)
