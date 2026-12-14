package uk.ac.tees.mad.sunchaser.view_models

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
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

// two decimals is about 1 km, enough for a weather forecast
fun roundCoordinate(value: Double) = Math.round(value * 100) / 100.0

class ForecastViewModel(app: Application) : AndroidViewModel(app) {

    // Teesside University, used when the location is not available
    private val defaultLat = 54.57
    private val defaultLon = -1.23

    private val _state = MutableStateFlow<ForecastState>(ForecastState.Loading)
    val state: StateFlow<ForecastState> = _state

    private val _place = MutableStateFlow("Middlesbrough")
    val place: StateFlow<String> = _place

    init { fetchForecast() }

    fun fetchForecast() {
        _state.value = ForecastState.Loading
        val here = lastKnownLocation()
        val lat = here?.let { roundCoordinate(it.latitude) } ?: defaultLat
        val lon = here?.let { roundCoordinate(it.longitude) } ?: defaultLon
        _place.value = if (here != null) "Your location" else "Middlesbrough (default)"

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val r = OpenMeteoClient.service.getForecast(lat, lon)
                _state.value = ForecastState.Success(r.daily)
            } catch (e: Exception) {
                _state.value = ForecastState.Error(e.message ?: "Could not fetch the forecast")
            }
        }
    }

    private fun lastKnownLocation(): Location? {
        val app = getApplication<Application>()
        val granted = ContextCompat.checkSelfPermission(app, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (granted != PackageManager.PERMISSION_GRANTED) return null

        val manager = app.getSystemService(LocationManager::class.java)
        return manager.getProviders(true)
            .mapNotNull { manager.getLastKnownLocation(it) }
            .maxByOrNull { it.time }
    }
}
