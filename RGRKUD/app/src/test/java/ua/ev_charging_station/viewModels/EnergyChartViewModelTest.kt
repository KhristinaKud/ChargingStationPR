package ua.ev_charging_station.viewModels

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import ua.ev_charging_station.fakes.MainDispatcherRule

class EnergyChartViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `зміна інтервалу перераховує дані графіка`() {
        val viewModel = EnergyChartViewModel()
        assertEquals(24, viewModel.chartData.value.values.size)

        viewModel.updateInterval("Дні")
        assertEquals(7, viewModel.chartData.value.values.size)

        viewModel.updateInterval("Порти")
        assertEquals(listOf("DC-1", "DC-2", "DC-3", "AC-1", "AC-2"), viewModel.chartData.value.labels)
    }

    @Test
    fun `дані однакові при повторному відкритті`() {
        val first = EnergyChartViewModel().chartData.value
        val second = EnergyChartViewModel().chartData.value
        assertEquals(first, second)
    }
}
