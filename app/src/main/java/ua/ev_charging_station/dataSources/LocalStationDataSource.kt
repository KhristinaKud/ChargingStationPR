package ua.ev_charging_station.dataSources

import kotlinx.coroutines.flow.Flow
import ua.ev_charging_station.dao.StationDao
import ua.ev_charging_station.data.ChargingStation

// локальне джерело даних — кеш станцій у Room
class LocalStationDataSource(private val dao: StationDao) {

    fun observeAll(): Flow<List<ChargingStation>> = dao.observeAll()

    suspend fun getAll(): List<ChargingStation> = dao.getAll()

    suspend fun insert(station: ChargingStation) = dao.insert(station)

    suspend fun update(station: ChargingStation) = dao.update(station)

    suspend fun delete(id: Int) = dao.delete(id)

    // Повна заміна кешу свіжими даними з сервера
    suspend fun replaceAll(stations: List<ChargingStation>) = dao.replaceAll(stations)
}
