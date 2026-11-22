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
    isGuest: Boolean = userName.isBlank()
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
            UserStatusCard(userName, userEmail, isGuest)

            Spacer(modifier = Modifier.height(16.dp))

            // Дії кнопок винесені в змінні, щоб не дублювати їх для Row і Column
            val openUserInfo = { navController.navigate(Screen.UserInfo.route) }
            val openRegistration = { navController.navigate(Screen.Registration.route) }
            val openHistory = { navController.navigate(Screen.History.route) }
            val openCharging = {
                navController.navigate(Screen.Charging.createRoute(userName.ifBlank { "Гість" }))
            }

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
            } else {
                // Вузький екран
                MenuButton("Інформація про користувача", onClick = openUserInfo)
                MenuButton("Реєстрація", onClick = openRegistration)
                MenuButton("Розрахунок зарядки", onClick = openCharging)
                MenuButton("Історія зарядок", onClick = openHistory)
            }
        }
    }
}

@Composable
private fun UserStatusCard(userName: String, userEmail: String, isGuest: Boolean) {
    val isUserSet = !isGuest

    InfoCard(title = if (isUserSet) "Вітаємо, $userName!" else "Ви увійшли як гість") {
        InfoRow("Статус:", if (isUserSet) "Користувач" else "Гість")
        InfoRow("Email:", userEmail.ifBlank { "—" })
    }
}
