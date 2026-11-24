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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.data.state
import ua.ev_charging_station.data.type
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.StationViewModel

// Детальна інформація про станцію
@Composable
fun StationDetailsScreen(
    navController: NavHostController,
    viewModel: StationViewModel,
    stationId: Int
) {
    val stations by viewModel.allStations.collectAsState()
    val station = stations.find { it.id == stationId }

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
            ScreenTitle("Детальна інформація")

            if (station == null) {
                Text("Станцію не знайдено", color = InputBgColor, fontSize = 14.sp)
            } else {
                InfoCard(title = station.name, containerColor = PurpleCard, titleColor = PurpleAccent) {
                    InfoRow("Тип:", station.type)
                    InfoRow("Стан:", station.state)
                    InfoRow("Адреса:", station.address)
                    InfoRow("Потужність:", "${station.maxPowerKw} кВт")
                    InfoRow("Тариф:", "${station.pricePerKwh} грн/кВт·год", CostColor)
                    InfoRow("Координати:", "${station.latitude}, ${station.longitude}")
                }

                InfoCard(title = "Порти") {
                    station.ports.forEach { port ->
                        InfoRow(
                            "${port.type} ${port.powerKw} кВт:",
                            if (port.isFree) "вільний" else "зайнятий",
                            if (port.isFree) TextLight else CostColor
                        )
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MenuButton("Назад", Modifier.weight(1f)) { navController.popBackStack() }
                MenuButton("В меню", Modifier.weight(1f)) {
                    navController.popBackStack(Screen.MainMenu.route, inclusive = false)
                }
            }
        }
    }
}
