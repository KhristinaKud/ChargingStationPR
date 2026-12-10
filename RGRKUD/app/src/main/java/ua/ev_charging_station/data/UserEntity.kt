package ua.ev_charging_station.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// Таблиця користувачів у базі Room.
@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // генерується автоматично
    val name: String,
    val email: String
)
