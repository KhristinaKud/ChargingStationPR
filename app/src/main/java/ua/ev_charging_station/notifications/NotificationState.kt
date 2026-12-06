package ua.ev_charging_station.notifications

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import ua.ev_charging_station.data.StationEvent

// Спільний стан сповіщень для екрана і дій у сповіщенні
object NotificationState {
    // Категорії сповіщень
    const val CATEGORY_TEMPERATURE = "Температура"
    const val CATEGORY_SERVICE = "Обслуговування"
    const val CATEGORY_STATION = "Стан станції"

    private val _events = MutableStateFlow<List<StationEvent>>(emptyList())
    val events: StateFlow<List<StationEvent>> = _events.asStateFlow()

    // Увімкнені категорії
    private val _enabledCategories =
        MutableStateFlow(setOf(CATEGORY_TEMPERATURE, CATEGORY_SERVICE, CATEGORY_STATION))
    val enabledCategories: StateFlow<Set<String>> = _enabledCategories.asStateFlow()

    private var lastId = 3000

    fun nextId(): Int = ++lastId

    fun isEnabled(category: String): Boolean = category in _enabledCategories.value

    fun toggleCategory(category: String) {
        _enabledCategories.update { if (category in it) it - category else it + category }
    }

    // Додає або оновлює подію
    fun updateEvent(event: StationEvent) {
        _events.update { list ->
            if (list.any { it.id == event.id }) list.map { if (it.id == event.id) event else it }
            else listOf(event) + list
        }
    }

    fun updateStatus(id: Int, status: String) {
        _events.update { list -> list.map { if (it.id == id) it.copy(status = status) else it } }
    }

    fun clear() { _events.value = emptyList() }
}
