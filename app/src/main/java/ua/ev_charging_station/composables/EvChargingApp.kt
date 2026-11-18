package ua.ev_charging_station.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ua.ev_charging_station.Screen
import ua.ev_charging_station.screens.ChargingDetailsScreen
import ua.ev_charging_station.screens.ChargingScreen
import ua.ev_charging_station.screens.MainMenuScreen
import ua.ev_charging_station.screens.UserInfoScreen

// навігація
@Composable
fun EvChargingApp5(
    navController: NavHostController = rememberNavController()
) {
    // Стан користувача;  зберігає його при повороті екрана
    var userName by rememberSaveable { mutableStateOf("") }
    var userEmail by rememberSaveable { mutableStateOf("") }

    NavHost(navController = navController, startDestination = Screen.MainMenu.route) {

        // Головне меню — показує стан користувача і кнопки переходу
        composable(Screen.MainMenu.route) {
            MainMenuScreen(navController, userName, userEmail)
        }

        // Інформація про користувача — збереження даних передається назад через onSave
        composable(Screen.UserInfo.route) {
            UserInfoScreen(
                navController = navController,
                initialName = userName,
                initialEmail = userEmail,
                onSave = { name, email ->
                    userName = name
                    userEmail = email
                }
            )
        }

        // Екран розрахунку зарядки з аргументом userName
        composable(
            route = "${Screen.Charging.route}/{userName}",
            arguments = listOf(navArgument("userName") { type = NavType.StringType })
        ) { backStackEntry ->
            val name = backStackEntry.arguments?.getString("userName") ?: "Гість"
            ChargingScreen(navController, name)
        }

        // Екран деталей розрахунку з трьома аргументами
        composable(
            route = "${Screen.ChargingDetails.route}/{port}/{capacity}/{charge}",
            arguments = listOf(
                navArgument("port") { type = NavType.StringType },
                navArgument("capacity") { type = NavType.StringType },
                navArgument("charge") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val args = backStackEntry.arguments
            ChargingDetailsScreen(
                navController = navController,
                portName = args?.getString("port") ?: "",
                capacity = args?.getString("capacity") ?: "0",
                currentCharge = args?.getString("charge") ?: "0"
            )
        }
    }
}
