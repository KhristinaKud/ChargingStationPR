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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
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
import ua.ev_charging_station.components.rememberSensorListeners
import ua.ev_charging_station.data.MonitoredSensor
import ua.ev_charging_station.notifications.NotificationState
import ua.ev_charging_station.notifications.scheduleNotification
import ua.ev_charging_station.notifications.sendInteractiveNotification
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.ErrorLight
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.SensorViewModel

// Екран сповіщень станції
@Composable
fun NotificationsScreen(
    navController: NavHostController,
    sensorViewModel: SensorViewModel = viewModel()
) {
    val context = LocalContext.current
    val sensorValues by sensorViewModel.sensorValues.collectAsState()
    val events by NotificationState.events.collectAsState()
    val enabledCategories by NotificationState.enabledCategories.collectAsState()
    rememberSensorListeners(sensorViewModel)

    val temperature = sensorValues[MonitoredSensor.TEMPERATURE]?.value
    val vibration = sensorValues[MonitoredSensor.ACCELEROMETER]?.value
    val tempThreshold = sensorViewModel.thresholds[MonitoredSensor.TEMPERATURE] ?: MonitoredSensor.TEMPERATURE.defaultThreshold
    val overheated = temperature != null && temperature > tempThreshold
    val stateText = "Температура: ${temperature?.let { "%.1f".format(it) } ?: "—"} °C, " +
        "вібрація: ${vibration?.let { "%.2f".format(it) } ?: "—"} м/с²"

    // Сповіщення про перегрів
    LaunchedEffect(overheated) {
        if (overheated) {
            sendInteractiveNotification(
                context,
                "Перегрів станції! ${"%.1f".format(temperature)} °C (поріг ${"%.0f".format(tempThreshold)} °C)"
            )
        }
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
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScreenTitle("Сповіщення станції")

            // Дані сенсорів
            InfoCard(title = "Стан станції") {
                InfoRow("Температура:", temperature?.let { "${"%.1f".format(it)} °C" } ?: "—",
                    if (overheated) ErrorLight else CostColor)
                InfoRow("Вібрація:", vibration?.let { "${"%.2f".format(it)} м/с²" } ?: "—")
                InfoRow("Поріг температури:", "${"%.0f".format(tempThreshold)} °C")
            }

            // Категорії
            Text(text = "Категорії сповіщень", color = InputBgColor, fontSize = 13.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    NotificationState.CATEGORY_TEMPERATURE,
                    NotificationState.CATEGORY_SERVICE,
                    NotificationState.CATEGORY_STATION
                ).forEach { category ->
                    PortButton(category, category in enabledCategories, Modifier.weight(1f)) {
                        NotificationState.toggleCategory(category)
                    }
                }
            }

            // Заплановані сповіщення
            MenuButton("Нагадування про температуру (5 с)") {
                scheduleNotification(
                    context,
                    category = NotificationState.CATEGORY_TEMPERATURE,
                    message = "Температура станції: ${temperature?.let { "%.1f".format(it) } ?: "—"} °C",
                    delaySeconds = 5
                )
            }
            MenuButton("Нагадування про обслуговування (10 с)") {
                scheduleNotification(
                    context,
                    category = NotificationState.CATEGORY_SERVICE,
                    message = "Перевірте роз'єми зарядних портів",
                    delaySeconds = 10
                )
            }
            MenuButton("Надіслати інтерактивне сповіщення") {
                sendInteractiveNotification(context, stateText)
            }

            // Журнал сповіщень
            InfoCard(title = "Журнал сповіщень") {
                if (events.isEmpty()) {
                    Text("Сповіщень ще немає", color = TextLight, fontSize = 13.sp)
                }
                events.forEach { event ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "${event.category}: ${event.message}",
                            Modifier.weight(1f),
                            color = TextLight,
                            fontSize = 13.sp
                        )
                        Text(
                            event.status,
                            color = when (event.status) {
                                "Активне" -> ErrorLight
                                "Підтверджено" -> CostColor
                                else -> TextLight
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            if (events.isNotEmpty()) {
                PortButton("Очистити журнал", false, Modifier.fillMaxWidth()) { NotificationState.clear() }
            }

            MenuButton("В меню") {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }
        }
    }
}
