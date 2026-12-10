package ua.ev_charging_station

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ua.ev_charging_station.dao.ChargingDao
import ua.ev_charging_station.data.ChargingSession
import ua.ev_charging_station.dbs.ChargingDatabase

// Інтеграційний тест Room: справжня база в пам'яті
@RunWith(AndroidJUnit4::class)
class ChargingDaoTest {
    private lateinit var database: ChargingDatabase
    private lateinit var dao: ChargingDao

    @Before
    fun createDb() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            ChargingDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.chargingDao()
    }

    @After
    fun closeDb() = database.close()

    private fun session(port: String, cost: Double) = ChargingSession(
        userId = 0, port = port, capacity = 60.0, startCharge = 20.0,
        energy = 48.0, timeHours = 1.0, cost = cost
    )

    @Test
    fun sessionsAreSavedWithUserAndCounted() = runTest {
        dao.insertSessionForUser("Христина", "k@ev.ua", session("DC_50", 200.0))
        dao.insertSessionForUser("Христина", "k@ev.ua", session("AC_7", 100.0))

        val sessions = dao.getSessions(null, "cost").first()
        assertEquals(2, sessions.size)
        assertEquals("Христина", sessions.first().userName)
        assertEquals(200.0, sessions.first().session.cost, 0.001)

        val stats = dao.getStats("AC_7").first()
        assertEquals(1, stats.count)
        assertEquals(100.0, stats.totalCost, 0.001)
    }

    @Test
    fun clearRemovesAllSessions() = runTest {
        dao.insertSessionForUser("Христина", "k@ev.ua", session("DC_50", 200.0))
        dao.clearSessions()
        assertEquals(0, dao.getStats(null).first().count)
    }
}
