package ua.ev_charging_station.composables

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import ua.ev_charging_station.api.AuthApi
import ua.ev_charging_station.api.RetrofitClient
import ua.ev_charging_station.api.StationApiService
import ua.ev_charging_station.dataSources.AuthDataStore
import ua.ev_charging_station.dataSources.LocalStationDataSource
import ua.ev_charging_station.dataSources.RemoteStationDataSource
import ua.ev_charging_station.dbs.ChargingDatabase
import ua.ev_charging_station.repositories.ChargingRepository
import ua.ev_charging_station.repositories.StationRepository
import ua.ev_charging_station.screens.AuthScreen
import ua.ev_charging_station.screens.ChargingDetailsScreen
import ua.ev_charging_station.screens.ChargingScreen
import ua.ev_charging_station.screens.ErrorLogScreen
import ua.ev_charging_station.screens.GoogleMapScreen
import ua.ev_charging_station.screens.HistoryScreen
import ua.ev_charging_station.screens.LoginScreen
import ua.ev_charging_station.screens.MainMenuScreen
import ua.ev_charging_station.screens.MonitoringScreen
import ua.ev_charging_station.screens.SensorVectorScreen
import ua.ev_charging_station.screens.EnergyChartScreen
import ua.ev_charging_station.screens.NotificationsScreen
import ua.ev_charging_station.screens.SensorMonitorScreen
import ua.ev_charging_station.screens.StationDetailsScreen
import ua.ev_charging_station.screens.StationSearchScreen
import ua.ev_charging_station.screens.StationsScreen
import ua.ev_charging_station.screens.UserInfoScreen
import ua.ev_charging_station.viewModels.AuthViewModel
import ua.ev_charging_station.viewModels.ChargingViewModel
import ua.ev_charging_station.viewModels.HistoryViewModel
import ua.ev_charging_station.viewModels.StationFilterViewModel
import ua.ev_charging_station.viewModels.StationViewModel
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

    //Retrofit (з токеном і заглушкою сервера)
    val appContext = context.applicationContext
    val authDataStore = remember { AuthDataStore(appContext) }
    val retrofit = remember { RetrofitClient.getRetrofit(appContext, authDataStore) }
    val stationRepository = remember {
        StationRepository(
            LocalStationDataSource(ChargingDatabase.getDatabase(appContext).stationDao()),
            RemoteStationDataSource(retrofit.create(StationApiService::class.java)),
            appContext
        )
    }
    val stationViewModel: StationViewModel =
        viewModel(factory = StationViewModel.Factory(stationRepository, appContext))
    val authViewModel: AuthViewModel =
        viewModel(factory = AuthViewModel.Factory(authDataStore, retrofit.create(AuthApi::class.java), appContext))
    val role by authViewModel.role.collectAsState()
    val token by authViewModel.token.collectAsState()
    val authName by authViewModel.userName.collectAsState()
    val summary by stationViewModel.summary.collectAsState()
    //  меню оновлюється автоматично
    val userName by userViewModel.userName.collectAsState()
    val userEmail by userViewModel.userEmail.collectAsState()

    // Ім'я з реєстрації або з токена входу
    val displayName = userName.ifBlank { authName ?: "" }

    // Вихід: після очищення токена повертаємось на екран входу
    var loggingOut by remember { mutableStateOf(false) }
    LaunchedEffect(loggingOut, token) {
        if (loggingOut && token == null) {
            loggingOut = false
            navController.navigate(Screen.Auth.route) {
                popUpTo(Screen.MainMenu.route) { inclusive = true }
            }
        }
    }

    val logout = {
        authViewModel.logout()
        userViewModel.updateUser("", "")
        loggingOut = true
    }

    NavHost(navController = navController, startDestination = Screen.Auth.route) {
        // Вхід, реєстрація або гість
        composable(Screen.Auth.route) {
            AuthScreen(
                navController = navController,
                authViewModel = authViewModel,
                validator = userViewModel.validator,
                onRegistered = userViewModel::updateUser
            )
        }

        // Головний екран з розділами
        composable(Screen.MainMenu.route) {
            LaunchedEffect(Unit) { stationViewModel.loadStations() } // статистика мережі
            MainMenuScreen(
                navController = navController,
                userName = displayName,
                userEmail = userEmail,
                isGuest = displayName.isBlank(),
                role = role,
                summary = summary,
                onLogout = logout
            )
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

        //мережа станцій
        composable(Screen.Stations.route) {
            StationsScreen(navController, stationViewModel, role)
        }

        // Моніторинг станції в реальному часі
        composable(Screen.Monitoring.route) {
            MonitoringScreen(navController)
        }

        // Пошук, фільтрація та сортування станцій
        composable(Screen.StationSearch.route) {
            LaunchedEffect(Unit) { stationViewModel.loadStations() } // оновити дані станцій
            val filterViewModel: StationFilterViewModel =
                viewModel(factory = StationFilterViewModel.Factory(stationRepository))
            StationSearchScreen(navController, filterViewModel)
        }

        // Мапа Google зі станціями, геолокацією та фільтрами
        composable(Screen.GoogleMap.route) {
            LaunchedEffect(Unit) { stationViewModel.loadStations() }
            val filterViewModel: StationFilterViewModel =
                viewModel(factory = StationFilterViewModel.Factory(stationRepository))
            GoogleMapScreen(navController, filterViewModel)
        }

        // Панель моніторингу сенсорів телефону
        composable(Screen.SensorMonitor.route) {
            SensorMonitorScreen(navController)
        }

        // Локальні сповіщення станції
        composable(Screen.Notifications.route) {
            NotificationsScreen(navController)
        }

        // Графіки енергоспоживання станції
        composable(Screen.EnergyChart.route) {
            EnergyChartScreen(navController)
        }

        // Нахил і обертання станції
        composable(Screen.SensorVector.route) {
            SensorVectorScreen(navController)
        }

        // Деталі станції з аргументом id
        composable(
            route = "${Screen.StationDetails.route}/{id}",
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            StationDetailsScreen(navController, stationViewModel, id)
        }

        // Акаунт: запити до API з токеном
        composable(Screen.Login.route) {
            LoginScreen(navController, authViewModel, onLogout = logout)
        }

        //журнал помилок
        composable(Screen.ErrorLog.route) {
            ErrorLogScreen(navController, stationViewModel)
        }
    }
}
