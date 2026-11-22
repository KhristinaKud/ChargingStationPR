package ua.ev_charging_station.data

// статистика, яку рахує сама база
data class SessionStats(
    val count: Int = 0,
    val totalEnergy: Double = 0.0,
    val totalCost: Double = 0.0,
    val avgTime: Double = 0.0
)
