package ua.ev_charging_station.data

// Запис журналу сповіщень
data class StationEvent(
    val id: Int,
    val category: String,
    val title: String,
    val message: String,
    val status: String
)
