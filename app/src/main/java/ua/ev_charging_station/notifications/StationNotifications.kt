package ua.ev_charging_station.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import ua.ev_charging_station.MainActivity
import ua.ev_charging_station.data.StationEvent
import java.util.concurrent.TimeUnit

// Канали сповіщень
const val TEMP_CHANNEL = "temp_channel"
const val ACTION_CHANNEL = "action_channel"
const val ADVANCED_CHANNEL = "advanced_channel"

fun channelFor(category: String): String = when (category) {
    NotificationState.CATEGORY_TEMPERATURE -> TEMP_CHANNEL
    NotificationState.CATEGORY_SERVICE -> ACTION_CHANNEL
    else -> ADVANCED_CHANNEL
}

// Створення каналів
fun createNotificationChannels(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val tempChannel = NotificationChannel(
            TEMP_CHANNEL,
            "Сповіщення температури",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Повідомлення про температуру станції" }

        val actionChannel = NotificationChannel(
            ACTION_CHANNEL,
            "Сповіщення дій",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply { description = "Нагадування про обслуговування станції" }

        val advancedChannel = NotificationChannel(
            ADVANCED_CHANNEL,
            "Інтерактивні сповіщення",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Сповіщення про стан станції з діями" }

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(tempChannel)
        manager.createNotificationChannel(actionChannel)
        manager.createNotificationChannel(advancedChannel)
    }
}

// Планування сповіщення через WorkManager
fun scheduleNotification(
    context: Context,
    category: String,
    message: String,
    delaySeconds: Int,
    interactive: Boolean = false,
    id: Int = NotificationState.nextId(),
    showToast: Boolean = true
) {
    if (!NotificationState.isEnabled(category)) {
        Toast.makeText(context, "Категорію «$category» вимкнено", Toast.LENGTH_SHORT).show()
        return
    }
    val workRequest = OneTimeWorkRequestBuilder<NotificationWorker>()
        .setInitialDelay(delaySeconds.toLong(), TimeUnit.SECONDS)
        .setInputData(
            workDataOf(
                "id" to id,
                "category" to category,
                "message" to message,
                "interactive" to interactive
            )
        )
        .build()
    WorkManager.getInstance(context).enqueue(workRequest)
    NotificationState.updateEvent(
        StationEvent(id, category, "Зарядна станція - $category", message, "Заплановано ($delaySeconds с)")
    )
    if (showToast) {
        Toast.makeText(context, "Сповіщення «$category» заплановано на $delaySeconds секунд", Toast.LENGTH_SHORT).show()
    }
}

// Звичайне сповіщення
fun sendNotification(context: Context, id: Int, category: String, message: String) {
    val builder = NotificationCompat.Builder(context, channelFor(category))
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Зарядна станція - $category")
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(openAppIntent(context))
        .setAutoCancel(true)

    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    ) {
        NotificationManagerCompat.from(context).notify(id, builder.build())
        NotificationState.updateEvent(StationEvent(id, category, "Зарядна станція - $category", message, "Надіслано"))
    }
}

// Сповіщення з кнопками Підтвердити і Відкласти
fun sendInteractiveNotification(
    context: Context,
    message: String,
    category: String = NotificationState.CATEGORY_STATION,
    id: Int = NotificationState.nextId()
) {
    if (!NotificationState.isEnabled(category)) {
        Toast.makeText(context, "Категорію «$category» вимкнено", Toast.LENGTH_SHORT).show()
        return
    }
    val confirmIntent = Intent(context, NotificationActionReceiver::class.java).apply {
        action = "CONFIRM"
        putExtra("notification_id", id)
    }
    val confirmPending = PendingIntent.getBroadcast(
        context, id * 10 + 1, confirmIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val snoozeIntent = Intent(context, NotificationActionReceiver::class.java).apply {
        action = "SNOOZE"
        putExtra("notification_id", id)
        putExtra("category", category)
        putExtra("message", message)
    }
    val snoozePending = PendingIntent.getBroadcast(
        context, id * 10 + 2, snoozeIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val builder = NotificationCompat.Builder(context, channelFor(category))
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Зарядна станція - $category")
        .setContentText(message)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(openAppIntent(context))
        .addAction(android.R.drawable.ic_input_add, "Підтвердити", confirmPending)
        .addAction(android.R.drawable.ic_delete, "Відкласти", snoozePending)

    if (ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    ) {
        NotificationManagerCompat.from(context).notify(id, builder.build())
        NotificationState.updateEvent(StationEvent(id, category, "Зарядна станція - $category", message, "Активне"))
    }
}

private fun openAppIntent(context: Context): PendingIntent = PendingIntent.getActivity(
    context, 0,
    Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_SINGLE_TOP },
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)
