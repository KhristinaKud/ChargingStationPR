package ua.ev_charging_station.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.PortButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.components.SessionCard
import ua.ev_charging_station.data.ChargingPort
import ua.ev_charging_station.data.SessionStats
import ua.ev_charging_station.data.SessionWithUser
import ua.ev_charging_station.data.SortOption
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.viewModels.HistoryViewModel

// Екран історії зарядок
@Composable
fun HistoryScreen(navController: NavHostController, viewModel: HistoryViewModel) {
    // Дані з ViewModel
    val sessions by viewModel.sessions.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val portFilter by viewModel.portFilter.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()
    val message by viewModel.message.collectAsState()

    // Повідомлення прибирається, коли користувач іде з екрана
    DisposableEffect(Unit) {
        onDispose { viewModel.clearMessage() }
    }

    // Блок керування, однаковий для обох варіантів layout
    val controls: @Composable () -> Unit = {
        HistoryControls(
            stats = stats,
            portFilter = portFilter,
            sortOption = sortOption,
            message = message,
            onPortFilter = viewModel::setPortFilter,
            onSort = viewModel::setSortOption,
            onClear = viewModel::clearHistory,
            onBack = { navController.popBackStack(Screen.MainMenu.route, inclusive = false) }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLargeScreen = maxWidth > 600.dp

        if (isLargeScreen) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    controls()
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    sessionItems(sessions, viewModel::deleteSession)
                }
            }
        } else {
            // Телефон: керування і список в одному прокручуваному списку
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { controls() } }
                sessionItems(sessions, viewModel::deleteSession)
            }
        }
    }
}

// Елементи списку сесій
private fun LazyListScope.sessionItems(
    sessions: List<SessionWithUser>,
    onDelete: (Int) -> Unit
) {
    if (sessions.isEmpty()) {
        item {
            Text(
                text = "Історія порожня. Збережіть розрахунок на екрані деталей.",
                color = InputBgColor,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        items(sessions, key = { it.session.id }) { item ->
            SessionCard(item = item, onDelete = { onDelete(item.session.id) })
        }
    }
}

// Заголовок, статистика, фільтр, сортування та кнопки
@Composable
private fun HistoryControls(
    stats: SessionStats,
    portFilter: ChargingPort?,
    sortOption: SortOption,
    message: String?,
    onPortFilter: (ChargingPort?) -> Unit,
    onSort: (SortOption) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    ScreenTitle("Історія зарядок")

    // Статистика, яку обчислює база
    InfoCard(title = "Статистика") {
        InfoRow("Кількість зарядок:", stats.count.toString())
        InfoRow("Усього енергії:", "${String.format("%.1f", stats.totalEnergy)} кВт·год")
        InfoRow("Середній час:", "${String.format("%.2f", stats.avgTime)} год")
        InfoRow("Усього витрачено:", "${String.format("%.2f", stats.totalCost)} грн", CostColor)
    }

    // Фільтр за портом
    InfoCard(title = "Фільтр за портом") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PortButton("Усі", portFilter == null, Modifier.weight(1f)) { onPortFilter(null) }
            ChargingPort.entries.forEach { port ->
                PortButton(port.title, portFilter == port, Modifier.weight(1f)) { onPortFilter(port) }
            }
        }
    }

    // Сортування
    InfoCard(title = "Сортування") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SortOption.entries.forEach { option ->
                PortButton(option.title, sortOption == option, Modifier.weight(1f)) { onSort(option) }
            }
        }
    }

    // Повідомлення про результат дії
    if (message != null) {
        Text(text = message, color = InputBgColor, fontSize = 14.sp)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MenuButton("Очистити", Modifier.weight(1f), onClear)
        MenuButton("В меню", Modifier.weight(1f), onBack)
    }
}
