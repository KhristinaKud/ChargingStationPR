package ua.ev_charging_station.api

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import retrofit2.HttpException
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// обробник помилок мережевих запитів.
object ErrorHandler {

    private const val TAG = "EvErrorHandler"
    private const val LOG_FILE = "error_log.txt"

    // перевірка підключення до Інтернету перед запитом
    fun isInternetAvailable(context: Context): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // різні повідомлення для різних HTTP-кодів
    fun describe(e: Throwable): String = when (e) {
        is HttpException -> when (e.code()) {
            400 -> "Некоректний запит"
            401 -> "Потрібна авторизація або токен недійсний"
            403 -> "Доступ заборонено: недостатньо прав"
            404 -> "Ресурс не знайдено"
            500 -> "Внутрішня помилка сервера, спробуйте пізніше"
            503 -> "Сервер тимчасово недоступний"
            else -> "Помилка сервера: ${e.code()}"
        }
        is IOException -> "Немає з'єднання з сервером"
        else -> "Помилка: ${e.localizedMessage ?: "невідома"}"
    }

    // Тимчасові помилки, які має сенс повторити
    fun isTemporary(e: Throwable): Boolean =
        e is IOException || (e is HttpException && e.code() in listOf(500, 502, 503, 504))

    // повідомлення для UI + запис у журнал
    fun handleException(context: Context, e: Throwable): String {
        val message = describe(e)
        logError(context, message)
        return message
    }

    // запис помилки у файл error_log.txt
    fun logError(context: Context, message: String) {
        Log.e(TAG, message)
        try {
            val time = SimpleDateFormat("dd.MM HH:mm:ss", Locale.getDefault()).format(Date())
            File(context.filesDir, LOG_FILE).appendText("$time  $message\n")
        } catch (e: Exception) {
            Log.e(TAG, "Не вдалося записати журнал: ${e.localizedMessage}")
        }
    }

    // Читання журналу
    fun readLog(context: Context): List<String> {
        val file = File(context.filesDir, LOG_FILE)
        return if (file.exists()) file.readLines().filter { it.isNotBlank() }.reversed() else emptyList()
    }

    fun clearLog(context: Context) {
        File(context.filesDir, LOG_FILE).delete()
    }
}
