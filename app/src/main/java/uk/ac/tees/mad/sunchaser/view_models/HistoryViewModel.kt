package uk.ac.tees.mad.sunchaser.view_models

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import uk.ac.tees.mad.sunchaser.data.SunChaserDatabase

data class DayBar(val label: String, val minutes: Int)

class HistoryViewModel(app: Application) : AndroidViewModel(app) {

    private val dao = SunChaserDatabase.get(app).dailyLightDao()

    val lastSeven: StateFlow<List<DayBar>> = dao.lastSevenDays()
        .map { rows ->
            rows.map { DayBar(dayLabel(it.date), it.brightSeconds / 60) }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private fun dayLabel(isoDate: String): String {
        // "2026-11-29" -> "29/11"
        val parts = isoDate.split("-")
        return if (parts.size == 3) "${parts[2]}/${parts[1]}" else isoDate
    }
}
