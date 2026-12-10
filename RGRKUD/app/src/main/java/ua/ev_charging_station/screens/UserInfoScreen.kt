package ua.ev_charging_station.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import ua.ev_charging_station.components.EvTextField
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.TopBar
import ua.ev_charging_station.components.SectionCard
@Composable
fun UserInfoScreen(
    navController: NavHostController,
    initialName: String,
    initialEmail: String,
    onSave: (String, String) -> Unit
) {
    // Локальний стан полів форми
    var name by rememberSaveable { mutableStateOf(initialName) }
    var email by rememberSaveable { mutableStateOf(initialEmail) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TopBar("Дані користувача") {
            navController.popBackStack(Screen.MainMenu.route, inclusive = false)
        }

        SectionCard("Профіль водія") {
            EvTextField(value = name, onValueChange = { name = it }, label = "Ім'я")
            EvTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                keyboardType = KeyboardType.Email
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Кнопки групуються в Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Зберегти дані і повернутися в головне меню
            MenuButton("Зберегти", Modifier.weight(1f)) {
                onSave(name.trim(), email.trim())
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }

            // Зберегти дані і перейти до розрахунку, передаючи ім'я як аргумент
            MenuButton("До зарядки", Modifier.weight(1f)) {
                onSave(name.trim(), email.trim())
                navController.navigate(
                    Screen.Charging.createRoute(name.trim().ifBlank { "Гість" })
                )
            }
        }
    }
}
