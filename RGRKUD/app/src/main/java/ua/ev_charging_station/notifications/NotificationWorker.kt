package ua.ev_charging_station.notifications

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters

// Показ запланованого сповіщення
class NotificationWorker(appContext: Context, params: WorkerParameters) : Worker(appContext, params) {
    override fun doWork(): Result {
        val id = inputData.getInt("id", NotificationState.nextId())
        val category = inputData.getString("category") ?: NotificationState.CATEGORY_STATION
        val message = inputData.getString("message") ?: "Нове сповіщення"

        // категорію могли вимкнути, поки сповіщення чекало
        if (!NotificationState.isEnabled(category)) {
            NotificationState.updateStatus(id, "Скасовано")
            return Result.success()
        }

        if (inputData.getBoolean("interactive", false)) {
            sendInteractiveNotification(applicationContext, message, category, id)
        } else {
            sendNotification(applicationContext, id, category, message)
        }
        return Result.success()
    }
}
