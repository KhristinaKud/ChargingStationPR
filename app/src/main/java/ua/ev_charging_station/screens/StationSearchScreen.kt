package ua.ev_charging_station.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.FormField
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.PortButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.description
import ua.ev_charging_station.data.state
import ua.ev_charging_station.data.type
import ua.ev_charging_station.ui.theme.CardBgColor
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.StationFilterViewModel

// Пошук, фільтрація та сортування станцій з вибором елемента списку
@Composable
fun StationSearchScreen(navController: NavHostController, viewModel: StationFilterViewModel) {
    val stations = viewModel.filteredStations
    val selected = viewModel.selectedStation
    val controls: @Composable () -> Unit = {
        ScreenTitle("Пошук станцій")

        FormField(
            value = viewModel.searchQuery,
            onValueChange = viewModel::updateSearchQuery,
            label = "Пошук за назвою",
            error = null,
            hint = "Знайдено станцій: ${stations.size}"
        )

        // Фільтр за типом
        FilterLabel("Тип")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf<String?>(null, "Швидка (DC)", "Звичайна (AC)").forEach { type ->
                PortButton(type ?: "Усі", viewModel.filterType == type, Modifier.weight(1f)) {
                    viewModel.updateFilterType(type)
                }
            }
        }

        // Фільтр за потужністю
        FilterLabel("Потужність")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(0.0 to "Будь-яка", 50.0 to "від 50 кВт", 100.0 to "від 100 кВт").forEach { (power, title) ->
                PortButton(title, viewModel.minPower == power, Modifier.weight(1f)) {
                    viewModel.updateMinPower(power)
                }
            }
        }

        // Фільтр за статусом
        FilterLabel("Статус")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PortButton("Усі", !viewModel.onlyFree, Modifier.weight(1f)) { viewModel.updateOnlyFree(false) }
            PortButton("Є вільні порти", viewModel.onlyFree, Modifier.weight(1f)) { viewModel.updateOnlyFree(true) }
        }

        // Сортування
        FilterLabel("Сортування")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Назва", "Тип", "Потужність", "Тариф").forEach { criteria ->
                PortButton(criteria, viewModel.sortBy == criteria, Modifier.weight(1f)) {
                    viewModel.updateSortBy(criteria)
                }
            }
        }

        // Додаткові параметри обраної станції
        selected?.let { station ->
            InfoCard(title = "Вибрана станція: ${station.name}", containerColor = PurpleCard, titleColor = PurpleAccent) {
                InfoRow("Тип:", station.type)
                InfoRow("Потужність:", "${station.maxPowerKw} кВт")
                InfoRow("Тариф:", "${station.pricePerKwh} грн/кВт·год", CostColor)
                InfoRow("Статус:", station.state)
                InfoRow("Вільно портів:", "${station.ports.count { it.isFree }} з ${station.ports.size}")
            }
        }

        MenuButton("В меню") {
            navController.popBackStack(Screen.MainMenu.route, inclusive = false)
        }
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) { controls() }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    stationItems(stations, viewModel.selectedId, viewModel::selectStation)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { controls() } }
                stationItems(stations, viewModel.selectedId, viewModel::selectStation)
            }
        }
    }
}

@Composable
private fun FilterLabel(text: String) {
    Text(text = text, color = InputBgColor, fontSize = 13.sp)
}

// Картки станцій
private fun LazyListScope.stationItems(
    stations: List<ChargingStation>,
    selectedId: Int?,
    onSelect: (Int) -> Unit
) {
    if (stations.isEmpty()) {
        item {
            Text(
                text = "Станцій за цими фільтрами не знайдено",
                color = InputBgColor,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        items(stations, key = { it.id }) { station ->
            val isSelected = station.id == selectedId
            InfoCard(
                title = station.name,
                containerColor = if (isSelected) PurpleCard else CardBgColor,
                titleColor = if (isSelected) CostColor else TextLight,
                modifier = Modifier.clickable { onSelect(station.id) }
            ) {
                InfoRow("Тип:", station.type)
                InfoRow("Потужність:", "${station.maxPowerKw} кВт")
                InfoRow("Статус:", station.state)
                Text(text = station.description, color = TextLight, fontSize = 12.sp)
            }
        }
    }
}
