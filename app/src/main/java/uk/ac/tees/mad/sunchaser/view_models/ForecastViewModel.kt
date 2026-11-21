// =============================================================
// ForecastViewModel.kt
//
// Fetches tomorrow's forecast from Open-Meteo.
// Exposes its state as a StateFlow of Loading / Success / Error,
// so the Forecast screen can react automatically.
//
// For Sprint 2 the location is hardcoded to Teesside University,
// Middlesbrough. In a later sprint we will add runtime location
// permission and use the real device location.
// =============================================================

package uk.ac.tees.mad.sunchaser.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import uk.ac.tees.mad.sunchaser.api.OpenMeteoClient
import uk.ac.tees.mad.sunchaser.data.DailyForecast

sealed class ForecastState {
    object Loading : ForecastState()
    data class Success(val forecast: DailyForecast) : ForecastState()
    data class Error(val message: String) : ForecastState()
}

class ForecastViewModel : ViewModel() {

    // Teesside University, Middlesbrough — Sprint 2 default.
    private val latitude: Double = 54.5742
    private val longitude: Double = -1.2349

    private val _state = MutableStateFlow<ForecastState>(ForecastState.Loading)
    val state: StateFlow<ForecastState> = _state

    init {
        // Fetch straight away when the ViewModel is created.
        fetchForecast()
    }

    // Public — the UI calls this on "Refresh".
    fun fetchForecast() {
        _state.value = ForecastState.Loading

        // Dispatchers.IO = background thread for network work,
        // so the UI thread does not freeze.
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = OpenMeteoClient.service.getForecast(
                    latitude = latitude,
                    longitude = longitude
                )
                _state.value = ForecastState.Success(response.daily)
            } catch (e: Exception) {
                _state.value = ForecastState.Error(
                    e.message ?: "Could not fetch the forecast"
                )
            }
        }
    }
}
