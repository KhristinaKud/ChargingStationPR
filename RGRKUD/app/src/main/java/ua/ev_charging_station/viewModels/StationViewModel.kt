package ua.ev_charging_station.viewModels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.ev_charging_station.api.ErrorHandler
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.NetworkSummary
import ua.ev_charging_station.data.StationSortOption
import ua.ev_charging_station.data.StationStats
import ua.ev_charging_station.repositories.StationRepository

// ViewModel мережі станцій
class StationViewModel(
    private val repository: StationRepository,
    private val context: Context
) : ViewModel() {

    // Фільтр, пошук і сортування
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _onlyFree = MutableStateFlow(false)
    val onlyFree: StateFlow<Boolean> = _onlyFree.asStateFlow()

    private val _sort = MutableStateFlow(StationSortOption.NAME)
    val sort: StateFlow<StationSortOption> = _sort.asStateFlow()

    // Список станцій: кеш Room + фільтр + сортування
    val stations: StateFlow<List<ChargingStation>> =
        combine(repository.observeStations(), _query, _onlyFree, _sort) { list, query, onlyFree, sort ->
            repository.filterAndSort(list, query, onlyFree, sort)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Усі станції без фільтрів
    val allStations: StateFlow<List<ChargingStation>> =
        repository.observeStations()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Агреговані показники мережі
    val summary: StateFlow<NetworkSummary> =
        repository.observeStations()
            .map { repository.summarize(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NetworkSummary())

    //статистика станцій, отримана з другого endpoint
    private val _stats = MutableStateFlow<Map<Int, StationStats>>(emptyMap())
    val stats: StateFlow<Map<Int, StationStats>> = _stats.asStateFlow()

    // Стан завантаження, джерело даних, повідомлення
    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _isFromCache = MutableStateFlow(false)
    val isFromCache: StateFlow<Boolean> = _isFromCache.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun setQuery(value: String) { _query.value = value }
    fun setOnlyFree(value: Boolean) { _onlyFree.value = value }
    fun setSort(value: StationSortOption) { _sort.value = value }

    //перед запитом перевіряємо Інтернет
    private fun checkInternet(): Boolean {
        if (ErrorHandler.isInternetAvailable(context)) return true
        _isFromCache.value = true
        _error.value = "Немає підключення до Інтернету. Показано збережені дані"
        ErrorHandler.logError(context, "Немає підключення до Інтернету")
        return false
    }

    //завантаження станцій
    fun loadStations(forceRefresh: Boolean = false) {
        if (!checkInternet()) return
        viewModelScope.launch {
            _loading.value = true
            repository.getAll(forceRefresh)
                .onSuccess {
                    _isFromCache.value = repository.isFromCache
                    repository.lastError?.let { _error.value = it }
                }
                .onFailure { _error.value = ErrorHandler.handleException(context, it) }
            _loading.value = false
        }
    }

    //завантаження статистики станції
    fun loadStats(id: Int) {
        if (!checkInternet()) return
        viewModelScope.launch {
            repository.getStats(id)
                .onSuccess { _stats.value = _stats.value + (id to it) }
                .onFailure { _error.value = ErrorHandler.handleException(context, it) }
        }
    }

    //додавання або оновлення станції (id = 0 — нова станція).
    fun saveStation(id: Int, name: String, address: String, power: String, price: String): String? {
        repository.validate(name, address, power, price)?.let { return it }
        if (!checkInternet()) return null

        val station = ChargingStation(
            id = id,
            name = name.trim(),
            address = address.trim(),
            maxPowerKw = power.replace(',', '.').toDouble(),
            pricePerKwh = price.replace(',', '.').toDouble(),
            ports = emptyList()
        )
        viewModelScope.launch {
            val result = if (id == 0) repository.add(station) else repository.update(station)
            result
                .onSuccess { _message.value = if (id == 0) "Станцію додано" else "Станцію оновлено" }
                .onFailure { _error.value = ErrorHandler.handleException(context, it) }
        }
        return null
    }

    fun deleteStation(id: Int) {
        if (!checkInternet()) return
        viewModelScope.launch {
            repository.delete(id)
                .onSuccess {
                    _stats.value = _stats.value - id
                    _message.value = "Станцію видалено"
                }
                .onFailure { _error.value = ErrorHandler.handleException(context, it) }
        }
    }

    //тестовий запит з помилкою вказаного HTTP-коду
    fun fetchError(code: Int) {
        if (!checkInternet()) return
        viewModelScope.launch {
            try {
                repository.testError(code)
            } catch (e: Exception) {
                _error.value = ErrorHandler.handleException(context, e)
            }
        }
    }

    fun clearError() { _error.value = null }
    fun clearMessage() { _message.value = null }

    class Factory(
        private val repository: StationRepository,
        private val context: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            StationViewModel(repository, context) as T
    }
}
