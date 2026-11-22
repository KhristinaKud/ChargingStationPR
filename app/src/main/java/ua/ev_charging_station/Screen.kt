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
