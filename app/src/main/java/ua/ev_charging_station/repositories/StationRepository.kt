package ua.ev_charging_station.repositories

import android.content.Context
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import ua.ev_charging_station.api.ErrorHandler
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.Message
import ua.ev_charging_station.data.NetworkSummary
import ua.ev_charging_station.data.StationSortOption
import ua.ev_charging_station.data.StationStats
import ua.ev_charging_station.dataSources.LocalStationDataSource
import ua.ev_charging_station.dataSources.RemoteStationDataSource

// Repository об'єднує локальне (Room) і віддалене (сервер) джерела даних.
class StationRepository(
    private val local: LocalStationDataSource,
    private val remote: RemoteStationDataSource,
    private val context: Context
) {

    private val cacheTTL = 5 * 60 * 1000L // кеш вважається свіжим 5 хвилин
    private var lastFetchTime = 0L

    //кеш статистики в пам'яті, щоб не запитувати сервер повторно
    private val statsCache = mutableMapOf<Int, StationStats>()

    // Чи показані дані з кешу і остання помилка (якщо сервер не відповів)
    var isFromCache = false
        private set
    var lastError: String? = null
        private set

    // Список станцій з Room — UI оновлюється автоматично при зміні кешу
    fun observeStations(): Flow<List<ChargingStation>> = local.observeAll()

    // отримання станцій — свіжий кеш, інакше сервер, при помилці сервера — кеш
    suspend fun getAll(forceRefresh: Boolean = false): Result<List<ChargingStation>> {
        lastError = null
        val now = System.currentTimeMillis()
        val localData = local.getAll()

        if (!forceRefresh && localData.isNotEmpty() && now - lastFetchTime < cacheTTL) {
            isFromCache = true
            return Result.success(localData)
        }

        return try {
            val data = retryRequest { remote.fetchAll() }
            local.replaceAll(data)
            lastFetchTime = now
            statsCache.clear()
            isFromCache = false
            Result.success(data)
        } catch (e: Exception) {
            if (localData.isNotEmpty()) {
                //офлайн-доступ — сервер недоступний, віддаємо збережені дані
                isFromCache = true
                lastError = ErrorHandler.handleException(context, e) + ". Показано збережені дані"
                Result.success(localData)
            } else {
                Result.failure(e)
            }
        }
    }

    // статистика станції з кешуванням
    suspend fun getStats(id: Int): Result<StationStats> {
        statsCache[id]?.let { return Result.success(it) }
        return runCatching { retryRequest { remote.fetchStats(id) } }
            .onSuccess { statsCache[id] = it }
    }

    //зміни спочатку на сервері, потім у локальному кеші
    suspend fun add(station: ChargingStation): Result<ChargingStation> = runCatching {
        remote.addStation(station).also { local.insert(it) }
    }

    suspend fun update(station: ChargingStation): Result<ChargingStation> = runCatching {
        remote.updateStation(station).also {
            local.update(it)
            statsCache.remove(it.id)
        }
    }

    suspend fun delete(id: Int): Result<Unit> = runCatching {
        remote.deleteStation(id)
        local.delete(id)
        statsCache.remove(id)
    }

    // тестовий запит, що завжди повертає помилку з кодом
    suspend fun testError(code: Int): Message = remote.fetchError(code)

    // перевірка введених значень станції
    fun validate(name: String, address: String, power: String, price: String): String? = when {
        name.isBlank() -> "Введіть назву станції"
        address.isBlank() -> "Введіть адресу"
        (power.replace(',', '.').toDoubleOrNull() ?: 0.0) <= 0.0 -> "Потужність має бути більше 0"
        (price.replace(',', '.').toDoubleOrNull() ?: 0.0) <= 0.0 -> "Тариф має бути більше 0"
        else -> null
    }

    //фільтрація (пошук, лише з вільними портами)
    fun filterAndSort(
        stations: List<ChargingStation>,
        query: String,
        onlyFree: Boolean,
        sort: StationSortOption
    ): List<ChargingStation> {
        val filtered = stations.filter { station ->
            (query.isBlank() ||
                station.name.contains(query, ignoreCase = true) ||
                station.address.contains(query, ignoreCase = true)) &&
                (!onlyFree || station.ports.any { it.isFree })
        }
        return when (sort) {
            StationSortOption.NAME -> filtered.sortedBy { it.name }
            StationSortOption.PRICE -> filtered.sortedBy { it.pricePerKwh }
            StationSortOption.POWER -> filtered.sortedByDescending { it.maxPowerKw }
        }
    }

    //агрегація даних — підсумок по всій мережі
    fun summarize(stations: List<ChargingStation>): NetworkSummary = NetworkSummary(
        stationsCount = stations.size,
        freePorts = stations.sumOf { station -> station.ports.count { it.isFree } },
        averagePrice = if (stations.isEmpty()) 0.0 else stations.map { it.pricePerKwh }.average(),
        cheapestStation = stations.minByOrNull { it.pricePerKwh }?.name ?: "—"
    )

    // повторні спроби для тимчасових помилок (503, немає з'єднання)
    private suspend fun <T> retryRequest(times: Int = 3, block: suspend () -> T): T {
        var attempt = 0
        var lastException: Exception? = null
        while (attempt < times) {
            try {
                return block()
            } catch (e: Exception) {
                lastException = e
                attempt++
                ErrorHandler.logError(context, "Спроба $attempt з $times: ${ErrorHandler.describe(e)}")
                if (!ErrorHandler.isTemporary(e)) break // постійні помилки не повторюємо
                if (attempt < times) delay(1000L * attempt)
            }
        }
        throw lastException ?: Exception("Невідома помилка")
    }
}
