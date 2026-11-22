package ua.ev_charging_station.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ua.ev_charging_station.Screen
import ua.ev_charging_station.dbs.ChargingDatabase
import ua.ev_charging_station.repositories.ChargingRepository
import ua.ev_charging_station.screens.ChargingDetailsScreen
import ua.ev_charging_station.screens.ChargingScreen
import ua.ev_charging_station.screens.HistoryScreen
import ua.ev_charging_station.screens.MainMenuScreen
import ua.ev_charging_station.screens.RegistrationScreen
import ua.ev_charging_station.screens.UserInfoScreen
import ua.ev_charging_station.viewModels.ChargingViewModel
import ua.ev_charging_station.viewModels.HistoryViewModel
import ua.ev_charging_station.viewModels.UserViewModel
// навігація
@Composable
fun EvChargingApp(
    navController: NavHostController = rememberNavController()
) {
    // ViewModel створюються на рівні всього застосунку
    val userViewModel: UserViewModel = viewModel()
    val chargingViewModel: ChargingViewModel = viewModel()

    //  ViewModel отримує репозиторій через Factory
    val context = LocalContext.current
    val repository = remember {
        ChargingRepository(ChargingDatabase.getDatabase(context).chargingDao())
    }
    val historyViewModel: HistoryViewModel = viewModel(factory = HistoryViewModel.Factory(repository))

    //  меню оновлюється автоматично
    val userName by userViewModel.userName.collectAsState()
    val userEmail by userViewModel.userEmail.collectAsState()
    val isGuest by userViewModel.isGuest.collectAsState()

    NavHost(navController = navController, startDestination = Screen.MainMenu.route) {

        // Головне меню — показує стан користувача і кнопки переходу
        composable(Screen.MainMenu.route) {
            MainMenuScreen(navController, userName, userEmail, isGuest)
        }

        // Інформація про користувача — збереження даних передається назад через onSave
        composable(Screen.UserInfo.route) {
            UserInfoScreen(
                navController = navController,
                initialName = userName,
                initialEmail = userEmail,
                onSave = userViewModel::updateUser
            )
        }

        // форма реєстрації — після успіху ім'я та email потрапляють у стан користувача
        composable(Screen.Registration.route) {
            RegistrationScreen(
                navController = navController,
                validator = userViewModel.validator,
                onRegistered = userViewModel::updateUser
            )
        }

        // Екран розрахунку зарядки з аргументом userName
        composable(
            route = "${Screen.Charging.route}/{userName}",
            arguments = listOf(navArgument("userName") { type = NavType.StringType })
        ) { backStackEntry ->
            val name = backStackEntry.arguments?.getString("userName") ?: "Гість"
            ChargingScreen(navController, name, chargingViewModel)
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
                currentCharge = args?.getString("charge") ?: "0",
                historyViewModel = historyViewModel,
                userName = userName,
                userEmail = userEmail
            )
        }

        // Історія зарядок з бази даних
        composable(Screen.History.route) {
            HistoryScreen(navController, historyViewModel)
        }
    }
}
