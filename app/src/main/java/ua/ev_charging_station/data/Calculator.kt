package ua.ev_charging_station.data

class Calculator {
    fun calculateChargingData(
        batteryCapacity: String,
        currentCharge: String,
        chargerPower: String
    ): Pair<Double, Double> {
        val capacity = batteryCapacity.toDoubleOrNull() ?: 0.0
        val current = currentCharge.toDoubleOrNull() ?: 0.0
        val power = chargerPower.toDoubleOrNull() ?: 0.0

        if (power <= 0.0 || current >= 100.0) return Pair(0.0, 0.0)

        // Необхідна енергія для 100% заряду
        val neededPercent = (100.0 - current) / 100.0
        val neededEnergyKWh = capacity * neededPercent

        // Час зарядки (годин) з урахуванням ККД
        val timeHours = neededEnergyKWh / (power * 0.9)

        // Вартість за тарифом 4.32 грн/кВт·год
        val costGrn = neededEnergyKWh * 4.32

        return Pair(timeHours, costGrn)
    }

    // Перевірка введених даних перед розрахунком
    fun validateInput(batteryCapacity: String, currentCharge: String): String? {
        val capacity = batteryCapacity.replace(',', '.').toDoubleOrNull()
        val current = currentCharge.replace(',', '.').toDoubleOrNull()
        return when {
            capacity == null || capacity <= 0.0 -> "Ємність батареї має бути числом більше 0"
            current == null || current < 0.0 || current > 100.0 -> "Поточний заряд має бути від 0 до 100 %"
            current == 100.0 -> "Батарея вже заряджена на 100 %"
            else -> null
        }
    }

    // Скільки енергії потрібно до 100%
    fun neededEnergy(batteryCapacity: String, currentCharge: String): Double {
        val capacity = batteryCapacity.replace(',', '.').toDoubleOrNull() ?: return 0.0
        val current = currentCharge.replace(',', '.').toDoubleOrNull() ?: return 0.0
        if (capacity <= 0.0 || current !in 0.0..100.0) return 0.0
        return capacity * (100.0 - current) / 100.0
    }
}
