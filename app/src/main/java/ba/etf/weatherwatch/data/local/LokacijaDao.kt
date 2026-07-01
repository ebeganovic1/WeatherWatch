package ba.etf.weatherwatch.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LokacijaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salva(lokacija: LokacijaEntity)

    @Query("SELECT * FROM lokacije ORDER BY naziv ASC")
    suspend fun getAll(): List<LokacijaEntity>

    @Query("DELETE FROM lokacije WHERE naziv = :naziv")
    suspend fun obrisi(naziv: String)
}
