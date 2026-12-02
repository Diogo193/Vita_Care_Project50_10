package upca.example.vitacare.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Depois de reiniciar o telemóvel (ou mudar a hora) os alarmes perdem-se: volta a agendá-los. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.rescheduleFromStore(context)
    }
}
