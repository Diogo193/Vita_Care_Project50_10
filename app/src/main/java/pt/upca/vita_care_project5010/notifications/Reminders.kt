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
import pt.upca.vita_care_project5010.data.model.ReminderStatus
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

    fun calculateNextOccurrence(med: UserMed): Long {
        if (med.reminderStatus == ReminderStatus.POSTPONED && med.postponedUntilAt != null && med.postponedUntilAt > System.currentTimeMillis()) {
            return med.postponedUntilAt
        }

        val now = Calendar.getInstance()
        val currentDayOfWeek = when (now.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }

        val nowMillis = System.currentTimeMillis()
        val days = if (med.daysOfWeek.isEmpty()) listOf(1, 2, 3, 4, 5, 6, 7) else med.daysOfWeek

        for (offset in 0..7) {
            val targetDay = ((currentDayOfWeek - 1 + offset) % 7) + 1
            if (targetDay in days) {
                val cal = now.clone() as Calendar
                cal.add(Calendar.DAY_OF_YEAR, offset)
                cal.set(Calendar.HOUR_OF_DAY, med.hour)
                cal.set(Calendar.MINUTE, med.minute)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)

                if (offset == 0) {
                    if (med.reminderStatus == ReminderStatus.TAKEN) continue
                    if (cal.timeInMillis > nowMillis) {
                        return cal.timeInMillis
                    }
                } else {
                    return cal.timeInMillis
                }
            }
        }
        return System.currentTimeMillis() + 24 * 3600 * 1000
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

    fun areRemindersEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences("vitacare_settings", Context.MODE_PRIVATE)
        return prefs.getBoolean("isRemindersEnabled", true)
    }

    fun schedule(context: Context, med: UserMed) {
        if (!areRemindersEnabled(context)) return
        val nextTime = calculateNextOccurrence(med)
        scheduleRaw(context, med.id, med.name, med.hour, med.minute, nextTime)
    }

    fun snooze(context: Context, med: UserMed, minutes: Int = 10) {
        if (!areRemindersEnabled(context)) return
        val snoozeTime = System.currentTimeMillis() + (minutes * 60 * 1000)
        scheduleRaw(context, med.id, med.name, med.hour, med.minute, snoozeTime, isSnooze = true)
    }

    fun cancel(context: Context, med: UserMed) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.cancel(getPendingIntent(context, med.id, med.name, med.hour, med.minute, isSnooze = false))
        alarmManager.cancel(getPendingIntent(context, med.id, med.name, med.hour, med.minute, isSnooze = true))
    }
}
