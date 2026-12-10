package ua.ev_charging_station.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.StatItem
import ua.ev_charging_station.components.StatsCard
import ua.ev_charging_station.data.NetworkSummary
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.ErrorColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.SubtleText
import ua.ev_charging_station.ui.theme.TextLight

// Пункт меню: назва, короткий опис і перехід
private data class MenuTile(val title: String, val hint: String = "", val onClick: () -> Unit)

// Головне меню: розділи водія, для ADMIN ще обслуговування станції
@Composable
fun MainMenuScreen(
    navController: NavHostController,
    userName: String,
    userEmail: String,
    isGuest: Boolean = userName.isBlank(),
    role: String? = null, //роль з токена
    summary: NetworkSummary = NetworkSummary(),
    onLogout: () -> Unit = {}
) {
    val go = { route: String -> navController.navigate(route) }
    val isAdmin = role == "ADMIN"

    BoxWithConstraints(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        // На широкому екрані плиток у ряду більше
        val columns = if (maxWidth > 600.dp) 3 else 2

        Column(
            modifier = Modifier
                .widthIn(max = 900.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Заголовок з привітанням
            Text("Зарядна станція EV", color = InputBgColor, fontSize = 14.sp)
            Text(
                text = if (isGuest) "Ви увійшли як гість" else "Вітаємо, $userName!",
                color = InputBgColor,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            if (userEmail.isNotBlank()) {
                Text(userEmail, color = SubtleText, fontSize = 13.sp)
            }
            Spacer(modifier = Modifier.height(12.dp))

            StatusCard(summary, role)

            MainAction { go(Screen.Charging.createRoute(userName.ifBlank { "Гість" })) }

            TileGroup(
                columns,
                "Станції та історія",
                listOf(
                    MenuTile("Мережа", "усі станції") { go(Screen.Stations.route) },
                    MenuTile("Мапа", "Google Maps") { go(Screen.GoogleMap.route) },
                    MenuTile("Пошук", "фільтри") { go(Screen.StationSearch.route) },
                    MenuTile("Історія", "минулі зарядки") { go(Screen.History.route) }
                )
            )
            // розділ обслуговування бачить лише ADMIN
            if (isAdmin) {
                TileGroup(
                    columns,
                    "Обслуговування станції",
                    listOf(
                        MenuTile("Потужність", "зарядки") { go(Screen.Monitoring.route) },
                        MenuTile("Сенсори", "станції") { go(Screen.SensorMonitor.route) },
                        MenuTile("Нахил", "і обертання") { go(Screen.SensorVector.route) },
                        MenuTile("Енергія", "графік") { go(Screen.EnergyChart.route) },
                        MenuTile("Сповіщення", "станції") { go(Screen.Notifications.route) },
                        MenuTile("Журнал помилок") { go(Screen.ErrorLog.route) }
                    )
                )
            }

            TileGroup(
                columns,
                "Профіль",
                listOf(
                    MenuTile("Дані", "водій і авто") { go(Screen.UserInfo.route) },
                    MenuTile("Акаунт", "токен і API") { go(Screen.Login.route) }
                )
            )

            val isLogin = isGuest && role == null
            LogoutButton(if (isLogin) "Увійти" else "Вийти", if (isLogin) InputBgColor else ErrorColor, onLogout)
        }
    }
}

// Картка стану мережі та ролі користувача
@Composable
private fun StatusCard(summary: NetworkSummary, role: String?) {
    StatsCard(
        listOf(
            StatItem("Станцій", summary.stationsCount.toString()),
            StatItem("Вільних портів", summary.freePorts.toString(), CostColor),
            StatItem("Роль", role ?: "Гість")
        )
    )
}

// Велика кнопка розрахунку зарядки
@Composable
private fun MainAction(onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PurpleAccent),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clickable(onClick = onClick)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Розрахувати зарядку", color = PurpleCard, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("час і вартість для вашого авто", color = PurpleCard, fontSize = 12.sp)
            }
            Text("›", color = PurpleCard, fontSize = 28.sp)
        }
    }
}

// Розділ меню: заголовок і плитки в кілька стовпців
@Composable
private fun TileGroup(columns: Int, title: String, tiles: List<MenuTile>) {
    Text(
        text = title,
        color = InputBgColor,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp)
    )
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        tiles.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { Tile(it, Modifier.weight(1f)) }
                // порожнє місце, якщо ряд неповний
                repeat(columns - row.size) { Spacer(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Tile(tile: MenuTile, modifier: Modifier) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TextLight),
        modifier = modifier
            .heightIn(min = 64.dp)
            .clickable(onClick = tile.onClick)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Text(tile.title, color = InputBgColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            if (tile.hint.isNotEmpty()) {
                Text(tile.hint, color = SubtleText, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun LogoutButton(text: String, color: Color, onClick: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = TextLight),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            color = color,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        )
    }
}
