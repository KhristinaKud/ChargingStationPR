package ua.ev_charging_station.dataSources

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.random.Random
// Джерела даних для моніторингу станції
class MonitoringDataSource {
    // нове значення щосекунди, у (Вт),раз на 30 секунд помилка
    fun getChargingPowerFlow(): Flow<Float> = flow {
        while (true) {
            delay(1000)
            if (Random.nextInt(100) < 3) throw IllegalStateException("Збій зв'язку з датчиком")
            emit(Random.nextFloat() * 120_000f)
        }
    }
    //очікувана потужність кожні 1.5 секунди
    fun getForecastFlow(): Flow<Float> = flow {
        while (true) {
            delay(1500)
            emit(40f + Random.nextFloat() * 60f)
        }
    }
}
