package ua.ev_charging_station.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.ev_charging_station.data.ChargingPort
import ua.ev_charging_station.data.ChargingSession
import ua.ev_charging_station.data.SessionStats
import ua.ev_charging_station.data.SessionWithUser
import ua.ev_charging_station.data.SortOption
import ua.ev_charging_station.repositories.ChargingRepository

// ViewModel історії зарядок: отримує дані з репозиторію і віддає їх UI через StateFlow.
// Репозиторій передається ззовні через Factory
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(private val repository: ChargingRepository) : ViewModel() {

    // Фільтр за портом (null — усі порти)
    private val _portFilter = MutableStateFlow<ChargingPort?>(null)
    val portFilter: StateFlow<ChargingPort?> = _portFilter.asStateFlow()

    // Обране сортування
    private val _sortOption = MutableStateFlow(SortOption.DATE)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    // Повідомлення для користувача (успіх або помилка)
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    // Список сесій: при зміні фільтра або сортування запит до бази перезапускається,
    // а при зміні таблиці Room сам надсилає новий список
    val sessions: StateFlow<List<SessionWithUser>> =
        combine(_portFilter, _sortOption) { port, sort -> port to sort }
            .flatMapLatest { (port, sort) -> repository.getSessions(port?.name, sort) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Статистика для обраного фільтра
    val stats: StateFlow<SessionStats> =
        _portFilter
            .flatMapLatest { port -> repository.getStats(port?.name) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SessionStats())

    fun setPortFilter(port: ChargingPort?) {
        _portFilter.value = port
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    // Збереження розрахунку в історію (асинхронно, через корутину)
    fun saveSession(
        userName: String,
        userEmail: String,
        port: ChargingPort,
        capacity: Double,
        startCharge: Double,
        energy: Double,
        timeHours: Double,
        cost: Double
    ) {
        viewModelScope.launch {
            val session = ChargingSession(
                userId = 0, // справжній id підставить транзакція в DAO
                port = port.name,
                capacity = capacity,
                startCharge = startCharge,
                energy = energy,
                timeHours = timeHours,
                cost = cost
            )
            repository.saveSession(userName, userEmail, session)
                .onSuccess { _message.value = "Сесію збережено в історію" }
                .onFailure { _message.value = "Не вдалося зберегти сесію" }
        }
    }

    fun deleteSession(id: Int) {
        viewModelScope.launch {
            repository.deleteSession(id)
                .onFailure { _message.value = "Не вдалося видалити запис" }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
                .onSuccess { _message.value = "Історію очищено" }
                .onFailure { _message.value = "Не вдалося очистити історію" }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    // Фабрика: створює ViewModel з репозиторієм (ViewModel без параметрів не отримала б доступу до бази)
    class Factory(private val repository: ChargingRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            HistoryViewModel(repository) as T
    }
}
