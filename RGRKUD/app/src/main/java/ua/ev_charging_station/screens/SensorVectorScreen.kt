package ua.ev_charging_station.screens

import androidx.compose.foundation.layout.FlowRow
import ua.ev_charging_station.components.ChoiceChip
import ua.ev_charging_station.components.EvSlider
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.SensorVectorView
import ua.ev_charging_station.ui.theme.ErrorColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.viewModels.VectorSensorViewModel
import kotlin.math.sqrt
import ua.ev_charging_station.components.TopBar

// Кольори векторів
private val vectorColors = mapOf(
    "Фіолетовий" to PurpleCard,
    "Синій" to Color(0xFF1E5AA8),
    "Помаранчевий" to Color(0xFFE07A00),
    "Червоний" to ErrorColor,
    "Зелений" to Color(0xFF2E7D32),
    "Чорний" to Color.Black
)

// Екран нахилу і обертання станції
@Composable
fun SensorVectorScreen(
    navController: NavHostController,
    viewModel: VectorSensorViewModel = viewModel()
) {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val accelerometer = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val gyroscope = remember { sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE) }
    val data by viewModel.vectorData.collectAsState()

    // Слухач акселерометра і гіроскопа
    DisposableEffect(Unit) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                event?.let {
                    when (it.sensor.type) {
                        Sensor.TYPE_ACCELEROMETER -> viewModel.onAccelerometer(it.values[0], it.values[1])
                        Sensor.TYPE_GYROSCOPE -> viewModel.onGyroscope(it.values[2])
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        accelerometer?.also { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        gyroscope?.also { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onDispose { sensorManager.unregisterListener(listener) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TopBar("Нахил і обертання станції") {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }

            InfoCard(title = "Дані сенсорів") {
                InfoRow("Акселерометр X:", "%.2f м/с²".format(data.accelX))
                InfoRow("Акселерометр Y:", "%.2f м/с²".format(data.accelY))
                InfoRow("Модуль прискорення XY:", "%.2f м/с²".format(sqrt(data.accelX * data.accelX + data.accelY * data.accelY)), PurpleCard)
                InfoRow("Гіроскоп Z:", "%.2f рад/с".format(data.gyroZ))
                if (gyroscope == null) {
                    Text("Гіроскопа немає на пристрої", fontSize = 12.sp)
                }
            }

            SensorVectorView(
                accelX = data.accelX,
                accelY = data.accelY,
                gyroZ = data.gyroZ,
                accelColor = vectorColors[viewModel.accelColor] ?: PurpleCard,
                gyroColor = vectorColors[viewModel.gyroColor] ?: ErrorColor,
                scale = viewModel.scale,
                size = viewModel.componentSize.dp,
                dialColor = InputBgColor
            )
            Text(
                text = "Акселерометр і шкала — ${viewModel.accelColor.lowercase()}, гіроскоп — ${viewModel.gyroColor.lowercase()}",
                color = InputBgColor,
                fontSize = 12.sp
            )

            // Налаштування
            InfoCard(title = "Налаштування компонента") {
                Text("Колір вектора акселерометра", fontSize = 13.sp)
                ColorButtons(listOf("Фіолетовий", "Синій", "Помаранчевий"), viewModel.accelColor, viewModel::updateAccelColor)
                Text("Колір вектора гіроскопа", fontSize = 13.sp)
                ColorButtons(listOf("Червоний", "Зелений", "Чорний"), viewModel.gyroColor, viewModel::updateGyroColor)

                Text("Масштаб вектора: ${"%.0f".format(viewModel.scale)}", fontSize = 13.sp)
                EvSlider(
                    value = viewModel.scale,
                    onValueChange = viewModel::updateScale,
                    valueRange = 5f..30f
                )
                Text("Розмір компонента: ${"%.0f".format(viewModel.componentSize)} dp", fontSize = 13.sp)
                EvSlider(
                    value = viewModel.componentSize,
                    onValueChange = viewModel::updateComponentSize,
                    valueRange = 160f..300f
                )
            }

        }
    }
}

// Кнопки вибору кольору
@Composable
private fun ColorButtons(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { option ->
            ChoiceChip(option, option == selected) { onSelect(option) }
        }
    }
}
