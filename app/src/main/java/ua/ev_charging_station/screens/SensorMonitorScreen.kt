package ua.ev_charging_station.screens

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.PortButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.components.rememberSensorListeners
import ua.ev_charging_station.data.MonitoredSensor
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.ErrorLight
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.SensorViewModel

// Екран моніторингу сенсорів
@Composable
fun SensorMonitorScreen(
    navController: NavHostController,
    viewModel: SensorViewModel = viewModel()
) {
    val sensorValues by viewModel.sensorValues.collectAsState()
    val unavailable = rememberSensorListeners(viewModel)
    val readings = viewModel.visibleReadings(sensorValues)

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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScreenTitle("Моніторинг сенсорів")

            // Вибір сенсорів
            SectionLabel("Сенсори")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MonitoredSensor.entries.forEach { sensor ->
                    PortButton(sensor.title, sensor in viewModel.selectedSensors, Modifier.weight(1f)) {
                        viewModel.toggleSensor(sensor)
                    }
                }
            }
            if (unavailable.isNotEmpty()) {
                Text(
                    text = "Немає на пристрої: ${unavailable.joinToString { it.title }}",
                    color = InputBgColor,
                    fontSize = 12.sp
                )
            }

            // Пороги
            InfoCard(title = "Порогові значення") {
                MonitoredSensor.entries.filter { it in viewModel.selectedSensors }.forEach { sensor ->
                    val threshold = viewModel.thresholds[sensor] ?: sensor.defaultThreshold
                    Text(
                        text = "${sensor.title}: ${"%.2f".format(threshold)} ${sensor.unit}",
                        color = TextLight,
                        fontSize = 14.sp
                    )
                    Slider(
                        value = threshold,
                        onValueChange = { viewModel.updateThreshold(sensor, it) },
                        valueRange = 0f..sensor.maxThreshold,
                        steps = 20,
                        colors = SliderDefaults.colors(thumbColor = PurpleAccent, activeTrackColor = PurpleAccent)
                    )
                }
            }

            // Фільтр за діапазоном значень
            SectionLabel("Діапазон")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Усі", "У нормі", "Вище порогу").forEach { filter ->
                    PortButton(filter, viewModel.rangeFilter == filter, Modifier.weight(1f)) {
                        viewModel.updateRangeFilter(filter)
                    }
                }
            }

            // Сортування
            SectionLabel("Сортування")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Тип", "Значення").forEach { criteria ->
                    PortButton(criteria, viewModel.sortBy == criteria, Modifier.weight(1f)) {
                        viewModel.updateSortBy(criteria)
                    }
                }
            }

            // Таблиця показань
            InfoCard(title = "Показання сенсорів") {
                TableRow("Сенсор", "Значення", "Поріг", "Стан", isHeader = true)
                if (readings.isEmpty()) {
                    Text("Немає даних для вибраних параметрів", color = TextLight, fontSize = 13.sp)
                }
                readings.forEach { reading ->
                    val above = viewModel.isAboveThreshold(reading)
                    val threshold = viewModel.thresholds[reading.sensor] ?: reading.sensor.defaultThreshold
                    TableRow(
                        reading.sensor.title,
                        "${"%.2f".format(reading.value)} ${reading.sensor.unit}",
                        "%.2f".format(threshold),
                        if (above) "⚠ Вище" else "Норма",
                        stateColor = if (above) ErrorLight else CostColor
                    )
                    Text(reading.sensor.description, color = TextLight, fontSize = 11.sp)
                }
            }

            MenuButton("В меню") {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text = text, color = InputBgColor, fontSize = 13.sp)
}

// Рядок таблиці
@Composable
private fun TableRow(
    sensor: String,
    value: String,
    threshold: String,
    state: String,
    isHeader: Boolean = false,
    stateColor: Color = TextLight
) {
    val weight = if (isHeader) FontWeight.Bold else FontWeight.Normal
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(sensor, Modifier.weight(1.2f), color = TextLight, fontSize = 13.sp, fontWeight = weight)
        Text(value, Modifier.weight(1.2f), color = TextLight, fontSize = 13.sp, fontWeight = weight)
        Text(threshold, Modifier.weight(0.9f), color = TextLight, fontSize = 13.sp, fontWeight = weight)
        Text(state, Modifier.weight(0.9f), color = stateColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
