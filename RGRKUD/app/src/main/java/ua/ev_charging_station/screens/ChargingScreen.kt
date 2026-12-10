package ua.ev_charging_station.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.R
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.FormField
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.LoadingIndicator
import ua.ev_charging_station.components.PortButton
import ua.ev_charging_station.components.SectionCard
import ua.ev_charging_station.components.TopBar
import ua.ev_charging_station.components.SubmitButton
import ua.ev_charging_station.data.ChargingPort
import ua.ev_charging_station.ui.theme.ErrorColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.SubtleText
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.ChargingUiState
import ua.ev_charging_station.viewModels.ChargingViewModel
// Екран розрахунку зарядки (View у MVVM)
@Composable
fun ChargingScreen(
    navController: NavHostController,
    userName: String,
    viewModel: ChargingViewModel
) {
    //  при зміні значення у ViewModel екран перемальовується
    val selectedPort by viewModel.selectedPort.collectAsState()
    val capacity by viewModel.capacity.collectAsState()
    val currentCharge by viewModel.currentCharge.collectAsState()
    val neededEnergy by viewModel.neededEnergy.collectAsState()
    val uiState by viewModel.uiState.collectAsState()

    // Після успішного розрахунку — перехід на екран деталей з аргументами
    LaunchedEffect(uiState) {
        val state = uiState
        if (state is ChargingUiState.Success) {
            navController.navigate(
                Screen.ChargingDetails.createRoute(state.port.name, state.capacity, state.currentCharge)
            )
            viewModel.resetState()
        }
    }

    val isLoading = uiState is ChargingUiState.Loading
    val errorMessage = (uiState as? ChargingUiState.Error)?.message

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLargeScreen = maxWidth > 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Заголовок з кнопкою «назад» (повернення в меню)
            TopBar("Розрахунок зарядки") {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }

            if (isLargeScreen) {
                // Широкий екран
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StationImage(Modifier.weight(1f).height(260.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ChargingForm(
                            userName, selectedPort, capacity, currentCharge, neededEnergy,
                            isLoading, errorMessage, viewModel
                        )
                    }
                }
            } else {
                // Телефон
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StationImage(Modifier.fillMaxWidth().height(150.dp))
                    ChargingForm(
                        userName, selectedPort, capacity, currentCharge, neededEnergy,
                        isLoading, errorMessage, viewModel
                    )
                }
            }
        }
    }
}

// Зображення зарядної станції
@Composable
private fun StationImage(modifier: Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ev),
        contentDescription = "Зарядна станція",
        contentScale = ContentScale.Fit,
        modifier = modifier.clip(RoundedCornerShape(20.dp))
    )
}

// Форма розрахунку: привітання, порт, поля, кнопка та стани
@Composable
private fun ChargingForm(
    userName: String,
    selectedPort: ChargingPort,
    capacity: String,
    currentCharge: String,
    neededEnergy: Double,
    isLoading: Boolean,
    errorMessage: String?,
    viewModel: ChargingViewModel
) {
    // Привітання з ім'ям, переданим через NavController
    Text("Привіт, $userName!", color = InputBgColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)

    // Вибір порту
    PortSelector(selectedPort = selectedPort, onPortSelected = viewModel::selectPort)

    // Поля вводу
    SectionCard("Дані авто") {
        FormField(
            value = capacity,
            onValueChange = viewModel::onCapacityChange,
            label = "Ємність батареї (кВт·год)",
            error = null,
            hint = "Наприклад: 60",
            keyboardType = KeyboardType.Number
        )
        FormField(
            value = currentCharge,
            onValueChange = viewModel::onCurrentChargeChange,
            label = "Поточний заряд (%)",
            error = null,
            // Похідна величина з ViewModel оновлюється під час введення
            hint = "Потрібно енергії до 100%: ${String.format("%.1f", neededEnergy)} кВт·год",
            keyboardType = KeyboardType.Number
        )
    }

    // Запуск асинхронного розрахунку у ViewModel
    SubmitButton(
        text = "Розрахувати",
        enabled = !isLoading,
        onSubmit = viewModel::calculate
    )

    // Стан завантаження
    if (isLoading) {
        LoadingIndicator("Розрахунок зарядки...")
    }

    // Стан помилки
    if (errorMessage != null) {
        InfoCard(title = "Помилка", containerColor = ErrorColor) {
            Text(text = errorMessage, color = TextLight, fontSize = 14.sp)
        }
    }
}

// Блок вибору порту станції
@Composable
private fun PortSelector(
    selectedPort: ChargingPort,
    onPortSelected: (ChargingPort) -> Unit
) {
    SectionCard("Порт зарядки: ${selectedPort.title}") {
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
        Text(text = selectedPort.comment, fontSize = 13.sp, color = SubtleText)
    }
}
