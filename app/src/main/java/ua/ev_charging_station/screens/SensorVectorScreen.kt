package ua.ev_charging_station.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.PortButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.components.SensorVectorView
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.ErrorColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.VectorSensorViewModel
import kotlin.math.sqrt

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
            ScreenTitle("Нахил і обертання станції")

            InfoCard(title = "Дані сенсорів") {
                InfoRow("Акселерометр X:", "%.2f м/с²".format(data.accelX))
                InfoRow("Акселерометр Y:", "%.2f м/с²".format(data.accelY))
                InfoRow("Модуль прискорення XY:", "%.2f м/с²".format(sqrt(data.accelX * data.accelX + data.accelY * data.accelY)), CostColor)
                InfoRow("Гіроскоп Z:", "%.2f рад/с".format(data.gyroZ))
                if (gyroscope == null) {
                    Text("Гіроскопа немає на пристрої", color = TextLight, fontSize = 12.sp)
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
                Text("Колір вектора акселерометра", color = TextLight, fontSize = 13.sp)
                ColorButtons(listOf("Фіолетовий", "Синій", "Помаранчевий"), viewModel.accelColor, viewModel::updateAccelColor)
                Text("Колір вектора гіроскопа", color = TextLight, fontSize = 13.sp)
                ColorButtons(listOf("Червоний", "Зелений", "Чорний"), viewModel.gyroColor, viewModel::updateGyroColor)

                Text("Масштаб вектора: ${"%.0f".format(viewModel.scale)}", color = TextLight, fontSize = 13.sp)
                Slider(
                    value = viewModel.scale,
                    onValueChange = viewModel::updateScale,
                    valueRange = 5f..30f,
                    colors = SliderDefaults.colors(thumbColor = PurpleAccent, activeTrackColor = PurpleAccent)
                )
                Text("Розмір компонента: ${"%.0f".format(viewModel.componentSize)} dp", color = TextLight, fontSize = 13.sp)
                Slider(
                    value = viewModel.componentSize,
                    onValueChange = viewModel::updateComponentSize,
                    valueRange = 160f..300f,
                    colors = SliderDefaults.colors(thumbColor = PurpleAccent, activeTrackColor = PurpleAccent)
                )
            }

            MenuButton("В меню") {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }
        }
    }
}

// Кнопки вибору кольору
@Composable
private fun ColorButtons(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { option ->
            PortButton(option, option == selected, Modifier.weight(1f)) { onSelect(option) }
        }
    }
}
