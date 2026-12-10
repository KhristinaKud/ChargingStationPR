package ua.ev_charging_station.data

import android.hardware.Sensor

// Сенсори для моніторингу станції
enum class MonitoredSensor(
    val title: String,
    val description: String,
    val unit: String,
    val androidType: Int,
    val maxThreshold: Float,
    val defaultThreshold: Float,
    val validRange: ClosedFloatingPointRange<Float>
) {
    ACCELEROMETER("Акселерометр", "Вібрація та удари по корпусу станції", "м/с²", Sensor.TYPE_ACCELEROMETER, 20f, 12f, 0f..100f),
    LIGHT("Освітленість", "Освітлення майданчика зарядки", "лк", Sensor.TYPE_LIGHT, 40000f, 20000f, 0f..100000f),
    TEMPERATURE("Температура", "Нагрів обладнання станції", "°C", Sensor.TYPE_AMBIENT_TEMPERATURE, 80f, 40f, -40f..100f)
}