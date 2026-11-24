package ua.ev_charging_station.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.TextLight

@Composable
fun StationsMap(
    stations: List<ChargingStation>,
    selectedId: Int?,
    onMarkerClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(InputBgColor)
            .padding(8.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("Вибір станції", color = TextLight, fontWeight = FontWeight.Bold, fontSize = 15.sp)

        // Маркери станцій
        stations.forEach { station ->
            val isSelected = station.id == selectedId
            Text(
                text = station.name,
                color = if (isSelected) CostColor else TextLight,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                fontSize = 14.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) PurpleCard else InputBgColor)
                    .clickable { onMarkerClick(station.id) }
                    .padding(8.dp)
            )
        }

        // Обрана станція
        stations.find { it.id == selectedId }?.let {
            Text("Вибрано: ${it.name}", color = CostColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
    }
}
