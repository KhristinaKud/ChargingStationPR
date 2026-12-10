package ua.ev_charging_station.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ua.ev_charging_station.ui.theme.ChipColor
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.PurpleCard

// Повзунок з тонкою лінією і круглою ручкою
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>
) {
    val fraction = (value - valueRange.start) / (valueRange.endInclusive - valueRange.start)
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        thumb = {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(PurpleAccent, CircleShape)
                    .border(3.dp, PurpleCard, CircleShape)
            )
        },
        track = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(ChipColor, RoundedCornerShape(3.dp))
            ) {
                // заповнена частина до поточного значення
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .height(6.dp)
                        .background(PurpleCard, RoundedCornerShape(3.dp))
                )
            }
        }
    )
}
