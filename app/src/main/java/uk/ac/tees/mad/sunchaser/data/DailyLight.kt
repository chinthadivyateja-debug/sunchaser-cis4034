package uk.ac.tees.mad.sunchaser.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_light")
data class DailyLight(
    @PrimaryKey val date: String,        // ISO date, e.g. "2026-11-29"
    val brightSeconds: Int = 0
)
