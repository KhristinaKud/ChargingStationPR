package ua.ev_charging_station.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import ua.ev_charging_station.data.MonitoredSensor
import ua.ev_charging_station.viewModels.SensorViewModel
import kotlin.math.sqrt

// Підключення сенсорів до SensorViewModel
@Composable
fun rememberSensorListeners(viewModel: SensorViewModel): Set<MonitoredSensor> {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val sensors = remember {
        MonitoredSensor.entries.associateWith { sensorManager.getDefaultSensor(it.androidType) }
    }

    // Слухач для кожного сенсора
    val listeners = remember {
        sensors.mapNotNull { (type, sensor) ->
            sensor?.let { s ->
                s to object : SensorEventListener {
                    override fun onSensorChanged(event: SensorEvent?) {
                        event?.let { ev ->
                            val value = when (type) {
                                // прискорення за трьома осями
                                MonitoredSensor.ACCELEROMETER -> sqrt(
                                    ev.values[0] * ev.values[0] + ev.values[1] * ev.values[1] + ev.values[2] * ev.values[2]
                                )
                                else -> ev.values[0]
                            }
                            viewModel.onSensorChanged(type, s.name, value)
                        }
                    }

                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                }
            }
        }
    }

    // Реєстрація і відписка слухачів
    DisposableEffect(Unit) {
        listeners.forEach { (sensor, listener) ->
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
        onDispose { listeners.forEach { (_, listener) -> sensorManager.unregisterListener(listener) } }
    }

    return remember { sensors.filterValues { it == null }.keys }
}
