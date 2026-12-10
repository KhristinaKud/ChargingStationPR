package ua.ev_charging_station.viewModels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ua.ev_charging_station.api.AuthApi
import ua.ev_charging_station.api.ErrorHandler
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.LoginRequest
import ua.ev_charging_station.data.TokenPayload
import ua.ev_charging_station.dataSources.AuthDataStore

// ViewModel автентифікації.
class AuthViewModel(
    private val authDataStore: AuthDataStore,
    private val authApi: AuthApi,
    private val context: Context
) : ViewModel() {

    private val _token = MutableStateFlow<String?>(null)
    val token: StateFlow<String?> = _token.asStateFlow()

    // Роль з токена: ADMIN, USER або null (не авторизований)
    private val _role = MutableStateFlow<String?>(null)
    val role: StateFlow<String?> = _role.asStateFlow()

    private val _userName = MutableStateFlow<String?>(null)
    val userName: StateFlow<String?> = _userName.asStateFlow()

    private val _expiresAt = MutableStateFlow<Long?>(null)
    val expiresAt: StateFlow<Long?> = _expiresAt.asStateFlow()

    private val _protectedData = MutableStateFlow<String?>(null)
    val protectedData: StateFlow<String?> = _protectedData.asStateFlow()

    // Дані, доступні лише ADMIN
    private val _adminData = MutableStateFlow<List<ChargingStation>?>(null)
    val adminData: StateFlow<List<ChargingStation>?> = _adminData.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        // Стежимо за токеном у DataStore
        viewModelScope.launch {
            authDataStore.tokenFlow.collect { applyToken(it) }
        }
    }

    private fun applyToken(token: String?) {
        val payload = TokenPayload.parse(token)
        if (token != null && (payload == null || payload.isExpired())) {
            // Токен протермінований або пошкоджений — потрібен повторний вхід
            _error.value = "Термін дії токена минув. Увійдіть повторно"
            viewModelScope.launch { authDataStore.clearToken() }
            setPayload(null, null)
            return
        }
        setPayload(token, payload)
    }

    private fun setPayload(token: String?, payload: TokenPayload?) {
        _token.value = token
        _role.value = payload?.role
        _userName.value = payload?.name
        _expiresAt.value = payload?.exp
    }

    // вхід з перевіркою порожніх полів
    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _error.value = "Заповніть логін і пароль"
            return
        }
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = authApi.login(LoginRequest(username.trim(), password))
                authDataStore.saveToken(response.token)
                _message.value = "Вхід успішний! Роль: ${response.role}"
            } catch (e: Exception) {
                _error.value = ErrorHandler.handleException(context, e)
            } finally {
                _loading.value = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authDataStore.clearToken()
            _protectedData.value = null
            _adminData.value = null
            _message.value = "Ви вийшли з акаунту"
        }
    }

    //перевірка терміну дії токена перед запитом
    private fun isTokenExpired(): Boolean {
        val expires = _expiresAt.value ?: return false
        if (System.currentTimeMillis() <= expires) return false
        _error.value = "Термін дії токена минув. Увійдіть повторно"
        viewModelScope.launch { authDataStore.clearToken() }
        return true
    }

    //без токена сервер поверне 401
    fun loadProtectedData() {
        if (isTokenExpired()) return
        viewModelScope.launch {
            try {
                _protectedData.value = authApi.getProtectedData().message
            } catch (e: Exception) {
                _protectedData.value = null
                _error.value = ErrorHandler.handleException(context, e)
            }
        }
    }

    // Ресурс лише для ADMIN: для USER сервер поверне 403
    fun loadAdminData() {
        if (isTokenExpired()) return
        viewModelScope.launch {
            try {
                _adminData.value = authApi.getAdminOnly()
            } catch (e: Exception) {
                _adminData.value = null
                _error.value = ErrorHandler.handleException(context, e)
            }
        }
    }

    fun clearMessages() {
        _message.value = null
        _error.value = null
    }

    class Factory(
        private val authDataStore: AuthDataStore,
        private val authApi: AuthApi,
        private val context: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AuthViewModel(authDataStore, authApi, context) as T
    }
}
