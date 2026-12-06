package ua.ev_charging_station

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import ua.ev_charging_station.composables.EvChargingApp
import ua.ev_charging_station.notifications.createNotificationChannels
import ua.ev_charging_station.ui.theme.MainBgColor

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Дозвіл і канали сповіщень
        ensureNotificationPermission()
        createNotificationChannels(this)
        setContent {
            MaterialTheme {
                // Загальний фон застосунку
                Surface(modifier = Modifier.fillMaxSize(), color = MainBgColor) {
                    Box(modifier = Modifier.windowInsetsPadding(WindowInsets.systemBars)) {
                        EvChargingApp()
                    }
                }
            }
        }
    }

    // Дозвіл на сповіщення
    private fun ensureNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
        }
    }
}
