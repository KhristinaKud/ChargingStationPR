package ua.ev_charging_station.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.FormField
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.components.LoadingIndicator
import ua.ev_charging_station.components.SubmitButton
import ua.ev_charging_station.data.RegistrationValidator
import ua.ev_charging_station.ui.theme.CardBgColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.AuthViewModel

// Стартовий екран: вхід, реєстрація або продовження як гість
@Composable
fun AuthScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    validator: RegistrationValidator,
    onRegistered: (String, String) -> Unit
) {
    val token by authViewModel.token.collectAsState()
    val loading by authViewModel.loading.collectAsState()
    val error by authViewModel.error.collectAsState()

    var isLoginTab by rememberSaveable { mutableStateOf(true) }
    var login by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // Перехід на головний екран;
    val openMain = {
        navController.navigate(Screen.MainMenu.route) {
            popUpTo(Screen.Auth.route) { inclusive = true }
        }
    }

    // Після входу або зі збереженим токеном одразу на головний екран
    LaunchedEffect(token) {
        if (token != null) openMain()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            authViewModel.clearMessages()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            ScreenTitle("Зарядна станція EV")
            Text(
                text = "Увійдіть, зареєструйтесь або продовжіть як гість",
                color = InputBgColor,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Перемикач Вхід / Реєстрація
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBgColor)
                    .padding(4.dp)
            ) {
                AuthTab("Вхід", isLoginTab, Modifier.weight(1f)) { isLoginTab = true }
                AuthTab("Реєстрація", !isLoginTab, Modifier.weight(1f)) { isLoginTab = false }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
            ) {
                if (isLoginTab) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormField(login, { login = it }, "Логін", null, "Тестові акаунти: admin або user")
                        FormField(
                            password, { password = it }, "Пароль",
                            null, "admin123 / user123", KeyboardType.Password, isPassword = true
                        )
                        SubmitButton("Увійти", !loading) { authViewModel.login(login, password) }
                        if (loading) LoadingIndicator("Перевірка даних...")
                    }
                } else {
                    // Форма реєстрації, після успіху на головний екран
                    RegistrationScreen(
                        validator = validator,
                        onRegistered = { name, email ->
                            onRegistered(name, email)
                            openMain()
                        }
                    )
                }
            }

            Text(
                text = "Продовжити як гість",
                color = InputBgColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline,
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .clickable { openMain() }
            )
        }

        SnackbarHost(snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter))
    }
}

// Вкладка перемикача
@Composable
private fun AuthTab(text: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) TextLight else CardBgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) InputBgColor else TextLight,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
