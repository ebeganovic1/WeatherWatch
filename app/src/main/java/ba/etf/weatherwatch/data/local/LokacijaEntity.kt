package ba.etf.weatherwatch.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lokacije")
data class LokacijaEntity(
    @PrimaryKey
    val naziv: String,
    @ColumnInfo val drzava: String,
    @ColumnInfo val latitude: Double,
    @ColumnInfo val longitude: Double,
    @ColumnInfo val tipPrikaza: String,
    @ColumnInfo val korisnikUpisan: Boolean
)
