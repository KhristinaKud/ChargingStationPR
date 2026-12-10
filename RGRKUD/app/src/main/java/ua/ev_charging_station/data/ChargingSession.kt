package ua.ev_charging_station.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Таблиця сесій зарядки.
@Entity(
    tableName = "charging_sessions",
    foreignKeys = [ForeignKey(
        entity = UserEntity::class,
        parentColumns = ["id"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE // видалили користувача
    )],
    indices = [Index("userId")] // індекс для швидких запитів за користувачем
)
data class ChargingSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val port: String,          // назва порту
    val capacity: Double,      // ємність батареї,
    val startCharge: Double,   // заряд на початку,
    val energy: Double,        // заряджена енергія,
    val timeHours: Double,     // час зарядки,
    val cost: Double,          // вартість,
    val createdAt: Long = System.currentTimeMillis() // час збереження
)
