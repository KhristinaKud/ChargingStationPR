package ua.ev_charging_station.screens

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.LoadingIndicator
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.SubmitButton
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.viewModels.AuthViewModel
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.components.TopBar
import ua.ev_charging_station.components.SectionCard
import ua.ev_charging_station.ui.theme.SubtleText

// Акаунт користувача: дані з токена і захищені запити до API
@Composable
fun LoginScreen(navController: NavHostController, viewModel: AuthViewModel, onLogout: () -> Unit = {}) {
    val token by viewModel.token.collectAsState()
    val role by viewModel.role.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val expiresAt by viewModel.expiresAt.collectAsState()
    val protectedData by viewModel.protectedData.collectAsState()
    val adminData by viewModel.adminData.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val message by viewModel.message.collectAsState()
    val error by viewModel.error.collectAsState()

    // Повідомлення про успіх або помилку — у Snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(message, error) {
        (error ?: message)?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessages()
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
            // На широкому екрані форма не розтягується на всю ширину
            Column(
                modifier = Modifier.widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TopBar("Акаунт") {
                    navController.popBackStack(Screen.MainMenu.route, inclusive = false)
                }

                if (token == null) {
                    // Гість: вхід лише на стартовому екрані
                    SectionCard("Акаунт") {
                        Text("Ви увійшли як гість", color = InputBgColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Увійдіть, щоб отримати доступ до захищених даних", color = SubtleText, fontSize = 13.sp)
                    }
                    SubmitButton("Увійти", true) { onLogout() }
                } else {
                    SectionCard("Профіль з токена") {
                        InfoRow("Логін:", userName ?: "—")
                        InfoRow("Роль:", role ?: "—", PurpleCard)
                        expiresAt?.let {
                            InfoRow("Діє до:", SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(it)))
                        }
                    }

                    // Захищений ресурс
                    MenuButton("Захищені дані") { viewModel.loadProtectedData() }
                    protectedData?.let { Text(text = it, color = InputBgColor, fontSize = 15.sp) }

                    //  кнопку і дані адміністратора бачить лише ADMIN
                    if (role == "ADMIN") {
                        MenuButton("Дані адміністратора") { viewModel.loadAdminData() }
                        adminData?.let { stations ->
                            Text(
                                text = "Зарядні станції",
                                color = InputBgColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            stations.forEach { station ->
                                InfoCard(title = station.name) {
                                    InfoRow("Потужність:", "${station.maxPowerKw} кВт")
                                    InfoRow("Тариф:", "${station.pricePerKwh} грн/кВт·год", PurpleCard)
                                }
                            }
                        }
                    }
                    if (loading) LoadingIndicator("Завантаження...")

                    MenuButton("Вийти") { onLogout() }
                }

            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
