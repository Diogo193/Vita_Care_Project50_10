package upca.example.vitacare.reminders

import android.app.PendingIntent
import android.content.Intent
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import upca.example.vitacare.R
import upca.example.vitacare.settings.AppSettings
import upca.example.vitacare.ui.components.pulse
import upca.example.vitacare.ui.theme.BrandNavy
import upca.example.vitacare.ui.theme.BrandNavyDeep
import upca.example.vitacare.ui.theme.BrandTeal
import upca.example.vitacare.ui.theme.VitaCareTheme

/**
 * Ecrã de alarme (ecrã inteiro, por cima do bloqueio): mostra o remédio e dois botões enormes,
 * «Já tomei» e «Adiar». O som e a vibração vêm da notificação; se as notificações estiverem
 * desligadas, este ecrã toca o toque de alarme por si.
 */
class AlarmActivity : ComponentActivity() {

    private var dose by mutableStateOf<Dose?>(null)
    private var ringtone: Ringtone? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppSettings.init(this)
        showOverLockscreen()

        dose = readDose(intent)
        if (dose == null) {
            finish()
            return
        }
        if (!ReminderScheduler.canNotify(this)) startFallbackSound()

        setContent {
            VitaCareTheme(darkTheme = true) {
                val d = dose
                val minutos by AppSettings.snoozeMinutes.collectAsState()
                if (d != null) {
                    AlarmScreen(
                        dose = d,
                        snoozeMinutes = minutos,
                        onTaken = { respond(ReminderScheduler.ACTION_TAKEN) },
                        onSnooze = { respond(ReminderScheduler.ACTION_SNOOZE) }
                    )
                }
            }
        }
    }

    /** O alarme voltou a tocar (repetição) enquanto este ecrã ainda está aberto. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readDose(intent)?.let { dose = it }
    }

    override fun onDestroy() {
        stopSound()
        super.onDestroy()
    }

    private fun readDose(i: Intent?): Dose? {
        val medId = i?.getStringExtra("medId") ?: return null
        val hora = i.getStringExtra("hora") ?: return null
        return Dose(medId, i.getStringExtra("nome").orEmpty(), i.getStringExtra("dosagem").orEmpty(), hora)
    }

    /** Envia «Já tomei» / «Adiar» ao mesmo recetor dos botões da notificação e fecha o ecrã. */
    private fun respond(action: String) {
        val d = dose
        if (d != null) {
            try {
                ReminderScheduler.doseIntent(this, action, d).send()
            } catch (_: PendingIntent.CanceledException) {
            }
        }
        stopSound()
        finish()
    }

    private fun showOverLockscreen() {
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun startFallbackSound() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ringtone = RingtoneManager.getRingtone(this, uri)?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                if (Build.VERSION.SDK_INT >= 28) isLooping = true
                play()
            }
        } catch (_: Throwable) {
        }
    }

    private fun stopSound() {
        try {
            ringtone?.stop()
        } catch (_: Throwable) {
        }
        ringtone = null
    }
}

@Composable
private fun AlarmScreen(dose: Dose, snoozeMinutes: Int, onTaken: () -> Unit, onSnooze: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BrandNavyDeep, BrandNavy, BrandTeal)))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(150.dp)
                    .background(Color.White.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.outline_medication_24),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(88.dp)
                        .pulse()
                )
            }

            Spacer(Modifier.height(28.dp))
            Text(
                "Hora do remédio",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                dose.nome.ifBlank { "Tome o seu remédio" },
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            if (dose.dosagem.isNotBlank()) {
                Text(
                    dose.dosagem,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "⏰ ${dose.hora}",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )

            Spacer(Modifier.height(40.dp))
            Button(
                onClick = onTaken,
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2FA866), contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 96.dp)
            ) {
                Text("✔  JÁ TOMEI", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onSnooze,
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp)
            ) {
                Text("⏰  Adiar $snoozeMinutes minutos", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Se não carregar em «Já tomei», o alarme volta a tocar daqui a $snoozeMinutes minutos.",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center
            )
        }
    }
}
