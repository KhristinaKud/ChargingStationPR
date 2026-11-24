package ua.ev_charging_station.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import ua.ev_charging_station.dataSources.MonitoringDataSource

// ViewModel моніторингу станції
class MonitoringViewModel : ViewModel() {

    private val dataSource = MonitoringDataSource()
    // Статус потоку та кількість повторних спроб після збоїв
    private val _status = MutableStateFlow("Очікування даних...")
    val status: StateFlow<String> = _status.asStateFlow()

    private val _retryCount = MutableStateFlow(0)
    val retryCount: StateFlow<Int> = _retryCount.asStateFlow()

    //  трансформація, фільтрація, автоматичний повтор після збою.
    private val sensorFlow: SharedFlow<Float> = dataSource.getChargingPowerFlow()
        .map { it / 1000f }
        .filter { it >= 1f }
        .retryWhen { cause, attempt ->
            _retryCount.value = (attempt + 1).toInt()
            _status.value = "${cause.message}. Повторна спроба №${attempt + 1}"
            delay(1000)
            true
        }
        .shareIn(viewModelScope, SharingStarted.Lazily, replay = 1)

    // Потік прогнозу з обробкою помилок через catch
    private val forecastFlow: SharedFlow<Float> = dataSource.getForecastFlow()
        .catch { e -> _status.value = "Помилка прогнозу: ${e.message}" }
        .shareIn(viewModelScope, SharingStarted.Lazily, replay = 1)

    // нове значення з'являється, коли змінюється будь-який із них.
    val combinedData: StateFlow<Pair<Float, Float>?> =
        combine(sensorFlow, forecastFlow) { sensor, forecast -> sensor to forecast }
            .onEach { _status.value = "Дані успішно отримані та об'єднані" }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
