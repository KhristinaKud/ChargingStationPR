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
import ua.ev_charging_station.components.ChoiceChip
import ua.ev_charging_station.components.EvSlider
import ua.ev_charging_station.components.rememberSensorListeners
import ua.ev_charging_station.data.MonitoredSensor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.viewModels.SensorViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import ua.ev_charging_station.components.SectionCard
import ua.ev_charging_station.components.TopBar
import ua.ev_charging_station.ui.theme.ChipColor
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.SubtleText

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
            TopBar("Сенсори станції") {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }

            // Вибір сенсорів
            SectionLabel("Сенсори")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MonitoredSensor.entries.forEach { sensor ->
                    ChoiceChip(sensor.title, sensor in viewModel.selectedSensors) {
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
            SectionCard("Порогові значення") {
                MonitoredSensor.entries.filter { it in viewModel.selectedSensors }.forEach { sensor ->
                    val threshold = viewModel.thresholds[sensor] ?: sensor.defaultThreshold
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(sensor.title, color = InputBgColor, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(
                            text = "${"%.2f".format(threshold)} ${sensor.unit}",
                            color = PurpleCard,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    EvSlider(
                        value = threshold,
                        onValueChange = { viewModel.updateThreshold(sensor, it) },
                        valueRange = 0f..sensor.maxThreshold
                    )
                }
            }

            // Фільтр за діапазоном і сортування
            SectionCard("Відображення") {
                Text("Діапазон", color = InputBgColor, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Усі", "У нормі", "Вище порогу").forEach { filter ->
                        ChoiceChip(filter, viewModel.rangeFilter == filter) {
                            viewModel.updateRangeFilter(filter)
                        }
                    }
                }
                Text("Сортування", color = InputBgColor, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Тип", "Значення").forEach { criteria ->
                        ChoiceChip(criteria, viewModel.sortBy == criteria) {
                            viewModel.updateSortBy(criteria)
                        }
                    }
                }
            }

            // Показання сенсорів
            SectionCard("Показання") {
                if (readings.isEmpty()) {
                    Text("Немає даних для вибраних параметрів", color = SubtleText, fontSize = 13.sp)
                }
                readings.forEachIndexed { index, reading ->
                    val above = viewModel.isAboveThreshold(reading)
                    val threshold = viewModel.thresholds[reading.sensor] ?: reading.sensor.defaultThreshold
                    ReadingRow(
                        title = "${reading.sensor.title} · ${"%.2f".format(reading.value)} ${reading.sensor.unit}",
                        hint = "${reading.sensor.description} · поріг ${"%.2f".format(threshold)}",
                        isAbove = above
                    )
                    if (index < readings.lastIndex) HorizontalDivider(color = ChipColor)
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text = text, color = InputBgColor, fontSize = 13.sp)
}

// Рядок показання; стан показується кольоровою міткою
@Composable
private fun ReadingRow(title: String, hint: String, isAbove: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = InputBgColor, fontSize = 14.sp)
            Text(hint, color = SubtleText, fontSize = 12.sp)
        }
        Text(
            text = if (isAbove) "⚠ Вище" else "Норма",
            color = if (isAbove) Color(0xFFA32D2D) else Color(0xFF3B6D11),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .padding(start = 8.dp)
                .background(
                    if (isAbove) Color(0xFFFCE4E2) else Color(0xFFE3F1D8),
                    RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
