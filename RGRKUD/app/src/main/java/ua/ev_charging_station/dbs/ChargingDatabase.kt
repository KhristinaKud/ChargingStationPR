package ua.ev_charging_station.dbs

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import ua.ev_charging_station.dao.ChargingDao
import ua.ev_charging_station.dao.StationDao
import ua.ev_charging_station.data.ChargingSession
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.UserEntity
// База даних Room застосунку
@Database(
    entities = [UserEntity::class, ChargingSession::class, ChargingStation::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class ChargingDatabase : RoomDatabase() {

    abstract fun chargingDao(): ChargingDao

    abstract fun stationDao(): StationDao

    companion object {
        @Volatile
        private var INSTANCE: ChargingDatabase? = null

        fun getDatabase(context: Context): ChargingDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChargingDatabase::class.java,
                    "ev_charging_db"
                )
                    .fallbackToDestructiveMigration(true) //при зміні версії база створюється заново
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
