package ua.ev_charging_station.api

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.google.gson.Gson
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.io.IOException
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.LoginRequest
import ua.ev_charging_station.data.LoginResponse
import ua.ev_charging_station.data.Message
import ua.ev_charging_station.data.ProtectedMessage
import ua.ev_charging_station.data.StationPort
import ua.ev_charging_station.data.StationStats
import ua.ev_charging_station.data.TokenPayload
import kotlin.random.Random

// Заглушка сервера (mocked API) замість справжнього сервера.

class MockServerInterceptor(private val context: Context) : Interceptor {

    private val gson = Gson()

    //станції мережі
    private val stations = mutableListOf(
        ChargingStation(
            1, "EV Хрещатик", "вул. Хрещатик, 22", 120.0, 14.5,
            listOf(StationPort("DC", 120.0, true), StationPort("DC", 60.0, false), StationPort("AC", 22.0, true)),
            50.4474, 30.5226
        ),
        ChargingStation(
            2, "EV Оболонь", "просп. Оболонський, 1", 50.0, 12.0,
            listOf(StationPort("DC", 50.0, false), StationPort("AC", 22.0, false)),
            50.4985, 30.4990
        ),
        ChargingStation(
            3, "EV Позняки", "вул. Драгоманова, 31", 60.0, 11.2,
            listOf(StationPort("DC", 60.0, true), StationPort("AC", 11.0, true), StationPort("AC", 11.0, false)),
            50.4007, 30.6380
        ),
        ChargingStation(
            4, "EV Теремки", "просп. Глушкова, 9", 22.0, 9.8,
            listOf(StationPort("AC", 22.0, true), StationPort("AC", 7.0, true)),
            50.3780, 30.4720
        ),
        ChargingStation(
            5, "EV Лівобережна", "Броварський просп., 15", 150.0, 15.9,
            listOf(StationPort("DC", 150.0, false), StationPort("DC", 150.0, true), StationPort("AC", 22.0, false)),
            50.4580, 30.5950
        )
    )

    //тестові користувачі
    private val users = mapOf(
        "admin" to Triple("admin123", "ADMIN", "Адміністратор"),
        "user" to Triple("user123", "USER", "Водій")
    )

    private val tokenLifetime = 5 * 60 * 1000L // токен дійсний 5 хвилин
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        // без мережі відповіді немає
        if (!isNetworkConnected()) throw IOException("Немає з'єднання з сервером")
        Thread.sleep(500) // імітація затримки мережі

