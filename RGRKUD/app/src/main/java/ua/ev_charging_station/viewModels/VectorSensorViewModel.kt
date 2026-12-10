package ua.ev_charging_station.viewModels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Дані акселерометра і гіроскопа
data class VectorData(
    val accelX: Float = 0f,
    val accelY: Float = 0f,
    val gyroZ: Float = 0f
)

// ViewModel нахилу і обертання станції
class VectorSensorViewModel : ViewModel() {
    private val _vectorData = MutableStateFlow(VectorData())
    val vectorData: StateFlow<VectorData> = _vectorData.asStateFlow()

    // Налаштування компонента
    var accelColor by mutableStateOf("Фіолетовий")
        private set
    var gyroColor by mutableStateOf("Червоний")
        private set
    var scale by mutableFloatStateOf(10f)
        private set
    var componentSize by mutableFloatStateOf(220f) // dp
        private set

    fun onAccelerometer(x: Float, y: Float) {
        if (x.isFinite() && y.isFinite()) _vectorData.update { it.copy(accelX = x, accelY = y) }
    }

    fun onGyroscope(z: Float) {
        if (z.isFinite()) _vectorData.update { it.copy(gyroZ = z) }
    }

    fun updateAccelColor(value: String) { accelColor = value }
    fun updateGyroColor(value: String) { gyroColor = value }
    fun updateScale(value: Float) { scale = value }
    fun updateComponentSize(value: Float) { componentSize = value }
}
