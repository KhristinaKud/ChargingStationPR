package ua.ev_charging_station.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.github.mikephil.charting.charts.CombinedChart
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.CombinedData
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import ua.ev_charging_station.Screen
import ua.ev_charging_station.components.InfoCard
import ua.ev_charging_station.components.InfoRow
import ua.ev_charging_station.components.MenuButton
import ua.ev_charging_station.components.PortButton
import ua.ev_charging_station.components.ScreenTitle
import ua.ev_charging_station.ui.theme.CostColor
import ua.ev_charging_station.ui.theme.ErrorColor
import ua.ev_charging_station.ui.theme.InputBgColor
import ua.ev_charging_station.ui.theme.PurpleAccent
import ua.ev_charging_station.ui.theme.PurpleCard
import ua.ev_charging_station.ui.theme.TextLight
import ua.ev_charging_station.viewModels.EnergyChartViewModel

// Екран графіків енергоспоживання
@Composable
fun EnergyChartScreen(
    navController: NavHostController,
    viewModel: EnergyChartViewModel = viewModel()
) {
    val interval by viewModel.interval.collectAsState()
    val data by viewModel.chartData.collectAsState()
    // Вибрана точка
    var selectedValue by remember { mutableStateOf<Pair<String, Float>?>(null) }
    var chartRef by remember { mutableStateOf<CombinedChart?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ScreenTitle("Енергоспоживання станції")

            // Вибір інтервалу
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Години", "Дні", "Тижні", "Порти").forEach { value ->
                    PortButton(value, interval == value, Modifier.weight(1f)) {
                        selectedValue = null
                        viewModel.updateInterval(value)
                    }
                }
            }

            // Комбінований графік
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
            ) {
                AndroidView(
                    factory = { context ->
                        CombinedChart(context).apply {
                            description.text = "Зарядна станція EV"
                            setTouchEnabled(true)
                            setPinchZoom(true)
                            setScaleEnabled(true)
                            axisRight.isEnabled = false
                            xAxis.granularity = 1f
                            xAxis.isGranularityEnabled = true
                            setBackgroundColor(android.graphics.Color.WHITE)
                            chartRef = this
                        }
                    },
                    update = { chart ->
                        val entriesBar = data.values.mapIndexed { i, v -> BarEntry(i.toFloat(), v) }
                        val entriesLine = data.values.mapIndexed { i, v -> Entry(i.toFloat(), v) }

                        val barDataSet = BarDataSet(entriesBar, "Споживання (кВт·год)").apply {
                            color = PurpleAccent.toArgb()
                            valueTextColor = InputBgColor.toArgb()
                            valueTextSize = 9f
                            isHighlightEnabled = true
                        }
                        val lineDataSet = LineDataSet(entriesLine, "Динаміка споживання").apply {
                            color = PurpleCard.toArgb()
                            lineWidth = 2f
                            setCircleColor(PurpleCard.toArgb())
                            setDrawCircles(true)
                            setDrawValues(false)
                            mode = LineDataSet.Mode.CUBIC_BEZIER
                        }
                        chart.data = CombinedData().apply {
                            setData(BarData(barDataSet))
                            setData(LineData(lineDataSet))
                        }

                        // Лінії середнього і піку
                        chart.axisLeft.removeAllLimitLines()
                        chart.axisLeft.addLimitLine(
                            LimitLine(data.average, "Середнє: ${"%.1f".format(data.average)}").apply {
                                lineColor = CostColor.toArgb()
                                lineWidth = 1.5f
                                enableDashedLine(10f, 10f, 0f)
                            }
                        )
                        chart.axisLeft.addLimitLine(
                            LimitLine(data.peak, "Пік: ${"%.1f".format(data.peak)}").apply {
                                lineColor = ErrorColor.toArgb()
                                lineWidth = 1.5f
                            }
                        )
                        chart.axisLeft.axisMinimum = 0f
                        chart.axisLeft.axisMaximum = data.peak * 1.15f

                        val labels = data.labels
                        chart.xAxis.valueFormatter = object : ValueFormatter() {
                            override fun getFormattedValue(value: Float): String =
                                labels.getOrElse(value.toInt()) { "" }
                        }
                        chart.xAxis.axisMinimum = -0.5f
                        chart.xAxis.axisMaximum = labels.size - 0.5f

                        // Підказка при натисканні
                        chart.setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                            override fun onValueSelected(e: Entry?, h: Highlight?) {
                                if (e != null) selectedValue = Pair(labels.getOrElse(e.x.toInt()) { "" }, e.y)
                            }

                            override fun onNothingSelected() {
                                selectedValue = null
                            }
                        })
                        chart.invalidate()
                    },
                    modifier = Modifier.fillMaxSize()
                )

                selectedValue?.let { (label, value) ->
                    Card(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = PurpleCard)
                    ) {
                        Text(
                            text = "${if (interval == "Порти") "Порт" else "Інтервал"}: $label\nСпоживання: ${"%.1f".format(value)} кВт·год",
                            modifier = Modifier.padding(8.dp),
                            color = TextLight,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Масштабування
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PortButton("Збільшити", false, Modifier.weight(1f)) { chartRef?.zoomIn() }
                PortButton("Зменшити", false, Modifier.weight(1f)) { chartRef?.zoomOut() }
                PortButton("Скинути", false, Modifier.weight(1f)) { chartRef?.fitScreen() }
            }

            // Показники
            InfoCard(title = if (interval == "Порти") "Показники за портами (за добу)" else "Показники за інтервал «$interval»") {
                InfoRow("Середнє споживання:", "${"%.1f".format(data.average)} кВт·год", CostColor)
                InfoRow("Пікове споживання:", "${"%.1f".format(data.peak)} кВт·год (${data.peakLabel})")
                InfoRow("Загалом:", "${"%.1f".format(data.total)} кВт·год")
            }

            MenuButton("В меню") {
                navController.popBackStack(Screen.MainMenu.route, inclusive = false)
            }
        }
    }
}