        val segments = request.url.encodedPath.trim('/').split("/")
        return try {
            synchronized(this) { route(request, request.method, segments) }
        } catch (e: Exception) {
            respond(request, 500, Message("Внутрішня помилка сервера"))
        }
    }

    // Маршрутизація запитів за методом і шляхом
    private fun route(request: Request, method: String, s: List<String>): Response = when {
        method == "POST" && s == listOf("login") -> login(request)

        //захищені ресурси
        method == "GET" && s == listOf("protected") -> withRole(request, null) { user ->
            respond(request, 200, ProtectedMessage("Вітаємо, ${user.name}! Ваша роль: ${user.role}"))
        }
        method == "GET" && s == listOf("admin-only") -> withRole(request, "ADMIN") {
            respond(request, 200, stations)
        }

        //тестова помилка з потрібним кодом
        method == "GET" && s.size == 2 && s[0] == "error" -> {
            val code = s[1].toIntOrNull() ?: 400
            respond(request, code, Message("Тестова помилка $code"))
        }

        //GET може тимчасово падати для перевірки повторних спроб
        method == "GET" && s == listOf("stations") ->
            temporaryFailure(request) ?: respond(request, 200, stations)
        method == "GET" && s.size == 3 && s[0] == "stations" && s[2] == "stats" ->
            temporaryFailure(request) ?: stats(request, s[1].toIntOrNull())

        //змінювати станції може лише ADMIN
        method == "POST" && s == listOf("stations") -> withRole(request, "ADMIN") { addStation(request) }
        method == "PUT" && s.size == 2 && s[0] == "stations" -> withRole(request, "ADMIN") {
            updateStation(request, s[1].toIntOrNull())
        }
        method == "DELETE" && s.size == 2 && s[0] == "stations" -> withRole(request, "ADMIN") {
            deleteStation(request, s[1].toIntOrNull())
        }

        else -> respond(request, 404, Message("Ресурс не знайдено"))
    }

    //перевірка логіна й пароля, видача токена з роллю
    private fun login(request: Request): Response {
        val body = gson.fromJson(readBody(request), LoginRequest::class.java)
        val user = users[body.username]
        if (user == null || user.first != body.password) {
            return respond(request, 401, Message("Невірний логін або пароль"))
        }
        val token = TokenPayload.createToken(
            TokenPayload(user.third, user.second, System.currentTimeMillis() + tokenLifetime)
        )
        return respond(request, 200, LoginResponse(token, user.second))
    }

    //перевірка токена і ролі перед доступом до ресурсу
    private fun withRole(request: Request, role: String?, block: (TokenPayload) -> Response): Response {
        val header = request.header("Authorization")
            ?: return respond(request, 401, Message("Потрібна авторизація"))
        val payload = TokenPayload.parse(header.removePrefix("Bearer ").trim())
            ?: return respond(request, 401, Message("Невірний токен"))
        if (payload.isExpired()) return respond(request, 401, Message("Термін дії токена минув"))
        if (role != null && payload.role != role) return respond(request, 403, Message("Недостатньо прав"))
        return block(payload)
    }

    //у 30% випадків сервер "тимчасово недоступний" (503)
    private fun temporaryFailure(request: Request): Response? =
        if (Random.nextInt(100) < 30) respond(request, 503, Message("Сервер тимчасово недоступний")) else null
    private fun stats(request: Request, id: Int?): Response {
        val station = stations.find { it.id == id }
            ?: return respond(request, 404, Message("Станцію не знайдено"))
        val total = station.ports.size
        val free = station.ports.count { it.isFree }
        val load = if (total == 0) 0 else (total - free) * 100 / total
        return respond(request, 200, StationStats(station.id, total, free, load, 25 + station.id * 7 % 40))
    }
    private fun addStation(request: Request): Response {
        val body = gson.fromJson(readBody(request), ChargingStation::class.java)
        val newId = (stations.maxOfOrNull { it.id } ?: 0) + 1
        // Новій станції сервер додає порти за її потужністю
        val ports = listOf(StationPort(if (body.maxPowerKw > 22) "DC" else "AC", body.maxPowerKw, true))
        // Якщо координати не передано, сервер ставить станцію в межах Києва
        val latitude = if (body.latitude != 0.0) body.latitude else 50.40 + Random.nextDouble() * 0.10
        val longitude = if (body.longitude != 0.0) body.longitude else 30.45 + Random.nextDouble() * 0.18
        val created = body.copy(id = newId, ports = ports, latitude = latitude, longitude = longitude)
        stations.add(created)
        return respond(request, 200, created)
    }

    private fun updateStation(request: Request, id: Int?): Response {
        val index = stations.indexOfFirst { it.id == id }
        if (index == -1) return respond(request, 404, Message("Станцію не знайдено"))
        val body = gson.fromJson(readBody(request), ChargingStation::class.java)
        val updated = body.copy(
            id = stations[index].id,
            ports = stations[index].ports,
            latitude = stations[index].latitude,
            longitude = stations[index].longitude
        )
        stations[index] = updated
        return respond(request, 200, updated)
    }
    private fun deleteStation(request: Request, id: Int?): Response {
        if (!stations.removeAll { it.id == id }) return respond(request, 404, Message("Станцію не знайдено"))
        return respond(request, 200, Message("Станцію видалено"))
    }

    private fun isNetworkConnected(): Boolean {
        val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capabilities = manager.getNetworkCapabilities(manager.activeNetwork ?: return false) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
    private fun readBody(request: Request): String {
        val buffer = Buffer()
        request.body?.writeTo(buffer)
        return buffer.readUtf8()
    }
    // Формування HTTP-відповіді з JSON-тілом
    private fun respond(request: Request, code: Int, body: Any): Response =
        Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message(if (code < 400) "OK" else "Error")
            .body(gson.toJson(body).toResponseBody("application/json".toMediaType()))
            .build()
}
