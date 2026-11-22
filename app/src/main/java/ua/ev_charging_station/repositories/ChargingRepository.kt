package ua.ev_charging_station.repositories

import kotlinx.coroutines.flow.Flow
import ua.ev_charging_station.dao.ChargingDao
import ua.ev_charging_station.data.ChargingSession
import ua.ev_charging_station.data.SessionStats
import ua.ev_charging_station.data.SessionWithUser
import ua.ev_charging_station.data.SortOption

// Repository — проміжний шар між ViewModel і базою даних.
class ChargingRepository(private val dao: ChargingDao) {

    // Список сесій з фільтром за портом і сортуванням
    fun getSessions(port: String?, sort: SortOption): Flow<List<SessionWithUser>> =
        dao.getSessions(port, sort.key)
    // Статистика для того самого фільтра
    fun getStats(port: String?): Flow<SessionStats> = dao.getStats(port)
    // Збереження сесії для користувача(гість зберігається під окремим email)
    suspend fun saveSession(userName: String, userEmail: String, session: ChargingSession): Result<Unit> =
        runCatching {
            val name = userName.ifBlank { "Гість" }
            val email = userEmail.ifBlank { "guest@evstation.ua" }.lowercase()
            dao.insertSessionForUser(name, email, session)
        }
    suspend fun deleteSession(id: Int): Result<Unit> = runCatching { dao.deleteSession(id) }
    suspend fun clearHistory(): Result<Unit> = runCatching { dao.clearSessions() }
}
