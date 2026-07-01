package ba.etf.weatherwatch.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prognoze")
data class PrognozaEntity(
    @PrimaryKey
    val nazivLokacije: String,
    @ColumnInfo val temperatura: Float,
    @ColumnInfo val osjecajTemperature: Float,
    @ColumnInfo val opisVremena: String,
    @ColumnInfo val brzinaVjetra: Float,
    @ColumnInfo val smjerVjetra: String,
    @ColumnInfo val uvIndeks: Float,
    @ColumnInfo val padavine: Float?,
    @ColumnInfo val vlaznost: Int,
    @ColumnInfo val pritisak: Int,
    @ColumnInfo val vidljivost: Int,
    @ColumnInfo val oblacnost: Int,
    @ColumnInfo val minTemp: Float,
    @ColumnInfo val maxTemp: Float,
    @ColumnInfo val vrijemeTipa: String,
    @ColumnInfo val prognozaPoSatimaJson: String,
    @ColumnInfo val prognozaDaniJson: String,
    @ColumnInfo val vrijemeAzuriranja: Long
)
