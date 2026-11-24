package ua.ev_charging_station.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.FormField
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.LoadingIndicator
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.PortButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.components.StationCard
import ua.ev_charging_station.components.SubmitButton
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.StationSortOption
import ua.ev_charging_station.data.StationStats
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.viewModels.StationViewModel

//екран мережі станцій — дані з сервера або кешу, пошук, фільтр, сортування,
@Composable
fun StationsScreen(
    navController: NavHostController,
    viewModel: StationViewModel,
    role: String?
) {
    val stations by viewModel.stations.collectAsState()
    val summary by viewModel.summary.collectAsState()
    val stats by viewModel.stats.collectAsState()
    val query by viewModel.query.collectAsState()
    val onlyFree by viewModel.onlyFree.collectAsState()
    val sort by viewModel.sort.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val isFromCache by viewModel.isFromCache.collectAsState()
    val error by viewModel.error.collectAsState()
    val message by viewModel.message.collectAsState()
    val isAdmin = role == "ADMIN" //UI залежить від ролі

    //помилки та повідомлення показуються у Snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    // При відкритті екрана: протягом 5 хв дані беруться з кешу, інакше — з сервера
    LaunchedEffect(Unit) { viewModel.loadStations() }

    // Стан форми станції
    var editingId by rememberSaveable { mutableIntStateOf(0) }
    var name by rememberSaveable { mutableStateOf("") }
    var address by rememberSaveable { mutableStateOf("") }
    var power by rememberSaveable { mutableStateOf("") }
    var price by rememberSaveable { mutableStateOf("") }
    var formError by remember { mutableStateOf<String?>(null) }

    val resetForm = {
        editingId = 0; name = ""; address = ""; power = ""; price = ""; formError = null
    }
    val startEdit = { station: ChargingStation ->
        editingId = station.id
        name = station.name
        address = station.address
        power = station.maxPowerKw.toString()
        price = station.pricePerKwh.toString()
        formError = null
    }
    // Перехід до екрана деталей станції з передачею її id
    val openDetails = { id: Int -> navController.navigate(Screen.StationDetails.createRoute(id)) }

    val controls: @Composable () -> Unit = {
        ScreenTitle("Мережа зарядних станцій")

        // Звідки показані дані і хто увійшов
        Text(
            text = (if (isFromCache) "Дані з кешу (локальна база)" else "Дані з сервера") +
                " · Роль: " + (role ?: "гість"),
            color = InputBgColor,
            fontSize = 13.sp
        )

        //агреговані показники
        InfoCard(title = "Підсумок мережі") {
            InfoRow("Станцій:", summary.stationsCount.toString())
            InfoRow("Вільних портів:", summary.freePorts.toString())
            InfoRow("Середній тариф:", "${String.format("%.2f", summary.averagePrice)} грн")
            InfoRow("Найдешевша:", summary.cheapestStation, CostColor)
        }

        //пошук, фільтр, сортування
        FormField(
            value = query,
            onValueChange = viewModel::setQuery,
            label = "Пошук за назвою або адресою",
            error = null,
            hint = "Знайдено станцій: ${stations.size}"
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PortButton("Вільні", onlyFree, Modifier.weight(1f)) { viewModel.setOnlyFree(!onlyFree) }
            StationSortOption.entries.forEach { option ->
                PortButton(option.title, sort == option, Modifier.weight(1f)) { viewModel.setSort(option) }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SubmitButton("Оновити", !loading, Modifier.weight(1f)) { viewModel.loadStations(forceRefresh = true) }
            MenuButton("В меню", Modifier.weight(1f)) {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }
        }

        if (loading) LoadingIndicator("Завантаження з сервера...")

        //форму керування станціями бачить лише ADMIN
        if (isAdmin) {
            InfoCard(title = if (editingId == 0) "Нова станція" else "Редагування станції") {
                FormField(name, { name = it; formError = null }, "Назва", null, "Наприклад: EV Поділ")
                FormField(address, { address = it; formError = null }, "Адреса", null, "Вулиця, будинок")
                FormField(
                    power, { power = it; formError = null }, "Потужність (кВт)",
                    null, "Більше 0", KeyboardType.Number
                )
                FormField(
                    price, { price = it; formError = null }, "Тариф (грн/кВт·год)",
                    formError, "Більше 0", KeyboardType.Number
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SubmitButton(if (editingId == 0) "Додати" else "Зберегти", true, Modifier.weight(1f)) {
                        formError = viewModel.saveStation(editingId, name, address, power, price)
                        if (formError == null) resetForm()
                    }
                    if (editingId != 0) {
                        MenuButton("Скасувати", Modifier.weight(1f)) { resetForm() }
                    }
                }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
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
                    ) { controls() }
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        stationItems(stations, stats, isAdmin, viewModel, startEdit, openDetails)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { controls() } }
                    stationItems(stations, stats, isAdmin, viewModel, startEdit, openDetails)
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

// Список карток станцій
private fun LazyListScope.stationItems(
    stations: List<ChargingStation>,
    stats: Map<Int, StationStats>,
    isAdmin: Boolean,
    viewModel: StationViewModel,
    onEdit: (ChargingStation) -> Unit,
    onOpen: (Int) -> Unit
) {
    if (stations.isEmpty()) {
        item {
            Text(
                text = "Станцій не знайдено",
                color = InputBgColor,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    } else {
        items(stations, key = { it.id }) { station ->
            StationCard(
                station = station,
                stats = stats[station.id],
                isAdmin = isAdmin,
                onStats = { viewModel.loadStats(station.id) },
                onEdit = { onEdit(station) },
                onDelete = { viewModel.deleteStation(station.id) },
                onClick = { onOpen(station.id) }
            )
        }
    }
}
