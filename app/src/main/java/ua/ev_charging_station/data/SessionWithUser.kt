package ua.ev_charging_station.data

import androidx.room.Embedded

// Результат запиту з JOIN двох таблиць(сесія + ім'я користувача)
data class SessionWithUser(
    @Embedded val session: ChargingSession,
    val userName: String
)
