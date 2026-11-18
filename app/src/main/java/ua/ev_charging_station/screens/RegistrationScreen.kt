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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.FormField
import ua.ev_charging_station.components.FormHeader
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.LoadingIndicator
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.SubmitButton
import ua.ev_charging_station.data.RegistrationValidator
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.PurpleCard
@Composable
fun RegistrationScreen(
    navController: NavHostController,
    validator: RegistrationValidator,
    onRegistered: (String, String) -> Unit
) {
    // Стан полів форми
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    // Стан помилок (null — помилки немає)
    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmError by remember { mutableStateOf<String?>(null) }

    // Стан обробки форми
    var isLoading by remember { mutableStateOf(false) }
    var isRegistered by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    // Підказка під паролем оновлюється під час введення (надійність пароля)
    val passwordHint = if (password.isEmpty()) {
        "Мін. 8 символів, велика літера та цифра"
    } else {
        "Надійність пароля: ${validator.passwordStrength(password)}"
    }

    // Обробка натискання кнопки: перевірка всіх полів і "відправка" даних
    val onSubmit: () -> Unit = {
        isRegistered = false
        nameError = validator.validateName(name)
        emailError = validator.validateEmail(email)
        passwordError = validator.validatePassword(password)
        confirmError = validator.validateConfirmPassword(password, confirmPassword)

        val isValid = listOf(nameError, emailError, passwordError, confirmError).all { it == null }

        if (isValid) {
            isLoading = true
            scope.launch {
                delay(2000) // імітація перевірки даних на сервері
                validator.register(email)
                onRegistered(name.trim(), email.trim())
                isLoading = false
                isRegistered = true
            }
        }
    }

    val nameField: @Composable () -> Unit = {
        FormField(
            value = name,
            onValueChange = { name = it; nameError = null },
            label = "Ім'я",
            error = nameError,
            hint = "Як до вас звертатися"
        )
    }
    val emailField: @Composable () -> Unit = {
        FormField(
            value = email,
            onValueChange = { email = it; emailError = null },
            label = "Email",
            error = emailError,
            hint = "Формат: example@mail.com",
            keyboardType = KeyboardType.Email
        )
    }
    val passwordField: @Composable () -> Unit = {
        FormField(
            value = password,
            onValueChange = { password = it; passwordError = null },
            label = "Пароль",
            error = passwordError,
            hint = passwordHint,
            keyboardType = KeyboardType.Password,
            isPassword = true
        )
    }
    val confirmField: @Composable () -> Unit = {
        FormField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it; confirmError = null },
            label = "Підтвердження пароля",
            error = confirmError,
            hint = "Повторіть пароль",
            keyboardType = KeyboardType.Password,
            isPassword = true
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // Широкий екран (планшет / горизонтальна орієнтація)
        val isLargeScreen = maxWidth > 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FormHeader(
                title = "Реєстрація користувача",
                subtitle = "Створіть акаунт зарядної станції EV"
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (isLargeScreen) {
                // Два стовпці: дані користувача зліва, пароль справа
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        nameField()
                        emailField()
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        passwordField()
                        confirmField()
                    }
                }
            } else {
                // Телефон — усі поля одне під одним
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    nameField()
                    emailField()
                    passwordField()
                    confirmField()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Кнопки: підтвердження форми та повернення в меню
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SubmitButton(
                    text = "Зареєструватися",
                    enabled = !isLoading,
                    modifier = Modifier.weight(1f),
                    onSubmit = onSubmit
                )
                MenuButton("В меню", Modifier.weight(1f)) {
                    navController.popBackStack(Screen.MainMenu.route, inclusive = false)
                }
            }

            // Стан завантаження після натискання кнопки
            if (isLoading) {
                LoadingIndicator("Перевірка даних...")
            }

            // Повідомлення про успішну реєстрацію
            if (isRegistered) {
                Spacer(modifier = Modifier.height(8.dp))
                InfoCard(
                    title = "Реєстрація успішна!",
                    containerColor = PurpleCard,
                    titleColor = PurpleAccent
                ) {
                    InfoRow("Ім'я:", name.trim())
                    InfoRow("Email:", email.trim())
                }
            }
        }
    }
}
