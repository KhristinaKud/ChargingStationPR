package ua.ev_charging_station.repositories

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import ua.ev_charging_station.data.StationSortOption
import ua.ev_charging_station.dataSources.LocalStationDataSource
import ua.ev_charging_station.dataSources.RemoteStationDataSource
import ua.ev_charging_station.fakes.FakeContext
import ua.ev_charging_station.fakes.FakeStationApi
import ua.ev_charging_station.fakes.FakeStationDao
import ua.ev_charging_station.fakes.testStations

class StationRepositoryTest {
    @get:Rule
    val tempFolder = TemporaryFolder()

    private val dao = FakeStationDao()
    private val api = FakeStationApi()

    private fun createRepository(): StationRepository {
        // Context потрібен лише для журналу помилок
        return StationRepository(LocalStationDataSource(dao), RemoteStationDataSource(api), FakeContext(tempFolder.root))
    }

    @Test
    fun `станції завантажуються з сервера і зберігаються в кеш`() = runTest {
        val repository = createRepository()
        val result = repository.getAll()
        assertEquals(3, result.getOrThrow().size)
        assertEquals(3, dao.stations.value.size)
        assertFalse(repository.isFromCache)
    }

    @Test
    fun `без мережі повертаються збережені дані`() = runTest {
        dao.stations.value = testStations().take(2)
        api.offline = true
        val repository = createRepository()

        val result = repository.getAll(forceRefresh = true)
        assertEquals(2, result.getOrThrow().size)
        assertTrue(repository.isFromCache)
        assertTrue(repository.lastError!!.contains("Показано збережені дані"))
        assertEquals(3, api.requests) // три спроби для тимчасової помилки
    }

    @Test
    fun `без мережі і без кешу повертається помилка`() = runTest {
        api.offline = true
        val result = createRepository().getAll()
        assertTrue(result.isFailure)
    }

    @Test
    fun `пошук, фільтр вільних портів і сортування`() {
        val repository = createRepository()
        val free = repository.filterAndSort(testStations(), "", onlyFree = true, StationSortOption.PRICE)
        assertEquals(listOf("EV Оболонь", "EV Хрещатик"), free.map { it.name })

        val byQuery = repository.filterAndSort(testStations(), "теремки", false, StationSortOption.NAME)
        assertEquals("EV Теремки", byQuery.single().name)
    }

    @Test
    fun `підсумок мережі`() {
        val summary = createRepository().summarize(testStations())
        assertEquals(3, summary.stationsCount)
        assertEquals(2, summary.freePorts)
        assertEquals("EV Теремки", summary.cheapestStation)
    }

    @Test
    fun `перевірка даних нової станції`() {
        val repository = createRepository()
        assertNull(repository.validate("EV Нова", "вул. Січових Стрільців, 1", "50", "12,5"))
        assertEquals("Потужність має бути більше 0", repository.validate("EV Нова", "адреса", "0", "12"))
    }
}
