package ua.ev_charging_station.fakes

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import ua.ev_charging_station.dao.ChargingDao
import ua.ev_charging_station.data.ChargingSession
import ua.ev_charging_station.data.SessionStats
import ua.ev_charging_station.data.SessionWithUser
import ua.ev_charging_station.data.UserEntity

// DAO у пам'яті замість Room
class FakeChargingDao : ChargingDao() {
    val users = mutableListOf<UserEntity>()
    val sessions = MutableStateFlow<List<ChargingSession>>(emptyList())
    var failOnInsert = false

    override suspend fun getUserByEmail(email: String): UserEntity? = users.find { it.email == email }

    override suspend fun insertUser(user: UserEntity): Long {
        val newUser = user.copy(id = users.size + 1)
        users.add(newUser)
        return newUser.id.toLong()
    }

    override suspend fun updateUser(user: UserEntity) {
        users.replaceAll { if (it.id == user.id) user else it }
    }

    override suspend fun insertSession(session: ChargingSession): Long {
        if (failOnInsert) throw IllegalStateException("Помилка бази")
        val newSession = session.copy(id = sessions.value.size + 1)
        sessions.value = sessions.value + newSession
        return newSession.id.toLong()
    }

    override suspend fun deleteSession(id: Int) {
        sessions.value = sessions.value.filter { it.id != id }
    }

    override suspend fun clearSessions() {
        sessions.value = emptyList()
    }

    override fun getSessions(port: String?, sort: String): Flow<List<SessionWithUser>> =
        sessions.map { list ->
            val filtered = list.filter { port == null || it.port == port }
            val sorted = when (sort) {
                "cost" -> filtered.sortedByDescending { it.cost }
                "energy" -> filtered.sortedByDescending { it.energy }
                else -> filtered.sortedByDescending { it.createdAt }
            }
            sorted.map { s -> SessionWithUser(s, users.find { it.id == s.userId }?.name ?: "") }
        }

    override fun getStats(port: String?): Flow<SessionStats> =
        sessions.map { list ->
            val filtered = list.filter { port == null || it.port == port }
            SessionStats(
                count = filtered.size,
                totalEnergy = filtered.sumOf { it.energy },
                totalCost = filtered.sumOf { it.cost },
                avgTime = if (filtered.isEmpty()) 0.0 else filtered.map { it.timeHours }.average()
            )
        }
}
