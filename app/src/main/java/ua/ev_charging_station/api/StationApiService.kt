package ua.ev_charging_station.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.Message
import ua.ev_charging_station.data.StationStats

//REST-endpoint-и для станцій
interface StationApiService {

    //список станцій
    @GET("stations")
    suspend fun getStations(): List<ChargingStation>

    //другий endpoint статистика однієї станції
    @GET("stations/{id}/stats")
    suspend fun getStationStats(@Path("id") id: Int): StationStats

    //додавання, оновлення, видалення для ADMIN
    @POST("stations")
    suspend fun addStation(@Body station: ChargingStation): ChargingStation

    @PUT("stations/{id}")
    suspend fun updateStation(@Path("id") id: Int, @Body station: ChargingStation): ChargingStation

    @DELETE("stations/{id}")
    suspend fun deleteStation(@Path("id") id: Int): Response<Unit>

    //тестовий endpoint, що повертає помилку з вказаним кодом
    @GET("error/{code}")
    suspend fun getError(@Path("code") code: Int): Message
}
