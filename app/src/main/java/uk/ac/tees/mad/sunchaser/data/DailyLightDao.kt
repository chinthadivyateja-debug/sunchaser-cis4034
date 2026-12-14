package uk.ac.tees.mad.sunchaser.data

import androidx.room.Dao
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyLightDao {

    @Query("SELECT * FROM daily_light ORDER BY date DESC LIMIT 7")
    fun lastSevenDays(): Flow<List<DailyLight>>

    @Query("SELECT brightSeconds FROM daily_light WHERE date = :date")
    fun secondsOn(date: String): Flow<Int?>

    @Query("INSERT OR IGNORE INTO daily_light(date, brightSeconds) VALUES(:date, 0)")
    suspend fun ensureRow(date: String)

    @Query("UPDATE daily_light SET brightSeconds = brightSeconds + :seconds WHERE date = :date")
    suspend fun bumpSeconds(date: String, seconds: Int)

    suspend fun addSeconds(date: String, seconds: Int) {
        ensureRow(date)
        bumpSeconds(date, seconds)
    }
}
