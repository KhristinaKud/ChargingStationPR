package ua.ev_charging_station.dbs

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import ua.ev_charging_station.dao.ChargingDao
import ua.ev_charging_station.data.ChargingSession
import ua.ev_charging_station.data.UserEntity

// База даних Room застосунку: дві таблиці (users, charging_sessions)
@Database(
    entities = [UserEntity::class, ChargingSession::class],
    version = 1,
    exportSchema = false
)
abstract class ChargingDatabase : RoomDatabase() {

    abstract fun chargingDao(): ChargingDao

    companion object {
        @Volatile
        private var INSTANCE: ChargingDatabase? = null

        fun getDatabase(context: Context): ChargingDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ChargingDatabase::class.java,
                    "ev_charging_db"
                ).build().also { INSTANCE = it }
            }
    }
}
