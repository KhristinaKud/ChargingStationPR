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
    val ports: List<StationPort>,  // вкладений масив портів
    val latitude: Double = 0.0,    // широта (для мапи)
    val longitude: Double = 0.0    // довгота (для мапи)
)

// Тип станції
val ChargingStation.type: String
    get() = if (ports.any { it.type == "DC" }) "Швидка (DC)" else "Звичайна (AC)"

// Стан станції
val ChargingStation.state: String
    get() = if (ports.any { it.isFree }) "Є вільні порти" else "Усі порти зайняті"

// Короткий опис для картки
val ChargingStation.description: String
    get() = "$address · до $maxPowerKw кВт · $pricePerKwh грн/кВт·год"
