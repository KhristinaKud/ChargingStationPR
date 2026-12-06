package ua.ev_charging_station.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Dp
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

// Компонент з векторами акселерометра і гіроскопа
@Composable
fun SensorVectorView(
    accelX: Float,
    accelY: Float,
    gyroZ: Float,
    accelColor: Color,
    gyroColor: Color,
    scale: Float,
    size: Dp,
    dialColor: Color,
    modifier: Modifier = Modifier
) {
    // Плавна зміна значень
    val animatedX by animateFloatAsState(targetValue = accelX, label = "accelX")
    val animatedY by animateFloatAsState(targetValue = accelY, label = "accelY")
    val animatedGyro by animateFloatAsState(targetValue = gyroZ, label = "gyroZ")
    // Заповнення шкали: модуль XY відносно 9.81
    val gaugeFraction by animateFloatAsState(
        targetValue = (sqrt(accelX * accelX + accelY * accelY) / 9.81f).coerceIn(0f, 1f),
        label = "gauge"
    )

    Canvas(modifier = modifier.size(size)) {
        val center = Offset(this.size.width / 2, this.size.height / 2)
        val gaugeRadius = min(this.size.width, this.size.height) / 2 * 0.92f
        val radius = gaugeRadius * 0.85f

        // Кругова шкала
        val gaugeTopLeft = Offset(center.x - gaugeRadius, center.y - gaugeRadius)
        val gaugeSize = Size(gaugeRadius * 2, gaugeRadius * 2)
        drawArc(Color.LightGray, -90f, 360f, false, gaugeTopLeft, gaugeSize, style = Stroke(width = 12f))
        drawArc(
            accelColor, -90f, 360f * gaugeFraction, false, gaugeTopLeft, gaugeSize,
            style = Stroke(width = 12f, cap = StrokeCap.Round)
        )

        // Циферблат
        drawCircle(color = Color.White, radius = radius, center = center)
        drawCircle(color = dialColor, radius = radius, center = center, style = Stroke(width = 3f))
        drawCircle(color = dialColor, radius = radius / 2, center = center, style = Stroke(width = 1.5f))
        drawLine(dialColor, Offset(center.x - radius, center.y), Offset(center.x + radius, center.y), 1.5f)
        drawLine(dialColor, Offset(center.x, center.y - radius), Offset(center.x, center.y + radius), 1.5f)

        // Вектор акселерометра
        val accelEnd = Offset(
            (center.x + animatedX * scale).coerceIn(center.x - radius, center.x + radius),
            (center.y - animatedY * scale).coerceIn(center.y - radius, center.y + radius)
        )
        drawLine(color = accelColor, start = center, end = accelEnd, strokeWidth = 8f)
        drawCircle(color = accelColor, radius = 10f, center = accelEnd)

        // Вектор гіроскопа
        val angle = atan2(animatedGyro, 1f)
        val gyroEnd = Offset(center.x + radius * 0.8f * cos(angle), center.y + radius * 0.8f * sin(angle))
        drawLine(color = gyroColor, start = center, end = gyroEnd, strokeWidth = 6f)
        drawCircle(color = gyroColor, radius = 8f, center = gyroEnd)

        drawCircle(color = dialColor, radius = 6f, center = center)
    }
}
