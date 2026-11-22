package ua.ev_charging_station.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ua.ev_charging_station.data.RegistrationValidator

// ViewModel користувача: один на весь застосунок,
// тому зміна на одному екрані одразу видна на інших
class UserViewModel : ViewModel() {

    // Model — перевірка даних реєстрації (зберігає зареєстровані email)
    val validator = RegistrationValidator()

    // Ім'я користувача
    private val _userName = MutableStateFlow("")
    val userName: StateFlow<String> = _userName.asStateFlow()

    // Email користувача
    private val _userEmail = MutableStateFlow("")
    val userEmail: StateFlow<String> = _userEmail.asStateFlow()

    // Гість чи ні — обчислюється з імені автоматично
    val isGuest: StateFlow<Boolean> = _userName
        .map { it.isBlank() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    // Збереження даних користувача (з екрана користувача або після реєстрації)
    fun updateUser(name: String, email: String) {
        _userName.value = name.trim()
        _userEmail.value = email.trim()
    }
}
