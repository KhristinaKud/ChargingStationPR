package ua.ev_charging_station.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.api.ErrorHandler
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.PortButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.StationViewModel

//перевірка обробки HTTP-помилок і перегляд журналу помилок (доступно лише ADMIN)
@Composable
fun ErrorLogScreen(navController: NavHostController, viewModel: StationViewModel) {
    val context = LocalContext.current
    val error by viewModel.error.collectAsState()

    // Записи журналу з файлу error_log.txt
    var logLines by remember { mutableStateOf(ErrorHandler.readLog(context)) }
    val hasInternet = ErrorHandler.isInternetAvailable(context)

    // Помилка показується у Snackbar, після чого журнал перечитується
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(error) {
        error?.let {
            logLines = ErrorHandler.readLog(context)
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.widthIn(max = 700.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ScreenTitle("Журнал помилок")

                InfoCard(title = "Стан мережі") {
                    InfoRow("Підключення до Інтернету:", if (hasInternet) "є" else "немає")
                    InfoRow("Записів у журналі:", logLines.size.toString())
                }

                // Запити, які повертають різні HTTP-коди
                InfoCard(title = "Перевірка HTTP-кодів") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(400, 401, 403).forEach { code ->
                            PortButton(code.toString(), false, Modifier.weight(1f)) { viewModel.fetchError(code) }
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(404, 500, 503).forEach { code ->
                            PortButton(code.toString(), false, Modifier.weight(1f)) { viewModel.fetchError(code) }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MenuButton("Оновити", Modifier.weight(1f)) { logLines = ErrorHandler.readLog(context) }
                    MenuButton("Очистити", Modifier.weight(1f)) {
                        ErrorHandler.clearLog(context)
                        logLines = emptyList()
                    }
                }
                MenuButton("В меню") {
                    navController.popBackStack(Screen.MainMenu.route, inclusive = false)
                }

                // Останні записи журналу
                InfoCard(title = "Записи") {
                    if (logLines.isEmpty()) {
                        Text("Журнал порожній", color = TextLight, fontSize = 14.sp)
                    } else {
                        logLines.take(50).forEach { line ->
                            Text(line, color = TextLight, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
