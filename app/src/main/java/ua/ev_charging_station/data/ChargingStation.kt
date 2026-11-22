package ua.ev_charging_station.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// зарядна станція мережі
// Приходить з сервера у JSON і зберігається в Room як кеш
@Entity(tableName = "stations")
data class ChargingStation(
    @PrimaryKey val id: Int,       // id видає сервер
    val name: String,
    val address: String,
    val maxPowerKw: Double,        // максимальна потужність
    val pricePerKwh: Double,       // тариф
    val ports: List<StationPort>   // вкладений масив портів
)
