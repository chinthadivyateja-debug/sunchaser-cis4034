package uk.ac.tees.mad.sunchaser.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [DailyLight::class], version = 1, exportSchema = false)
abstract class SunChaserDatabase : RoomDatabase() {

    abstract fun dailyLightDao(): DailyLightDao

    companion object {
        @Volatile private var INSTANCE: SunChaserDatabase? = null

        fun get(context: Context): SunChaserDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SunChaserDatabase::class.java,
                    "sunchaser.db"
                ).build().also { INSTANCE = it }
            }
    }
}
