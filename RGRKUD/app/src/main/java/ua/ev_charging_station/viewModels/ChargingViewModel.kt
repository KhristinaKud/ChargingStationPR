package ua.ev_charging_station.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.ev_charging_station.data.Calculator
import ua.ev_charging_station.data.ChargingPort

// ViewModel екрана зарядки (MVVM):
// Model — Calculator і ChargingPort, ViewModel — цей клас, View — ChargingScreen
class ChargingViewModel : ViewModel() {

    // Model — логіка розрахунку
    private val calculator = Calculator()

    // Обраний порт: змінює лише ViewModel, UI тільки читає
    private val _selectedPort = MutableStateFlow(ChargingPort.DC_50)
    val selectedPort: StateFlow<ChargingPort> = _selectedPort.asStateFlow()

    // Ємність батареї
    private val _capacity = MutableStateFlow("60")
    val capacity: StateFlow<String> = _capacity.asStateFlow()

    // Поточний заряд
    private val _currentCharge = MutableStateFlow("20")
    val currentCharge: StateFlow<String> = _currentCharge.asStateFlow()

    // Стан екрана: очікування / завантаження / успіх / помилка
    private val _uiState = MutableStateFlow<ChargingUiState>(ChargingUiState.Idle)
    val uiState: StateFlow<ChargingUiState> = _uiState.asStateFlow()

    // Потрібна енергія — перераховується автоматично при зміні будь-якого з двох полів
    val neededEnergy: StateFlow<Double> = combine(_capacity, _currentCharge) { capacity, charge ->
        calculator.neededEnergy(capacity, charge)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0.0)

    // Дії користувача, які передає екран
    fun selectPort(port: ChargingPort) {
        _selectedPort.value = port
    }

    fun onCapacityChange(value: String) {
        _capacity.value = value
        clearError()
    }

    fun onCurrentChargeChange(value: String) {
        _currentCharge.value = value
        clearError()
    }

    // Асинхронний розрахунок у viewModelScope (скасується, якщо ViewModel знищено)
    fun calculate() {
        viewModelScope.launch {
            _uiState.value = ChargingUiState.Loading

            delay(1500) // імітація звернення до сервера станції

            val error = calculator.validateInput(_capacity.value, _currentCharge.value)
            _uiState.value = if (error != null) {
                ChargingUiState.Error(error)
            } else {
                ChargingUiState.Success(
                    port = _selectedPort.value,
                    capacity = _capacity.value.replace(',', '.').toDouble(),
                    currentCharge = _currentCharge.value.replace(',', '.').toDouble()
                )
            }
        }
    }

    // Повернення в початковий стан після переходу на екран деталей
    fun resetState() {
        _uiState.value = ChargingUiState.Idle
    }

    // Помилка зникає, коли користувач почав виправляти дані
    private fun clearError() {
        if (_uiState.value is ChargingUiState.Error) {
            _uiState.value = ChargingUiState.Idle
        }
    }
}
