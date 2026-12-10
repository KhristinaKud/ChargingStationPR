package ua.ev_charging_station.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.TextLight

// Показник для картки
data class StatItem(val label: String, val value: String, val color: Color = TextLight)

//  картка з кількома великими показниками в ряд
@Composable
fun StatsCard(items: List<StatItem>, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PurpleCard),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            items.forEach { item ->
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.label, color = PurpleAccent, fontSize = 12.sp)
                    Text(item.value, color = item.color, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
