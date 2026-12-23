package pt.upca.vita_care_project5010.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import pt.upca.vita_care_project5010.data.model.UserMed
import java.util.Calendar

object Reminders {
    const val CHANNEL_ID = "vitacare_meds"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Lembretes de Medicação",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                enableLights(true)
                lightColor = Color.RED
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 800, 400, 800, 400, 800)
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build()
                )
            }
            context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    fun calculateNextOccurrence(hour: Int, minute: Int): Long {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }
        return calendar.timeInMillis
    }

    private fun getPendingIntent(
        context: Context,
        userMedId: Long,
        name: String,
        hour: Int,
        minute: Int,
        isSnooze: Boolean
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("userMedId", userMedId)
            putExtra("name", name)
            putExtra("hour", hour)
            putExtra("minute", minute)
            putExtra("isSnooze", isSnooze)
        }
        val requestCode = (userMedId.hashCode() * 31) + if (isSnooze) 1 else 0
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun scheduleRaw(
        context: Context,
        userMedId: Long,
        name: String,
        hour: Int,
        minute: Int,
        triggerAtMillis: Long,
        isSnooze: Boolean = false
    ) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val pendingIntent = getPendingIntent(context, userMedId, name, hour, minute, isSnooze)

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun schedule(context: Context, med: UserMed) {
        val nextTime = calculateNextOccurrence(med.hour, med.minute)
        scheduleRaw(context, med.id, med.name, med.hour, med.minute, nextTime)
    }

    fun snooze(context: Context, med: UserMed, minutes: Int = 10) {
        val snoozeTime = System.currentTimeMillis() + (minutes * 60 * 1000)
        scheduleRaw(context, med.id, med.name, med.hour, med.minute, snoozeTime, isSnooze = true)
    }

    fun cancel(context: Context, med: UserMed) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(getPendingIntent(context, med.id, med.name, med.hour, med.minute, isSnooze = false))
        alarmManager.cancel(getPendingIntent(context, med.id, med.name, med.hour, med.minute, isSnooze = true))
    }
}
