package ua.ev_charging_station.viewModels

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.ev_charging_station.data.MonitoredSensor

class SensorViewModelTest {
    private val viewModel = SensorViewModel()

    @Test
    fun `некоректні показання відкидаються`() {
        viewModel.onSensorChanged(MonitoredSensor.TEMPERATURE, "temp", Float.NaN)
        viewModel.onSensorChanged(MonitoredSensor.TEMPERATURE, "temp", 500f)
        assertTrue(viewModel.sensorValues.value.isEmpty())

        viewModel.onSensorChanged(MonitoredSensor.TEMPERATURE, "temp", 25f)
        assertEquals(25f, viewModel.sensorValues.value[MonitoredSensor.TEMPERATURE]!!.value, 0.01f)
    }

    @Test
    fun `перевищення порогу визначається для кожного сенсора`() {
        viewModel.onSensorChanged(MonitoredSensor.TEMPERATURE, "temp", 50f)
        val reading = viewModel.sensorValues.value.getValue(MonitoredSensor.TEMPERATURE)
        assertTrue(viewModel.isAboveThreshold(reading)) // поріг за замовчуванням 40 °C

        viewModel.updateThreshold(MonitoredSensor.TEMPERATURE, 60f)
        assertFalse(viewModel.isAboveThreshold(reading))
    }

    @Test
    fun `вибір сенсорів, фільтр і сортування таблиці`() {
        viewModel.onSensorChanged(MonitoredSensor.TEMPERATURE, "temp", 50f)
        viewModel.onSensorChanged(MonitoredSensor.ACCELEROMETER, "accel", 9.8f)
        viewModel.onSensorChanged(MonitoredSensor.LIGHT, "light", 300f)
        val values = viewModel.sensorValues.value

        viewModel.updateRangeFilter("Вище порогу")
        assertEquals(listOf(MonitoredSensor.TEMPERATURE), viewModel.visibleReadings(values).map { it.sensor })

        viewModel.updateRangeFilter("Усі")
        viewModel.updateSortBy("Значення")
        assertEquals(MonitoredSensor.LIGHT, viewModel.visibleReadings(values).first().sensor)

        viewModel.toggleSensor(MonitoredSensor.LIGHT)
        assertEquals(2, viewModel.visibleReadings(values).size)
    }
}
