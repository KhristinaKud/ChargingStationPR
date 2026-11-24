package ua.ev_charging_station.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.PortButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.components.StationsMap
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.description
import ua.ev_charging_station.data.state
import ua.ev_charging_station.data.type
import ua.ev_charging_station.ui.theme.CardBgColor
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.StationViewModel

@Composable
fun StationsMapScreen(navController: NavHostController, viewModel: StationViewModel) {
    val stations by viewModel.allStations.collectAsState()
    // Обрана станція — спільний стан для списку і мапи
    var selectedId by rememberSaveable { mutableStateOf<Int?>(null) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { viewModel.loadStations() }
    // Вибір із мапи: виділяємо станцію і прокручуємо список до її картки
    val onMarkerClick = { id: Int ->
        selectedId = id
        val index = stations.indexOfFirst { it.id == id }
        if (index >= 0) scope.launch { listState.animateScrollToItem(index) }
        Unit
    }
    //  повторне натискання знімає вибір
    val onCardClick = { id: Int -> selectedId = if (selectedId == id) null else id }
    val openDetails = { id: Int -> navController.navigate(Screen.StationDetails.createRoute(id)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ScreenTitle("Станції на мапі")
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StationList(stations, selectedId, listState, onCardClick, openDetails, Modifier.weight(1f))
            StationsMap(stations, selectedId, onMarkerClick, Modifier.weight(1f).fillMaxHeight())
        }

        MenuButton("В меню") {
            navController.popBackStack(Screen.MainMenu.route, inclusive = false)
        }
    }
}

// Динамічний список станцій у картках
@Composable
private fun StationList(
    stations: List<ChargingStation>,
    selectedId: Int?,
    listState: LazyListState,
    onCardClick: (Int) -> Unit,
    onOpenDetails: (Int) -> Unit,
    modifier: Modifier
) {
    LazyColumn(
        state = listState,
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        itemsIndexed(stations, key = { _, station -> station.id }) { _, station ->
            val isSelected = station.id == selectedId
            InfoCard(
                title = station.name,
                containerColor = if (isSelected) PurpleCard else CardBgColor,
                titleColor = if (isSelected) CostColor else TextLight,
                modifier = Modifier.clickable { onCardClick(station.id) }
            ) {
                Text(text = station.type, color = TextLight, fontSize = 13.sp)
                Text(text = station.state, color = TextLight, fontSize = 13.sp)
                Text(text = station.description, color = TextLight, fontSize = 12.sp)
                PortButton("Детальніше", false, Modifier.fillMaxWidth()) { onOpenDetails(station.id) }
            }
        }
    }
}
