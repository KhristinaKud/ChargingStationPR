package ua.ev_charging_station.data

// агреговані показники мережі, які обчислює Repository
data class NetworkSummary(
    val stationsCount: Int = 0,
    val freePorts: Int = 0,
    val averagePrice: Double = 0.0,
    val cheapestStation: String = "—"
)
