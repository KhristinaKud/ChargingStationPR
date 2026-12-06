package ua.ev_charging_station.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ua.ev_charging_station.data.MonitoredSensor
import ua.ev_charging_station.data.SensorReading

// ViewModel моніторингу сенсорів
class SensorViewModel : ViewModel() {
    // Останні показання сенсорів
    private val _sensorValues = MutableStateFlow<Map<MonitoredSensor, SensorReading>>(emptyMap())
    val sensorValues: StateFlow<Map<MonitoredSensor, SensorReading>> = _sensorValues.asStateFlow()

    // Вибрані сенсори
    var selectedSensors by mutableStateOf(MonitoredSensor.entries.toSet())
        private set
    // Пороги для кожного сенсора
    val thresholds = mutableStateMapOf<MonitoredSensor, Float>().apply {
        MonitoredSensor.entries.forEach { put(it, it.defaultThreshold) }
    }
    // Фільтр за діапазоном значень
    var rangeFilter by mutableStateOf("Усі")
        private set
    // Критерій сортування
    var sortBy by mutableStateOf("Тип")
        private set

    fun onSensorChanged(sensor: MonitoredSensor, name: String, value: Float) {
        // некоректні значення відкидаємо
        if (!value.isFinite() || value !in sensor.validRange) return
        _sensorValues.update { it + (sensor to SensorReading(name, sensor, value)) }
    }

    fun isAboveThreshold(reading: SensorReading): Boolean =
        reading.value > (thresholds[reading.sensor] ?: reading.sensor.defaultThreshold)

    fun toggleSensor(sensor: MonitoredSensor) {
        selectedSensors = if (sensor in selectedSensors) selectedSensors - sensor else selectedSensors + sensor
    }
    fun updateThreshold(sensor: MonitoredSensor, value: Float) { thresholds[sensor] = value }
    fun updateRangeFilter(filter: String) { rangeFilter = filter }
    fun updateSortBy(criteria: String) { sortBy = criteria }

    // Показання для таблиці
    fun visibleReadings(values: Map<MonitoredSensor, SensorReading>): List<SensorReading> {
        val result = values.values
            .filter { it.sensor in selectedSensors }
            .filter {
                when (rangeFilter) {
                    "У нормі" -> !isAboveThreshold(it)
                    "Вище порогу" -> isAboveThreshold(it)
                    else -> true
                }
            }
        return when (sortBy) {
            "Значення" -> result.sortedByDescending { it.value }
            else -> result.sortedBy { it.sensor.title }
        }
    }
}
