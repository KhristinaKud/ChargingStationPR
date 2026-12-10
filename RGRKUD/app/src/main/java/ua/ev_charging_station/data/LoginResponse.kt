package ua.ev_charging_station.data

//відповідь сервера на вхід — токен і роль
data class LoginResponse(
    val token: String,
    val role: String
)
