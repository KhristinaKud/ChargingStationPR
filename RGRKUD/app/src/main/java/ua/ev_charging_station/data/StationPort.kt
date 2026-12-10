package ua.ev_charging_station.data

// вкладений об'єкт у JSON станції — один порт зарядки
data class StationPort(
    val type: String,      // AC або DC
    val powerKw: Double,   // потужність порту
    val isFree: Boolean    // чи вільний порт зараз
)
