package ua.ev_charging_station.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ua.ev_charging_station.data.EnergyChartData
import kotlin.random.Random

// ViewModel графіків енергоспоживання
class EnergyChartViewModel : ViewModel() {
    // Обраний інтервал
    private val _interval = MutableStateFlow("Години")
    val interval: StateFlow<String> = _interval.asStateFlow()

    // Дані перераховуються при зміні інтервалу
    val chartData: StateFlow<EnergyChartData> = _interval
        .map { generateData(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, generateData(_interval.value))

    fun updateInterval(value: String) { _interval.value = value }

    // Генерація даних споживання
    private fun generateData(interval: String): EnergyChartData {
        val random = Random(321)
        return when (interval) {
            "Дні" -> EnergyChartData(
                labels = (1..7).map { "День $it" },
                values = List(7) { 300 + random.nextFloat() * 300 }
            )
            // споживання портів за добу
            "Порти" -> EnergyChartData(
                labels = listOf("DC-1", "DC-2", "DC-3", "AC-1", "AC-2"),
                values = List(3) { 250 + random.nextFloat() * 200 } + List(2) { 60 + random.nextFloat() * 80 }
            )
            "Тижні" -> EnergyChartData(
                labels = (1..4).map { "Тиждень $it" },
                values = List(4) { 2500 + random.nextFloat() * 1500 }
            )
            else -> EnergyChartData(
                labels = (0..23).map { "$it:00" },
                values = List(24) { 10 + random.nextFloat() * 50 }
            )
        }
    }
}