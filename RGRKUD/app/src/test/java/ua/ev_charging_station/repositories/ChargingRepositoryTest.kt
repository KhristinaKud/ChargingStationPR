package ua.ev_charging_station.repositories

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.ev_charging_station.data.ChargingSession
import ua.ev_charging_station.data.SortOption
import ua.ev_charging_station.fakes.FakeChargingDao

class ChargingRepositoryTest {
    private val dao = FakeChargingDao()
    private val repository = ChargingRepository(dao)

    private fun session(port: String, cost: Double, energy: Double) =
        ChargingSession(userId = 0, port = port, capacity = 60.0, startCharge = 20.0,
            energy = energy, timeHours = 1.0, cost = cost)

    @Test
    fun `гість зберігається під окремим email`() = runTest {
        repository.saveSession("", "", session("DC_50", 200.0, 48.0))
        assertEquals("Гість", dao.users.single().name)
        assertEquals("guest@evstation.ua", dao.users.single().email)
    }

    @Test
    fun `сесії одного користувача прив'язуються до одного запису`() = runTest {
        repository.saveSession("Христина", "K@ev.ua", session("DC_50", 200.0, 48.0))
        repository.saveSession("Христина", "k@ev.ua", session("AC_7", 100.0, 20.0))
        assertEquals(1, dao.users.size)
        assertEquals(2, repository.getSessions(null, SortOption.DATE).first().size)
    }

    @Test
    fun `фільтр за портом, сортування і статистика`() = runTest {
        repository.saveSession("Христина", "k@ev.ua", session("DC_50", 200.0, 48.0))
        repository.saveSession("Христина", "k@ev.ua", session("DC_50", 350.0, 80.0))
        repository.saveSession("Христина", "k@ev.ua", session("AC_7", 100.0, 20.0))

        val dc = repository.getSessions("DC_50", SortOption.COST).first()
        assertEquals(listOf(350.0, 200.0), dc.map { it.session.cost })

        val stats = repository.getStats(null).first()
        assertEquals(3, stats.count)
        assertEquals(650.0, stats.totalCost, 0.001)
    }

    @Test
    fun `помилка бази повертається як Result failure`() = runTest {
        dao.failOnInsert = true
        val result = repository.saveSession("Христина", "k@ev.ua", session("DC_50", 200.0, 48.0))
        assertTrue(result.isFailure)
    }
}
