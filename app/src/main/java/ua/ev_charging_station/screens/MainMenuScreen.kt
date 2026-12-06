package ua.ev_charging_station.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.Screen

@Composable
fun MainMenuScreen(
    navController: NavHostController,
    userName: String,
    userEmail: String,
    isGuest: Boolean = userName.isBlank(),
    role: String? = null //роль з токена
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // Визначаємо, чи екран широкий
        val isLargeScreen = maxWidth > 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ScreenTitle("Зарядна станція EV\nГоловне меню")

            // Картка зі станом користувача
            UserStatusCard(userName, userEmail, isGuest, role)

            Spacer(modifier = Modifier.height(16.dp))

            // Дії кнопок винесені в змінні, щоб не дублювати їх для Row і Column
            val openUserInfo = { navController.navigate(Screen.UserInfo.route) }
            val openRegistration = { navController.navigate(Screen.Registration.route) }
            val openHistory = { navController.navigate(Screen.History.route) }
            val openCharging = {
                navController.navigate(Screen.Charging.createRoute(userName.ifBlank { "Гість" }))
            }
            val openStations = { navController.navigate(Screen.Stations.route) }
            val openLogin = { navController.navigate(Screen.Login.route) }
            val openMonitoring = { navController.navigate(Screen.Monitoring.route) }
            val openStationsMap = { navController.navigate(Screen.StationsMap.route) }
            val openStationSearch = { navController.navigate(Screen.StationSearch.route) }
            val openGoogleMap = { navController.navigate(Screen.GoogleMap.route) }
            val openSensorMonitor = { navController.navigate(Screen.SensorMonitor.route) }
            val openNotifications = { navController.navigate(Screen.Notifications.route) }
            val openEnergyChart = { navController.navigate(Screen.EnergyChart.route) }
            val openSensorVector = { navController.navigate(Screen.SensorVector.route) }
            val openErrorLog = { navController.navigate(Screen.ErrorLog.route) }
            val isAdmin = role == "ADMIN"

            if (isLargeScreen) {
                // Широкий екран
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MenuButton("Інформація про користувача", Modifier.weight(1f), openUserInfo)
                    MenuButton("Реєстрація", Modifier.weight(1f), openRegistration)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MenuButton("Розрахунок зарядки", Modifier.weight(1f), openCharging)
                    MenuButton("Історія зарядок", Modifier.weight(1f), openHistory)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MenuButton("Мережа станцій", Modifier.weight(1f), openStations)
                    MenuButton("Вхід (API)", Modifier.weight(1f), openLogin)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MenuButton("Моніторинг станції", Modifier.weight(1f), openMonitoring)
                    MenuButton("Станції на мапі", Modifier.weight(1f), openStationsMap)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MenuButton("Пошук станцій", Modifier.weight(1f), openStationSearch)
                    MenuButton("Мапа станцій (GPS)", Modifier.weight(1f), openGoogleMap)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MenuButton("Моніторинг сенсорів", Modifier.weight(1f), openSensorMonitor)
                    MenuButton("Сповіщення станції", Modifier.weight(1f), openNotifications)
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MenuButton("Графіки енергоспоживання", Modifier.weight(1f), openEnergyChart)
                    MenuButton("Нахил і обертання станції", Modifier.weight(1f), openSensorVector)
                }
                // журнал помилок бачить лише ADMIN
                if (isAdmin) MenuButton("Журнал помилок", onClick = openErrorLog)
            } else {
                // Вузький екран
                MenuButton("Інформація про користувача", onClick = openUserInfo)
                MenuButton("Реєстрація", onClick = openRegistration)
                MenuButton("Розрахунок зарядки", onClick = openCharging)
                MenuButton("Історія зарядок", onClick = openHistory)
                MenuButton("Мережа станцій", onClick = openStations)
                MenuButton("Вхід (API)", onClick = openLogin)
                MenuButton("Моніторинг станції", onClick = openMonitoring)
                MenuButton("Станції на мапі", onClick = openStationsMap)
                MenuButton("Пошук станцій", onClick = openStationSearch)
                MenuButton("Мапа станцій (GPS)", onClick = openGoogleMap)
                MenuButton("Моніторинг сенсорів", onClick = openSensorMonitor)
                MenuButton("Сповіщення станції", onClick = openNotifications)
                MenuButton("Графіки енергоспоживання", onClick = openEnergyChart)
                MenuButton("Нахил і обертання станції", onClick = openSensorVector)
                if (isAdmin) MenuButton("Журнал помилок", onClick = openErrorLog)
            }
        }
    }
}

@Composable
private fun UserStatusCard(userName: String, userEmail: String, isGuest: Boolean, role: String?) {
    val isUserSet = !isGuest

    InfoCard(title = if (isUserSet) "Вітаємо, $userName!" else "Ви увійшли як гість") {
        InfoRow("Статус:", if (isUserSet) "Користувач" else "Гість")
        InfoRow("Email:", userEmail.ifBlank { "—" })
        InfoRow("Роль (API):", role ?: "не авторизовано")
    }
}
