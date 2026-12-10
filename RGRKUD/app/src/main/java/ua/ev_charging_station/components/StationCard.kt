package ua.ev_charging_station.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.StationStats
import ua.ev_charging_station.ui.theme.ChipColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.SubtleText
import ua.ev_charging_station.ui.theme.TextLight

// картка станції
@Composable
fun StationCard(
    station: ChargingStation,
    stats: StationStats?,
    isAdmin: Boolean,
    onStats: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit = {} //  перехід до деталей станції
) {
    val freePorts = station.ports.count { it.isFree }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = TextLight),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // зелена крапка: є вільні порти, червона: усі зайняті
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(if (freePorts > 0) Color(0xFF3B8D2A) else Color(0xFFC0392B), CircleShape)
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(station.name, color = InputBgColor, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(station.address, color = SubtleText, fontSize = 12.sp)
                    Text("До ${station.maxPowerKw} кВт", color = SubtleText, fontSize = 12.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${station.pricePerKwh} грн",
                        color = PurpleCard,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (freePorts > 0) "вільних: $freePorts" else "зайнято",
                        color = SubtleText,
                        fontSize = 12.sp,
                        textAlign = TextAlign.End
                    )
                }
            }

            // Вкладений масив портів з JSON
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                station.ports.forEach { port ->
                    Text(
                        text = "${port.type} ${port.powerKw.toInt()} · ${if (port.isFree) "вільний" else "зайнятий"}",
                        color = if (port.isFree) TextLight else InputBgColor,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .background(if (port.isFree) PurpleCard else ChipColor, RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            //статистика з другого endpoint
            if (stats != null) {
                HorizontalDivider(color = ChipColor, thickness = 1.dp)
                StatLine("Завантаженість:", "${stats.loadPercent} %")
                StatLine("Вільно портів:", "${stats.freePorts} з ${stats.totalPorts}")
                StatLine("Середня сесія:", "${stats.avgSessionMinutes} хв")
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PortButton("Статистика", false, Modifier.weight(1f), onStats)
                if (isAdmin) {
                    PortButton("Змінити", false, Modifier.weight(1f), onEdit)
                    PortButton("Видалити", false, Modifier.weight(1f), onDelete)
                }
            }
        }
    }
}

// Рядок статистики
@Composable
private fun StatLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, color = SubtleText, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(value, color = InputBgColor, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}
