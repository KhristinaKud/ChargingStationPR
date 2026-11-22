package ua.ev_charging_station.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import ua.ev_charging_station.data.ChargingSession
import ua.ev_charging_station.data.SessionStats
import ua.ev_charging_station.data.SessionWithUser
import ua.ev_charging_station.data.UserEntity

// DAO — SQL-запити до таблиць users і charging_sessions.
@Dao
abstract class ChargingDao {
    //Користувачі
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    abstract suspend fun getUserByEmail(email: String): UserEntity?
    @Insert
    abstract suspend fun insertUser(user: UserEntity): Long
    @Update
    abstract suspend fun updateUser(user: UserEntity)
    // Сесії зарядки
    @Insert
    abstract suspend fun insertSession(session: ChargingSession): Long
    @Query("DELETE FROM charging_sessions WHERE id = :id")
    abstract suspend fun deleteSession(id: Int)
    @Query("DELETE FROM charging_sessions")
    abstract suspend fun clearSessions()
    @Query(
        """
        SELECT charging_sessions.*, users.name AS userName
        FROM charging_sessions
        INNER JOIN users ON users.id = charging_sessions.userId
        WHERE (:port IS NULL OR charging_sessions.port = :port)
        ORDER BY
            CASE WHEN :sort = 'cost' THEN charging_sessions.cost END DESC,
            CASE WHEN :sort = 'energy' THEN charging_sessions.energy END DESC,
            charging_sessions.createdAt DESC
        """
    )
    abstract fun getSessions(port: String?, sort: String): Flow<List<SessionWithUser>>

    // Обчислювані поля: кількість, сума енергії та вартості, середній час
    @Query(
        """
        SELECT COUNT(*) AS count,
               COALESCE(SUM(energy), 0) AS totalEnergy,
               COALESCE(SUM(cost), 0) AS totalCost,
               COALESCE(AVG(timeHours), 0) AS avgTime
        FROM charging_sessions
        WHERE (:port IS NULL OR port = :port)
        """
    )
    abstract fun getStats(port: String?): Flow<SessionStats>
    @Transaction
    open suspend fun insertSessionForUser(name: String, email: String, session: ChargingSession) {
        val existing = getUserByEmail(email)
        val userId = if (existing == null) {
            insertUser(UserEntity(name = name, email = email)).toInt()
        } else {
            // користувач уже є
            if (existing.name != name) updateUser(existing.copy(name = name))
            existing.id
        }
        insertSession(session.copy(userId = userId))
    }
}
