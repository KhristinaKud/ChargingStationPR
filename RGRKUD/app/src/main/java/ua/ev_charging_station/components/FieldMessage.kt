package ua.ev_charging_station.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ua.ev_charging_station.ui.theme.ErrorColor
import ua.ev_charging_station.ui.theme.InputBgColor

@Composable
fun FieldMessage(error: String?, hint: String) {
    Text(
        text = error ?: hint,
        color = if (error != null) ErrorColor else InputBgColor,
        fontSize = 12.sp,
        modifier = Modifier.padding(start = 8.dp, top = 2.dp)
    )
}
