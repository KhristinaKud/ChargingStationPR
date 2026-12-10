package ua.ev_charging_station.viewModels

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import ua.ev_charging_station.dataSources.LocalStationDataSource
import ua.ev_charging_station.dataSources.RemoteStationDataSource
import ua.ev_charging_station.fakes.FakeContext
import ua.ev_charging_station.fakes.FakeStationApi
import ua.ev_charging_station.fakes.FakeStationDao
import ua.ev_charging_station.fakes.MainDispatcherRule
import ua.ev_charging_station.fakes.testStations
import ua.ev_charging_station.repositories.StationRepository

class StationFilterViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val tempFolder = TemporaryFolder()

    private val dao = FakeStationDao().apply { stations.value = testStations() }

    // ViewModel створюється після підміни Dispatchers.Main
    private val viewModel by lazy {
        StationFilterViewModel(
            StationRepository(
                LocalStationDataSource(dao), RemoteStationDataSource(FakeStationApi()), FakeContext(tempFolder.root)
            )
        )
    }

    @Test
    fun `станції з бази потрапляють у список`() {
        assertEquals(3, viewModel.filteredStations.size)
    }

    @Test
    fun `комбінований фільтр за типом і потужністю`() {
        viewModel.updateFilterType("Швидка (DC)")
        viewModel.updateMinPower(100.0)
        assertEquals(listOf("EV Хрещатик"), viewModel.filteredStations.map { it.name })
    }

    @Test
    fun `пошук і фільтр вільних портів`() {
        viewModel.updateOnlyFree(true)
        viewModel.updateSearchQuery("оболонь")
        assertEquals(listOf("EV Оболонь"), viewModel.filteredStations.map { it.name })
    }

    @Test
    fun `сортування за тарифом`() {
        viewModel.updateSortBy("Тариф")
        assertEquals(listOf("EV Теремки", "EV Оболонь", "EV Хрещатик"), viewModel.filteredStations.map { it.name })
    }

    @Test
    fun `повторний вибір станції знімає вибір`() {
        viewModel.selectStation(2)
        assertEquals("EV Теремки", viewModel.selectedStation?.name)
        viewModel.selectStation(2)
        assertNull(viewModel.selectedStation)
    }
}
