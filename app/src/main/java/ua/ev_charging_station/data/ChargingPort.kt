package ua.ev_charging_station.data
//enum з портами станції
enum class ChargingPort(
    val title: String,
    val power: Double,
    val comment: String
) {
    AC_7("AC 7 кВт", 7.0, "Зарядка для збереження ресурсу АКБ"),
    DC_50("DC 50 кВт", 50.0, "Оптимальний вибір для міста"),
    DC_120("DC 120 кВт", 120.0, "Максимальна швидкість зарядки на заправці");

    companion object {
        // Безпечне отримання порту за назвою (з аргументу маршруту)
        fun fromName(name: String?): ChargingPort =
            entries.firstOrNull { it.name == name } ?: DC_50
    }
}
