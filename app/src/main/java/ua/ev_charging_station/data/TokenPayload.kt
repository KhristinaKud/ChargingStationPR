package ua.ev_charging_station.data

import android.util.Base64
import com.google.gson.Gson

// вміст тестового токена (mocked JWT):
data class TokenPayload(
    val name: String,
    val role: String,
    val exp: Long                  // час закінчення дії,
) {
    fun isExpired(): Boolean = System.currentTimeMillis() > exp
    companion object {
        private val gson = Gson()
        private const val FLAGS = Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        private const val SIGNATURE = "mock-signature"

        // Створення токена (використовує заглушка сервера)
        fun createToken(payload: TokenPayload): String {
            val header = encode("""{"alg":"none","typ":"JWT"}""")
            val body = encode(gson.toJson(payload))
            return "$header.$body.$SIGNATURE"
        }

        // Розбір токена; null — токен неправильний
        fun parse(token: String?): TokenPayload? {
            if (token.isNullOrBlank()) return null
            return try {
                val parts = token.split(".")
                if (parts.size != 3 || parts[2] != SIGNATURE) return null
                val json = String(Base64.decode(parts[1], FLAGS))
                val payload = gson.fromJson(json, TokenPayload::class.java)
                if (payload.role.isBlank()) null else payload
            } catch (e: Exception) {
                null
            }
        }

        private fun encode(text: String): String =
            Base64.encodeToString(text.toByteArray(), FLAGS)
    }
}
