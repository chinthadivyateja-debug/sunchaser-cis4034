package uk.ac.tees.mad.sunchaser.view_models

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import uk.ac.tees.mad.sunchaser.data.SunChaserDatabase
import java.time.LocalDate

sealed class LightSensorState {
    object Unavailable : LightSensorState()
    data class Reading(val lux: Float, val isSimulated: Boolean) : LightSensorState()
}

class LightSensorViewModel(app: Application) : AndroidViewModel(app), SensorEventListener {

    private val sensorManager = app.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val dao = SunChaserDatabase.get(app).dailyLightDao()

    private val _state = MutableStateFlow<LightSensorState>(
        if (lightSensor == null) LightSensorState.Unavailable
        else LightSensorState.Reading(0f, false)
    )
    val state: StateFlow<LightSensorState> = _state

    private var simLeft = 0
    private var lastSave = System.currentTimeMillis()

    init {
        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_LIGHT) return

        val lux = if (simLeft > 0) 10_000f else event.values[0]
        val simulated = simLeft > 0
        _state.value = LightSensorState.Reading(lux, simulated)

        // save bright-light seconds to the database at most once a second
        val now = System.currentTimeMillis()
        val elapsed = ((now - lastSave) / 1000).toInt()
        if (elapsed >= 1 && lux >= 1000f) {
            viewModelScope.launch { dao.addSeconds(LocalDate.now().toString(), elapsed) }
            lastSave = now
        } else if (elapsed >= 1) {
            lastSave = now
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun simulateDaylightForThirtySeconds() {
        simLeft = 30
        viewModelScope.launch {
            while (simLeft > 0) {
                _state.value = LightSensorState.Reading(10_000f, true)
                delay(1000)
                simLeft--
            }
            _state.value = LightSensorState.Reading(0f, false)
        }
    }

    fun secondsLeftInSimulation() = simLeft

    override fun onCleared() {
        super.onCleared()
        sensorManager.unregisterListener(this)
    }
}
