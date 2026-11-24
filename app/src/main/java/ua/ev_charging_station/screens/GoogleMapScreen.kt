package ua.ev_charging_station.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlinx.coroutines.launch
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.FilterDropdown
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.PortButton
import ua.ev_charging_station.data.state
import ua.ev_charging_station.data.type
import ua.ev_charging_station.ui.theme.CardBgColor
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.StationFilterViewModel
//  Google Maps з геолокацією користувача, фільтрами та списком станцій

@SuppressLint("MissingPermission") // дозвіл перевіряється перед використанням геолокації
@Composable
fun GoogleMapScreen(navController: NavHostController, viewModel: StationFilterViewModel) {
    val context = LocalContext.current
    val stations = viewModel.filteredStations
    val selectedId = viewModel.selectedId

    // Клієнт геолокації та поточна позиція користувача
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    var userLocation by remember { mutableStateOf<LatLng?>(null) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    // Отримання поточної позиції (лише якщо дозвіл надано)
    val requestUserLocation: () -> Unit = {
        if (hasLocationPermission) {
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener { location ->
                    location?.let { userLocation = LatLng(it.latitude, it.longitude) }
                }
        }
    }

    // Запит дозволу на геолокацію
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result.values.any { it }
        requestUserLocation()
    }

    LaunchedEffect(Unit) {
        if (hasLocationPermission) {
            requestUserLocation()
        } else {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    // Камера мапи: спочатку центр Києва
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(50.4501, 30.5234), 11f)
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // камера автоматично фокусується на маркері станції
    LaunchedEffect(selectedId) {
        stations.find { it.id == selectedId }?.let { station ->
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(LatLng(station.latitude, station.longitude), 14f),
                800
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Багаторівнева фільтрація і сортування
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterDropdown(
                label = "Тип",
                options = listOf("Усі", "Швидка (DC)", "Звичайна (AC)"),
                selectedOption = viewModel.filterType ?: "Усі",
                onOptionSelected = { viewModel.updateFilterType(if (it == "Усі") null else it) }
            )
            FilterDropdown(
                label = "Потужність",
                options = listOf("Будь-яка", "від 50 кВт", "від 100 кВт"),
                selectedOption = when (viewModel.minPower) {
                    50.0 -> "від 50 кВт"
                    100.0 -> "від 100 кВт"
                    else -> "Будь-яка"
                },
                onOptionSelected = {
                    viewModel.updateMinPower(
                        when (it) {
                            "від 50 кВт" -> 50.0
                            "від 100 кВт" -> 100.0
                            else -> 0.0
                        }
                    )
                }
            )
            FilterDropdown(
                label = "Статус",
                options = listOf("Усі", "Є вільні порти"),
                selectedOption = if (viewModel.onlyFree) "Є вільні порти" else "Усі",
                onOptionSelected = { viewModel.updateOnlyFree(it == "Є вільні порти") }
            )
            FilterDropdown(
                label = "Сортувати",
                options = listOf("Назва", "Тип", "Потужність", "Тариф"),
                selectedOption = viewModel.sortBy,
                onOptionSelected = viewModel::updateSortBy
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(0.4f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(stations, key = { it.id }) { station ->
                    val isSelected = station.id == selectedId
                    InfoCard(
                        title = station.name,
                        containerColor = if (isSelected) PurpleCard else CardBgColor,
                        titleColor = if (isSelected) CostColor else TextLight,
                        modifier = Modifier.clickable { viewModel.selectStation(station.id) }
                    ) {
                        Text(text = "${station.type} • ${station.state}", color = TextLight, fontSize = 12.sp)
                        Text(text = "Потужність: ${station.maxPowerKw} кВт", color = TextLight, fontSize = 12.sp)
                    }
                }
            }

            // Мапа з маркерами станцій і позицією користувача
            GoogleMap(
                modifier = Modifier
                    .weight(0.6f)
                    .fillMaxHeight(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = hasLocationPermission),
                uiSettings = MapUiSettings(zoomControlsEnabled = true)
            ) {
                stations.forEach { station ->
                    val isSelected = station.id == selectedId
                    val markerState = rememberMarkerState(
                        key = station.id.toString(),
                        position = LatLng(station.latitude, station.longitude)
                    )
                    // Обрана станція з'являється з відкритим InfoWindow
                    LaunchedEffect(isSelected) { if (isSelected) markerState.showInfoWindow() }

                    Marker(
                        state = markerState,
                        title = station.name,
                        snippet = "${station.type} · ${station.state}",
                        icon = BitmapDescriptorFactory.defaultMarker(
                            if (isSelected) BitmapDescriptorFactory.HUE_YELLOW else BitmapDescriptorFactory.HUE_RED
                        ),
                        onClick = {
                            //вибираємо станцію і прокручуємо список до її картки
                            if (selectedId != station.id) viewModel.selectStation(station.id)
                            val index = stations.indexOfFirst { it.id == station.id }
                            if (index >= 0) scope.launch { listState.animateScrollToItem(index) }
                            false
                        }
                    )
                }

                // Маркер поточної позиції користувача
                userLocation?.let { location ->
                    Marker(
                        state = rememberMarkerState(key = location.toString(), position = location),
                        title = "Ви тут",
                        icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)
                    )
                }
            }
        }

        Text(
            text = userLocation?.let { "Ваша позиція: %.4f, %.4f".format(it.latitude, it.longitude) }
                ?: if (hasLocationPermission) "Визначення позиції..." else "Доступ до геолокації не надано",
            color = InputBgColor,
            fontSize = 12.sp
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Переміщення камери до позиції користувача
            PortButton("Моя позиція", false, Modifier.weight(1f)) {
                userLocation?.let { location ->
                    scope.launch {
                        cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(location, 13f), 800)
                    }
                } ?: requestUserLocation()
            }
            MenuButton("В меню", Modifier.weight(1f)) {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }
        }
    }
}