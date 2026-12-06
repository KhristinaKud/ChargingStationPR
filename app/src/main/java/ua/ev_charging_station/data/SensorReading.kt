package ua.ev_charging_station.data

// Останнє показання сенсора
data class SensorReading(
    val name: String,
    val sensor: MonitoredSensor,
    val value: Float
)
