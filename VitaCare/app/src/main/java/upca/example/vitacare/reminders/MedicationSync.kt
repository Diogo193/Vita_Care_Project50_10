package upca.example.vitacare.reminders

import android.content.Context
import android.util.Log
import upca.example.vitacare.TAG
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.ListenerRegistration
import upca.example.vitacare.data.Refs
import upca.example.vitacare.models.Medicamento

/**
 * Mantém os alarmes iguais à lista de remédios do Firestore: cada vez que a lista muda
 * (adicionar, apagar, editar horas) os alarmes são atualizados. Também reage a entrar/sair da conta.
 */
object MedicationSync {

    private var registration: ListenerRegistration? = null
    private var lastMeds: List<Medicamento> = emptyList()
    private var started = false

    fun start(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext
        Firebase.auth.addAuthStateListener { auth ->
            registration?.remove()
            registration = null
            val uid = auth.currentUser?.uid
            if (uid == null) {
                lastMeds = emptyList()
                try {
                    ReminderScheduler.sync(app, emptyList()) // sem sessão não há alarmes
                } catch (t: Throwable) {
                    Log.e(TAG, "Erro a limpar alarmes", t)
                }
            } else {
                registration = Refs.medicamentos(uid).addSnapshotListener { value, e ->
                    if (e != null || value == null) return@addSnapshotListener
                    lastMeds = value.documents.mapNotNull { doc ->
                        doc.toObject(Medicamento::class.java)?.apply { id = doc.id }
                    }
                    try {
                        ReminderScheduler.sync(app, lastMeds)
                    } catch (t: Throwable) {
                        Log.e(TAG, "Erro a agendar alarmes", t)
                    }
                }
            }
        }
    }

    /** Usado quando se liga/desliga "Alarmes" nas Definições. */
    fun resync(context: Context) {
        try {
            ReminderScheduler.sync(context.applicationContext, lastMeds)
        } catch (t: Throwable) {
            Log.e(TAG, "Erro a atualizar alarmes", t)
        }
    }
}
