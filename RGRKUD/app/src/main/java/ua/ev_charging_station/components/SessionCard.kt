package ua.ev_charging_station.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ua.ev_charging_station.data.ChargingPort
import ua.ev_charging_station.data.SessionWithUser
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import ua.ev_charging_station.ui.theme.PurpleCard

// Картка однієї сесії зарядки в історії
@Composable
fun SessionCard(item: SessionWithUser, onDelete: () -> Unit) {
    val session = item.session
    val port = ChargingPort.fromName(session.port)
    val date = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date(session.createdAt))

    InfoCard(title = "${port.title} · $date") {
        InfoRow("Користувач:", item.userName)
        InfoRow("Заряд:", "${session.startCharge}% → 100%")
        InfoRow("Енергія:", "${String.format("%.1f", session.energy)} кВт·год")
        InfoRow("Час:", "${String.format("%.2f", session.timeHours)} год")
        InfoRow("Вартість:", "${String.format("%.2f", session.cost)} грн", PurpleCard)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            PortButton(text = "Видалити", isSelected = false, onClick = onDelete)
        }
    }
}
