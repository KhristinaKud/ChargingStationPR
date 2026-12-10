package ua.ev_charging_station.data

//статистика станції з окремого endpoint
data class StationStats(
    val stationId: Int,
    val totalPorts: Int,
    val freePorts: Int,
    val loadPercent: Int,          // завантаженість станції
    val avgSessionMinutes: Int     // середня тривалість сесії
)
