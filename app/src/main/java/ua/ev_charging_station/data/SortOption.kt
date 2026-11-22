package ua.ev_charging_station.data

// Варіанти сортування історії
enum class SortOption(val title: String, val key: String) {
    DATE("Нові", "date"),
    COST("Вартість", "cost"),
    ENERGY("Енергія", "energy")
}
