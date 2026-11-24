package ua.ev_charging_station.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.MonitoringViewModel

// Екран моніторингу станції в реальному часі
@Composable
fun MonitoringScreen(
    navController: NavHostController,
    viewModel: MonitoringViewModel = viewModel()
) {
    val combinedData by viewModel.combinedData.collectAsState()
    val status by viewModel.status.collectAsState()
    val retryCount by viewModel.retryCount.collectAsState()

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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ScreenTitle("Моніторинг станції")

            // Дані оновлюються автоматично при кожному новому значенні в потоці
            InfoCard(title = "Дані в реальному часі") {
                val sensor = combinedData?.first
                val forecast = combinedData?.second
                InfoRow("Потужність датчика:", sensor?.let { "${"%.2f".format(it)} кВт" } ?: "—")
                InfoRow("Прогноз потужності:", forecast?.let { "${"%.2f".format(it)} кВт" } ?: "—")
                InfoRow(
                    "Різниця з прогнозом:",
                    if (sensor != null && forecast != null) "${"%+.2f".format(sensor - forecast)} кВт" else "—",
                    CostColor
                )
            }

            // Статус і кількість автоматичних повторів після збоїв датчика
            InfoCard(title = "Стан потоку") {
                Text(text = status, color = TextLight, fontSize = 14.sp)
                InfoRow("Повторних спроб:", retryCount.toString())
            }

            MenuButton("В меню") {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }
        }
    }
}
