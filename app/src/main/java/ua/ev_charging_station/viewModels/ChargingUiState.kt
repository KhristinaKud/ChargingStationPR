package ua.ev_charging_station.viewModels

import ua.ev_charging_station.data.ChargingPort

// Стани екрана розрахунку: ViewModel змінює стан, UI лише показує його
sealed class ChargingUiState {

    // Розрахунок ще не запускався
    object Idle : ChargingUiState()

    // Триває обробка даних
    object Loading : ChargingUiState()

    // Розрахунок успішний — дані для екрана деталей
    data class Success(
        val port: ChargingPort,
        val capacity: Double,
        val currentCharge: Double
    ) : ChargingUiState()

    // Дані некоректні — текст помилки
    data class Error(val message: String) : ChargingUiState()
}
