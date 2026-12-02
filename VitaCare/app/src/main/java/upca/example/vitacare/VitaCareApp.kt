package upca.example.vitacare

import android.app.Application
import android.util.Log
import upca.example.vitacare.reminders.MedicationSync
import upca.example.vitacare.settings.AppSettings

class VitaCareApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppSettings.init(this)
        try {
            MedicationSync.start(this)
        } catch (t: Throwable) {
            Log.e(TAG, "Alarmes indisponíveis", t)
        }
    }
}
