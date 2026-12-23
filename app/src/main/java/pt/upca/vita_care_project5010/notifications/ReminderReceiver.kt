package pt.upca.vita_care_project5010.notifications

import android.R
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import pt.upca.vita_care_project5010.MainActivity
import pt.upca.vita_care_project5010.data.local.AppDatabase
import pt.upca.vita_care_project5010.data.model.ReminderStatus

class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_TAKEN = "pt.upca.vita_care_project5010.ACTION_MED_TAKEN"
        const val ACTION_SNOOZE = "pt.upca.vita_care_project5010.ACTION_MED_SNOOZE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val userMedId = intent.getLongExtra("userMedId", 0L)
        val notificationManager = context.getSystemService(NotificationManager::class.java)

        when (intent.action) {
            ACTION_TAKEN -> {
                notificationManager?.cancel(userMedId.hashCode())
                if (userMedId != 0L) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val db = AppDatabase.getInstance(context)
                            val med = db.userMedDao().getById(userMedId)
                            if (med != null) {
                                val updated = med.copy(
                                    reminderStatus = ReminderStatus.TAKEN,
                                    lastTakenAt = System.currentTimeMillis()
                                )
                                db.userMedDao().update(updated)
                                Reminders.cancel(context, updated)
                                Reminders.schedule(context, updated)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
                return
            }

            ACTION_SNOOZE -> {
                notificationManager?.cancel(userMedId.hashCode())
                if (userMedId != 0L) {
                    val pendingResult = goAsync()
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val db = AppDatabase.getInstance(context)
                            val med = db.userMedDao().getById(userMedId)
                            if (med != null) {
                                val postponedUntil = System.currentTimeMillis() + (10 * 60 * 1000)
                                val updated = med.copy(
                                    reminderStatus = ReminderStatus.POSTPONED,
                                    postponedUntilAt = postponedUntil
                                )
                                db.userMedDao().update(updated)
                                Reminders.snooze(context, updated, minutes = 10)
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                        } finally {
                            pendingResult.finish()
                        }
                    }
                }
                return
            }
        }

        val name = intent.getStringExtra("name") ?: "Medicamento"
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

        val takenIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_TAKEN
            putExtra("userMedId", userMedId)
        }
        val takenPendingIntent = PendingIntent.getBroadcast(
            context,
            (userMedId.hashCode() * 31) + 2,
            takenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_SNOOZE
            putExtra("userMedId", userMedId)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context,
            (userMedId.hashCode() * 31) + 3,
            snoozeIntent,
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
            .addAction(0, "Já tomei", takenPendingIntent)
            .addAction(0, "Mais tarde", snoozePendingIntent)
            .build()

        notificationManager?.notify(userMedId.hashCode(), notification)

        if (!isSnooze && userMedId != 0L) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val db = AppDatabase.getInstance(context)
                    val med = db.userMedDao().getById(userMedId)
                    if (med != null) {
                        Reminders.schedule(context, med)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
