package ua.ev_charging_station.screens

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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.FormField
import ua.ev_charging_station.components.FormHeader
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.LoadingIndicator
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.SubmitButton
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.viewModels.AuthViewModel

//вхід через API
@Composable
fun LoginScreen(navController: NavHostController, viewModel: AuthViewModel) {
    val token by viewModel.token.collectAsState()
    val role by viewModel.role.collectAsState()
    val protectedData by viewModel.protectedData.collectAsState()
    val adminData by viewModel.adminData.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val message by viewModel.message.collectAsState()
    val error by viewModel.error.collectAsState()

    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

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
                if (token == null) {
                    // Форма логіну
                    FormHeader(title = "Вхід", subtitle = "Увійдіть до акаунту зарядної станції")
                    FormField(login, { login = it }, "Логін", null, "Ваш логін")
                    FormField(
                        password, { password = it }, "Пароль",
                        null, "Ваш пароль", KeyboardType.Password, isPassword = true
                    )
                    SubmitButton("Увійти", !loading) { viewModel.login(login, password) }
                    if (loading) LoadingIndicator("Перевірка даних...")
                } else {
                    Text(
                        text = "Ви увійшли як $role",
                        color = InputBgColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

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
                                    InfoRow("Тариф:", "${station.pricePerKwh} грн/кВт·год", CostColor)
                                }
                            }
                        }
                    }

                    MenuButton("Вийти") { viewModel.logout() }
                }

                MenuButton("В меню") {
                    navController.popBackStack(Screen.MainMenu.route, inclusive = false)
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
