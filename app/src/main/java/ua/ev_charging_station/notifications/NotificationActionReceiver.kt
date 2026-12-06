package ua.ev_charging_station.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.app.NotificationManagerCompat

// Обробка кнопок у сповіщенні
class NotificationActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra("notification_id", -1)
        val manager = NotificationManagerCompat.from(context)

        when (intent.action) {
            "CONFIRM" -> {
                Toast.makeText(context, "Подія підтверджена", Toast.LENGTH_SHORT).show()
                if (id != -1) {
                    manager.cancel(id)
                    NotificationState.updateStatus(id, "Підтверджено")
                }
            }
            // повтор через 10 секунд
            "SNOOZE" -> {
                Toast.makeText(context, "Подія відкладена на 10 секунд", Toast.LENGTH_SHORT).show()
                if (id != -1) {
                    manager.cancel(id)
                    scheduleNotification(
                        context,
                        category = intent.getStringExtra("category") ?: NotificationState.CATEGORY_STATION,
                        message = intent.getStringExtra("message") ?: "Нове сповіщення",
                        delaySeconds = 10,
                        interactive = true,
                        id = id,
                        showToast = false
                    )
                    NotificationState.updateStatus(id, "Відкладено")
                }
            }
        }
    }
}
