package pt.upca.vita_care_project5010.notifications

import android.R
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import pt.upca.vita_care_project5010.MainActivity

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val userMedId = intent.getLongExtra("userMedId", 0L)
        val name = intent.getStringExtra("name") ?: "Medicamento"
        val hour = intent.getIntExtra("hour", 8)
        val minute = intent.getIntExtra("minute", 0)
        val isSnooze = intent.getBooleanExtra("isSnooze", false)

        Reminders.createNotificationChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("userMedId", userMedId.toString())
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            userMedId.hashCode(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, Reminders.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_popup_reminder)
            .setContentTitle("É hora da sua medicação")
            .setContentText(name)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        context.getSystemService(NotificationManager::class.java)?.notify(userMedId.hashCode(), notification)

        if (!isSnooze) {
            Reminders.scheduleRaw(
                context,
                userMedId,
                name,
                hour,
                minute,
                Reminders.calculateNextOccurrence(hour, minute)
            )
        }
    }
}
