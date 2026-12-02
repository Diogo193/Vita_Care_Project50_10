package upca.example.vitacare.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import upca.example.vitacare.TAG
import androidx.core.app.NotificationManagerCompat
import upca.example.vitacare.settings.AppSettings

/**
 * Recebe os alarmes e os botões da notificação.
 *
 *  FIRE   hora da toma: mostra o alarme, agenda a repetição (NAG) e o alarme de amanhã.
 *  NAG    a pessoa ainda não respondeu: toca outra vez e agenda nova repetição.
 *  SNOOZE "Adiar": silencia e volta a tocar daqui a X minutos.
 *  TAKEN  "Já tomei": silencia e pára as repetições.
 */
class DoseReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        try {
            handle(context, intent)
        } catch (t: Throwable) {
            Log.e(TAG, "Erro no alarme", t)
        }
    }

    private fun handle(context: Context, intent: Intent) {
        AppSettings.init(context)
        val dose = Dose(
            medId = intent.getStringExtra("medId") ?: return,
            nome = intent.getStringExtra("nome").orEmpty(),
            dosagem = intent.getStringExtra("dosagem").orEmpty(),
            hora = intent.getStringExtra("hora") ?: return
        )
        val agora = System.currentTimeMillis()
        val adiarMs = AppSettings.snoozeMinutes.value * 60_000L
        val ativa = AppSettings.remindersEnabled.value && ReminderScheduler.isScheduled(context, dose)

        when (intent.action) {
            ReminderScheduler.ACTION_FIRE -> {
                if (!ativa) return
                ReminderScheduler.trigger(context, dose)
                ReminderScheduler.scheduleAt(context, dose, ReminderScheduler.ACTION_NAG, agora + adiarMs)
                ReminderScheduler.scheduleAt(context, dose, ReminderScheduler.ACTION_FIRE, ReminderScheduler.nextTrigger(dose.hora, agora + 1_000))
            }

            ReminderScheduler.ACTION_NAG -> {
                if (!ativa) return
                ReminderScheduler.trigger(context, dose)
                ReminderScheduler.scheduleAt(context, dose, ReminderScheduler.ACTION_NAG, agora + adiarMs)
            }

            ReminderScheduler.ACTION_SNOOZE -> {
                NotificationManagerCompat.from(context).cancel(dose.key.hashCode())
                ReminderScheduler.scheduleAt(context, dose, ReminderScheduler.ACTION_NAG, agora + adiarMs)
            }

            ReminderScheduler.ACTION_TAKEN -> {
                ReminderScheduler.cancel(context, dose, ReminderScheduler.ACTION_NAG)
                NotificationManagerCompat.from(context).cancel(dose.key.hashCode())
            }
        }
    }
}
