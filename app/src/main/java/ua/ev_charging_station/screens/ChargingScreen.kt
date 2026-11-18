package ua.ev_charging_station.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.R
import ua.ev_charging_station.components.EvTextField
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.PortButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.data.ChargingPort
import ua.ev_charging_station.Screen
import ua.ev_charging_station.ui.theme.TextLight

@Composable
fun ChargingScreen(navController: NavHostController, userName: String) {
    // Стан обраного порту та полів вводу
    var selectedPort by rememberSaveable { mutableStateOf(ChargingPort.DC_50) }
    var capacityInput by rememberSaveable { mutableStateOf("60") }
    var currentChargeInput by rememberSaveable { mutableStateOf("20") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Зображення станції з ресурсів drawable
        Image(
            painter = painterResource(id = R.drawable.ev),
            contentDescription = "Зарядна станція",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        )

        // Привітання з ім'ям, переданим через NavController
        ScreenTitle("Привіт, $userName!")

        // Вибір порту
        PortSelector(selectedPort = selectedPort, onPortSelected = { selectedPort = it })

        // Поля вводу
        EvTextField(
            value = capacityInput,
            onValueChange = { capacityInput = it },
            label = "Ємність батареї (кВт·год)",
            keyboardType = KeyboardType.Number
        )
        EvTextField(
            value = currentChargeInput,
            onValueChange = { currentChargeInput = it },
            label = "Поточний заряд (%)",
            keyboardType = KeyboardType.Number
        )

        // Кнопки дій
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Перехід на екран деталей з передачею порту, ємності та заряду
            MenuButton("Розрахувати", Modifier.weight(1f)) {
                val capacity = capacityInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                val charge = currentChargeInput.replace(',', '.').toDoubleOrNull() ?: 0.0
                navController.navigate(
                    Screen.ChargingDetails.createRoute(selectedPort.name, capacity, charge)
                )
            }

            // Повернення в головне меню
            MenuButton("В меню", Modifier.weight(1f)) {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }
        }
    }
}


@Composable
private fun PortSelector(
    selectedPort: ChargingPort,
    onPortSelected: (ChargingPort) -> Unit
) {
    InfoCard(title = "Обрано порт: ${selectedPort.title}") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ChargingPort.entries.forEach { port ->
                PortButton(
                    text = port.title,
                    isSelected = port == selectedPort,
                    modifier = Modifier.weight(1f),
                    onClick = { onPortSelected(port) }
                )
            }
        }
        Text(text = selectedPort.comment, fontSize = 13.sp, color = TextLight)
    }
}
