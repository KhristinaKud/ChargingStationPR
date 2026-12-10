package ua.ev_charging_station.data

// Дані графіка енергоспоживання
data class EnergyChartData(
    val labels: List<String>,
    val values: List<Float> // кВт·год
) {
    val average: Float get() = if (values.isEmpty()) 0f else values.average().toFloat()
    val peak: Float get() = values.maxOrNull() ?: 0f
    val peakLabel: String get() = labels.getOrElse(values.indexOf(peak)) { "—" }
    val total: Float get() = values.sum()
}
