package ua.ev_charging_station.fakes

import retrofit2.Response
import ua.ev_charging_station.api.StationApiService
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.Message
import ua.ev_charging_station.data.StationPort
import ua.ev_charging_station.data.StationStats
import java.io.IOException

// Сервер у пам'яті; offline = true імітує відсутність з'єднання
class FakeStationApi(var stations: List<ChargingStation> = testStations()) : StationApiService {
    var offline = false
    var requests = 0

    private fun check() {
        requests++
        if (offline) throw IOException("Немає з'єднання")
    }

    override suspend fun getStations(): List<ChargingStation> { check(); return stations }
    override suspend fun getStationStats(id: Int): StationStats {
        check(); return StationStats(id, 2, 1, 50, 40)
    }
    override suspend fun addStation(station: ChargingStation): ChargingStation {
        check(); return station.copy(id = 100)
    }
    override suspend fun updateStation(id: Int, station: ChargingStation): ChargingStation {
        check(); return station
    }
    override suspend fun deleteStation(id: Int): Response<Unit> { check(); return Response.success(Unit) }
    override suspend fun getError(code: Int): Message { check(); return Message("error $code") }
}

// Тестові станції
fun testStations(): List<ChargingStation> = listOf(
    ChargingStation(1, "EV Хрещатик", "вул. Хрещатик, 22", 120.0, 14.5,
        listOf(StationPort("DC", 120.0, true), StationPort("AC", 22.0, false))),
    ChargingStation(2, "EV Теремки", "просп. Глушкова, 40", 22.0, 9.8,
        listOf(StationPort("AC", 22.0, false))),
    ChargingStation(3, "EV Оболонь", "просп. Оболонський, 1", 50.0, 12.0,
        listOf(StationPort("DC", 50.0, true)))
)
