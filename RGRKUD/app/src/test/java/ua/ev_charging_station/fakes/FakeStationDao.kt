package ua.ev_charging_station.fakes

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import ua.ev_charging_station.dao.StationDao
import ua.ev_charging_station.data.ChargingStation

// Кеш станцій у пам'яті замість Room
class FakeStationDao : StationDao() {
    val stations = MutableStateFlow<List<ChargingStation>>(emptyList())

    override fun observeAll(): Flow<List<ChargingStation>> = stations.map { list -> list.sortedBy { it.name } }
    override suspend fun getAll(): List<ChargingStation> = stations.value
    override suspend fun insertAll(stations: List<ChargingStation>) {
        stations.forEach { insert(it) }
    }
    override suspend fun insert(station: ChargingStation) {
        stations.value = stations.value.filter { it.id != station.id } + station
    }
    override suspend fun update(station: ChargingStation) = insert(station)
    override suspend fun delete(id: Int) {
        stations.value = stations.value.filter { it.id != id }
    }
    override suspend fun clear() {
        stations.value = emptyList()
    }
}
