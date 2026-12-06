package ua.ev_charging_station

import android.net.Uri

sealed class Screen(val route: String) {

    // Головне меню — стартовий екран
    object MainMenu : Screen("main_menu")

    // Екран інформації про користувача (форма з ім'ям та email)
    object UserInfo : Screen("user_info")

    // Екран реєстрації користувача 
    object Registration : Screen("registration")

    // Екран історії зарядок
    object History : Screen("history")

    //мережа зарядних станцій
    object Stations : Screen("stations")

    //вхід через API
    object Login : Screen("login")

    //журнал помилок (лише ADMIN)
    object ErrorLog : Screen("error_log")

    // Моніторинг станції в реальному часі
    object Monitoring : Screen("monitoring")

    // Список станцій разом із мапою
    object StationsMap : Screen("stations_map")

    // Пошук, фільтрація та сортування станцій
    object StationSearch : Screen("station_search")

    // Мапа Google зі станціями та геолокацією
    object GoogleMap : Screen("google_map")

    // Панель моніторингу сенсорів телефону
    object SensorMonitor : Screen("sensor_monitor")

    // Локальні сповіщення станції
    object Notifications : Screen("notifications")

    // Графіки енергоспоживання станції
    object EnergyChart : Screen("energy_chart")

    // Нахил і обертання станції (користувацький компонент)
    object SensorVector : Screen("sensor_vector")

    // Детальна інформація про станцію, приймає id станції
    object StationDetails : Screen("station_details") {
        fun createRoute(id: Int) = "$route/$id"
    }

    // Екран розрахунку зарядки, приймає ім'я користувача
    object Charging : Screen("charging") {
        fun createRoute(userName: String) = "$route/${Uri.encode(userName)}"
    }

    // Екран деталей розрахунку, приймає порт, ємність батареї та поточний заряд
    object ChargingDetails : Screen("charging_details") {
        fun createRoute(port: String, capacity: Double, charge: Double) =
            "$route/$port/$capacity/$charge"
    }
}
