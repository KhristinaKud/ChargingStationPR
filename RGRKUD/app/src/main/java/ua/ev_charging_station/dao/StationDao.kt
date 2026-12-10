package ua.ev_charging_station.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ua.ev_charging_station.data.ChargingStation

//таблиці stations (локальний кеш станцій)
@Dao
abstract class StationDao {

    @Query("SELECT * FROM stations ORDER BY name")
    abstract fun observeAll(): Flow<List<ChargingStation>>

    @Query("SELECT * FROM stations")
    abstract suspend fun getAll(): List<ChargingStation>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(stations: List<ChargingStation>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(station: ChargingStation)

    @Update
    abstract suspend fun update(station: ChargingStation)

    @Query("DELETE FROM stations WHERE id = :id")
    abstract suspend fun delete(id: Int)

    @Query("DELETE FROM stations")
    abstract suspend fun clear()

    // Очищення і запис нових даних однією транзакцією
    @Transaction
    open suspend fun replaceAll(stations: List<ChargingStation>) {
        clear()
        insertAll(stations)
    }
}
