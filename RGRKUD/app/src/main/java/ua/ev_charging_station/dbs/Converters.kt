package ua.ev_charging_station.dbs

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ua.ev_charging_station.data.StationPort

// Room не вміє зберігати список об'єктів, тому порти зберігаються як JSON-рядок
class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromPorts(ports: List<StationPort>): String = gson.toJson(ports)

    @TypeConverter
    fun toPorts(json: String): List<StationPort> =
        gson.fromJson(json, object : TypeToken<List<StationPort>>() {}.type)
}
