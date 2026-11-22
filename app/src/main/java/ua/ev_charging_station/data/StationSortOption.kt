package ua.ev_charging_station.data

// варіанти сортування станцій
enum class StationSortOption(val title: String) {
    NAME("Назва"),
    PRICE("Ціна"),
    POWER("Потужність")
}
