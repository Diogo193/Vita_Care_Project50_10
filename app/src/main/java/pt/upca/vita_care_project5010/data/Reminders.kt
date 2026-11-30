package pt.upca.vita_care_project5010.data


import android.R
import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import pt.upca.vita_care_project5010.MainActivity
import java.util.Calendar

object Reminders {
    const val CH = "vitacare_meds"

    fun channel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel(CH, "Lembretes de medicação", NotificationManager.IMPORTANCE_HIGH).apply {
                enableLights(true)
                lightColor = Color.RED
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 800, 400, 800, 400, 800)
                setSound(
                    RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM),
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build(),
                )
            }
            ctx.getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    fun next(h: Int, m: Int): Long {
        val c = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, m); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        if (c.timeInMillis <= System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR, 1)
        return c.timeInMillis
    }

    private fun pi(ctx: Context, id: String, name: String, h: Int, m: Int, snooze: Boolean): PendingIntent {
        val i = Intent(ctx, ReminderReceiver::class.java)
            .putExtra("id", id).putExtra("name", name).putExtra("h", h).putExtra("m", m).putExtra("snooze", snooze)
        val code = id.hashCode() + if (snooze) 1 else 0
        return PendingIntent.getBroadcast(ctx, code, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun scheduleRaw(ctx: Context, id: String, name: String, h: Int, m: Int, at: Long, snooze: Boolean = false) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        val p = pi(ctx, id, name, h, m, snooze)
        if ((Build.VERSION.SDK_INT < 31) || am.canScheduleExactAlarms())
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
        else
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, p)
    }

    fun schedule(ctx: Context, med: Med) = scheduleRaw(ctx, med.id, med.name, med.hour, med.minute, next(med.hour, med.minute))

    fun snooze(ctx: Context, med: Med) =
        scheduleRaw(ctx, med.id, med.name, med.hour, med.minute, System.currentTimeMillis() + (10 * 60 * 1000), snooze = true)

    fun cancel(ctx: Context, med: Med) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        am.cancel(pi(ctx, med.id, med.name, med.hour, med.minute, snooze = false))
        am.cancel(pi(ctx, med.id, med.name, med.hour, med.minute, snooze = true))
    }

    fun rescheduleAll(ctx: Context, meds: List<Med>, on: Boolean) =
        meds.forEach { if (on) schedule(ctx, it) else cancel(ctx, it) }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val id = intent.getStringExtra("id") ?: return
        val name = intent.getStringExtra("name") ?: ""
        val h = intent.getIntExtra("h", 8)
        val m = intent.getIntExtra("m", 0)
        val snooze = intent.getBooleanExtra("snooze", false)
        Reminders.channel(ctx)
        val open = Intent(ctx, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra("medId", id)
        val tap = PendingIntent.getActivity(ctx, id.hashCode(), open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(ctx, Reminders.CH)
            .setSmallIcon(R.drawable.ic_popup_reminder)
            .setContentTitle("É hora de tomar")
            .setContentText(name)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setContentIntent(tap)
            .build()
        ctx.getSystemService(NotificationManager::class.java).notify(id.hashCode(), n)
        if (!snooze) Reminders.scheduleRaw(ctx, id, name, h, m, Reminders.next(h, m))
    }
}