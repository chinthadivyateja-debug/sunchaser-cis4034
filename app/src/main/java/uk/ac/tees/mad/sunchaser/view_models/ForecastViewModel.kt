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

    // Teesside University, Middlesbrough
    private val lat = 54.5742
    private val lon = -1.2349

    private val _state = MutableStateFlow<ForecastState>(ForecastState.Loading)
    val state: StateFlow<ForecastState> = _state

    init { fetchForecast() }

    fun fetchForecast() {
        _state.value = ForecastState.Loading
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val r = OpenMeteoClient.service.getForecast(lat, lon)
                _state.value = ForecastState.Success(r.daily)
            } catch (e: Exception) {
                _state.value = ForecastState.Error(e.message ?: "Could not fetch the forecast")
            }
        }
    }
}
