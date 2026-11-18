package ua.ev_charging_station.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.TextLight

//Кнопка вибору порту станції
@Composable
fun PortButton(
    text: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) PurpleAccent else InputBgColor
        ),
        contentPadding = PaddingValues(4.dp),
        modifier = modifier
    ) {
        Text(text, fontSize = 12.sp, color = TextLight)
    }
}
