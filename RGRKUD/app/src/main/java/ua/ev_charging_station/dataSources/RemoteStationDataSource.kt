package ua.ev_charging_station.dataSources

import retrofit2.HttpException
import ua.ev_charging_station.api.StationApiService
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.Message
import ua.ev_charging_station.data.StationStats

// віддалене джерело даних — запити до сервера через Retrofit
class RemoteStationDataSource(private val api: StationApiService) {

    suspend fun fetchAll(): List<ChargingStation> = api.getStations()

    suspend fun fetchStats(id: Int): StationStats = api.getStationStats(id)

    suspend fun addStation(station: ChargingStation): ChargingStation = api.addStation(station)

    suspend fun updateStation(station: ChargingStation): ChargingStation =
        api.updateStation(station.id, station)

    suspend fun deleteStation(id: Int) {
        val response = api.deleteStation(id)
        if (!response.isSuccessful) throw HttpException(response)
    }

    suspend fun fetchError(code: Int): Message = api.getError(code)
}
