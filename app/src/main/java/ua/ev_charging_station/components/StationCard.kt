package ua.ev_charging_station.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ua.ev_charging_station.data.ChargingStation
import ua.ev_charging_station.data.StationStats
import ua.ev_charging_station.ui.theme.CostColor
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
    InfoCard(title = station.name, modifier = Modifier.clickable { onClick() }) {
        InfoRow("Адреса:", station.address)
        InfoRow("Потужність:", "${station.maxPowerKw} кВт")
        InfoRow("Тариф:", "${station.pricePerKwh} грн/кВт·год", CostColor)

        // Вкладений масив портів з JSON
        station.ports.forEach { port ->
            InfoRow(
                "Порт ${port.type} ${port.powerKw} кВт:",
                if (port.isFree) "вільний" else "зайнятий",
                if (port.isFree) TextLight else CostColor
            )
        }

        //статистика з другого endpoint
        if (stats != null) {
            HorizontalDivider(color = Color(0x33F1F8F4), thickness = 1.dp)
            InfoRow("Завантаженість:", "${stats.loadPercent} %")
            InfoRow("Вільно портів:", "${stats.freePorts} з ${stats.totalPorts}")
            InfoRow("Середня сесія:", "${stats.avgSessionMinutes} хв")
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
