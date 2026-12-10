package ua.ev_charging_station.viewModels

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import ua.ev_charging_station.data.ChargingPort
import ua.ev_charging_station.data.SortOption
import ua.ev_charging_station.fakes.FakeChargingDao
import ua.ev_charging_station.fakes.MainDispatcherRule
import ua.ev_charging_station.repositories.ChargingRepository

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val dao = FakeChargingDao()
    // ViewModel створюється після підміни Dispatchers.Main
    private val viewModel by lazy { HistoryViewModel(ChargingRepository(dao)) }

    private fun save(port: ChargingPort, cost: Double) = viewModel.saveSession(
        "Христина", "k@ev.ua", port, 60.0, 20.0, 48.0, 1.0, cost
    )

    @Test
    fun `збереження сесії показує повідомлення`() = runTest {
        save(ChargingPort.DC_50, 200.0)
        assertEquals("Сесію збережено в історію", viewModel.message.value)
        assertEquals(1, dao.sessions.value.size)
        viewModel.clearMessage()
        assertEquals(null, viewModel.message.value)
    }

    @Test
    fun `фільтр за портом оновлює список і статистику`() = runTest {
        // підписка, щоб StateFlow почав отримувати дані
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.sessions.collect {} }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.stats.collect {} }
        save(ChargingPort.DC_50, 200.0)
        save(ChargingPort.AC_7, 100.0)
        assertEquals(2, viewModel.sessions.value.size)

        viewModel.setPortFilter(ChargingPort.AC_7)
        assertEquals(1, viewModel.sessions.value.size)
        assertEquals(100.0, viewModel.stats.value.totalCost, 0.001)
    }

    @Test
    fun `сортування за вартістю`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.sessions.collect {} }
        save(ChargingPort.DC_50, 200.0)
        save(ChargingPort.DC_120, 500.0)
        viewModel.setSortOption(SortOption.COST)
        assertEquals(500.0, viewModel.sessions.first().first().session.cost, 0.001)
    }

    @Test
    fun `очищення історії`() = runTest {
        save(ChargingPort.DC_50, 200.0)
        viewModel.clearHistory()
        assertEquals(0, dao.sessions.value.size)
        assertEquals("Історію очищено", viewModel.message.value)
    }
}
