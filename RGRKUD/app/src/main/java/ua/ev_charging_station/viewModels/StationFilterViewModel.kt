package ua.ev_charging_station.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.type
import ua.ev_charging_station.repositories.StationRepository

// ViewModel пошуку, фільтрації та сортування станцій
class StationFilterViewModel(repository: StationRepository) : ViewModel() {
    // Усі станції з локальної бази
    private var stations by mutableStateOf<List<ChargingStation>>(emptyList())
    // Пошуковий запит за назвою
    var searchQuery by mutableStateOf("")
        private set
    // Фільтр за типом
    var filterType by mutableStateOf<String?>(null)
        private set
    // Фільтр за мінімальною потужністю
    var minPower by mutableStateOf(0.0)
        private set
    // Фільтр за портами
    var onlyFree by mutableStateOf(false)
        private set
    // Критерій сортування
    var sortBy by mutableStateOf("Назва")
        private set
    // Обрана користувачем станція
    var selectedId by mutableStateOf<Int?>(null)
        private set

    init {
        viewModelScope.launch {
            repository.observeStations().collect { stations = it }
        }
    }
    // Відфільтрований і відсортований список
    val filteredStations: List<ChargingStation>
        get() {
            var result = stations
            filterType?.let { type -> result = result.filter { it.type == type } }
            if (minPower > 0) result = result.filter { it.maxPowerKw >= minPower }
            if (onlyFree) result = result.filter { station -> station.ports.any { it.isFree } }
            if (searchQuery.isNotEmpty()) {
                result = result.filter { it.name.contains(searchQuery, ignoreCase = true) }
            }
            // Сортування
            return when (sortBy) {
                "Тип" -> result.sortedWith(compareBy<ChargingStation> { it.type }.thenBy { it.name })
                "Потужність" -> result.sortedWith(compareByDescending<ChargingStation> { it.maxPowerKw }.thenBy { it.name })
                "Тариф" -> result.sortedWith(compareBy<ChargingStation> { it.pricePerKwh }.thenBy { it.name })
                else -> result.sortedBy { it.name }
            }
        }

    // Обрана станція
    val selectedStation: ChargingStation?
        get() = stations.find { it.id == selectedId }
    fun updateSearchQuery(query: String) { searchQuery = query }
    fun updateFilterType(type: String?) { filterType = type }
    fun updateMinPower(power: Double) { minPower = power }
    fun updateOnlyFree(value: Boolean) { onlyFree = value }
    fun updateSortBy(criteria: String) { sortBy = criteria }
    fun selectStation(id: Int) { selectedId = if (selectedId == id) null else id }

    class Factory(private val repository: StationRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            StationFilterViewModel(repository) as T
    }
}
