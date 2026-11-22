package ua.ev_charging_station.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.components.SubmitButton
import ua.ev_charging_station.data.Calculator
import ua.ev_charging_station.data.ChargingPort
import ua.ev_charging_station.Screen
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.viewModels.HistoryViewModel

@Composable
fun ChargingDetailsScreen(
    navController: NavHostController,
    portName: String,
    capacity: String,
    currentCharge: String,
    historyViewModel: HistoryViewModel,
    userName: String,
    userEmail: String
) {
    val port = ChargingPort.fromName(portName)
    val calculator = remember { Calculator() }

    // Розрахунок часу та вартості зарядки
    val (time, cost) = calculator.calculateChargingData(
        capacity,
        currentCharge,
        port.power.toString()
    )


    val energy = calculator.neededEnergy(capacity, currentCharge)
    // Повідомлення про збереження та захист від повторного збереження
    val message by historyViewModel.message.collectAsState()
    var isSaved by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose { historyViewModel.clearMessage() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScreenTitle("Деталі розрахунку")
        // Картка з вхідними даними та результатами
        InfoCard(
            title = "Прогноз результатів",
            containerColor = PurpleCard,
            titleColor = PurpleAccent
        ) {
            InfoRow("Порт:", port.title)
            InfoRow("Ємність батареї:", "$capacity кВт·год")
            InfoRow("Поточний заряд:", "$currentCharge %")

            HorizontalDivider(color = Color(0x33BA89E3), thickness = 1.dp)

            InfoRow("Час до 100%:", "${String.format("%.2f", time)} год")
            InfoRow("Орієнтовна вартість:", "${String.format("%.2f", cost)} грн", CostColor)
        }

        Spacer(modifier = Modifier.height(16.dp))
        // Збереження розрахунку в базу даних Room
        SubmitButton(text = if (isSaved) "Збережено" else "Зберегти в історію", enabled = !isSaved) {
            historyViewModel.saveSession(
                userName = userName,
                userEmail = userEmail,
                port = port,
                capacity = capacity.toDoubleOrNull() ?: 0.0,
                startCharge = currentCharge.toDoubleOrNull() ?: 0.0,
                energy = energy,
                timeHours = time,
                cost = cost
            )
            isSaved = true
        }

        // Результат збереження
        if (message != null) {
            Text(text = message ?: "", color = InputBgColor, fontSize = 14.sp)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Повернення на попередній екран (дані форми зберігаються)
            MenuButton("Змінити дані", Modifier.weight(1f)) {
                navController.popBackStack()
            }

            // Повернення в головне меню
            MenuButton("В меню", Modifier.weight(1f)) {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }
        }
    }
}
