package ua.ev_charging_station

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import ua.ev_charging_station.composables.EvChargingApp5
import ua.ev_charging_station.ui.theme.MainBgColor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                // Загальний фон застосунку
                Surface(modifier = Modifier.fillMaxSize(), color = MainBgColor) {
                    // Відступи від системних панелей (статус-бар, навігація)
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars)) {
                        // Навігаційний граф з усіма екранами
                        EvChargingApp5()
                    }
                }
            }
        }
    }
}
