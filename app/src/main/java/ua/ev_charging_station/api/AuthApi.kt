package ua.ev_charging_station.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.LoginRequest
import ua.ev_charging_station.data.LoginResponse
import ua.ev_charging_station.data.ProtectedMessage

// endpoint-и автентифікації та захищені ресурси
interface AuthApi {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // Доступний будь-якому користувачу з дійсним токеном
    @GET("protected")
    suspend fun getProtectedData(): ProtectedMessage

    // Доступний лише ролі ADMIN — список станцій
    @GET("admin-only")
    suspend fun getAdminOnly(): List<ChargingStation>
}
