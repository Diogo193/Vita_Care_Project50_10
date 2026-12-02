package upca.example.vitacare.ui.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import upca.example.vitacare.reminders.MedicationSync
import upca.example.vitacare.reminders.ReminderScheduler
import upca.example.vitacare.settings.AppSettings
import upca.example.vitacare.settings.ThemeMode
import upca.example.vitacare.ui.components.InfoBanner
import upca.example.vitacare.ui.components.LocalSpeaker
import upca.example.vitacare.ui.components.Tone
import upca.example.vitacare.ui.components.staggeredEntrance

private val fontOptions = listOf(1.0f to "Normal", 1.15f to "Grande", 1.3f to "Muito grande", 1.5f to "Enorme")
private val voiceOptions = listOf(0.7f to "Lenta", 0.9f to "Normal", 1.15f to "Rápida")
private val snoozeOptions = listOf(5, 10, 15, 30)

@Composable
fun SettingsView(
    navController: NavController,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val speaker = LocalSpeaker.current

    val fontScale by AppSettings.fontScale.collectAsState()
    val theme by AppSettings.theme.collectAsState()
    val speechRate by AppSettings.speechRate.collectAsState()
    val remindersOn by AppSettings.remindersEnabled.collectAsState()
    val snooze by AppSettings.snoozeMinutes.collectAsState()
    val user = Firebase.auth.currentUser

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ---------------------------------------------------- Letra
        SettingsCard("🔠", "Tamanho da letra", Modifier.staggeredEntrance(0)) {
            ChoiceRow(
                options = fontOptions.map { it.second },
                selected = fontOptions.indexOfFirst { it.first == fontScale }.coerceAtLeast(0),
                onSelect = { AppSettings.setFontScale(fontOptions[it].first) }
            )
            Text(
                "Exemplo: tome 1 comprimido às 08:00, com um copo de água.",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // ---------------------------------------------------- Aspeto
        SettingsCard("🎨", "Aspeto", Modifier.staggeredEntrance(1)) {
            ChoiceRow(
                options = listOf("Automático", "Claro", "Escuro"),
                selected = theme.ordinal,
                onSelect = { AppSettings.setTheme(ThemeMode.entries[it]) }
            )
            Text(
                "«Automático» segue a definição do telemóvel.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---------------------------------------------------- Voz
        SettingsCard("🔊", "Leitura em voz alta", Modifier.staggeredEntrance(2)) {
            ChoiceRow(
                options = voiceOptions.map { it.second },
                selected = voiceOptions.indexOfFirst { it.first == speechRate }.coerceAtLeast(0),
                onSelect = { AppSettings.setSpeechRate(voiceOptions[it].first) }
            )
            OutlinedButton(
                onClick = { speaker?.speak("Olá! Assim é que eu leio os textos da aplicação.") },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) { Text("Ouvir um exemplo", style = MaterialTheme.typography.titleMedium) }
        }

        // ---------------------------------------------------- Alarmes
        SettingsCard("🔔", "Alarmes dos remédios", Modifier.staggeredEntrance(3)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(value = remindersOn, role = Role.Switch) {
                        AppSettings.setRemindersEnabled(it)
                        MedicationSync.resync(context)
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Tocar à hora de tomar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Desligue para não receber nenhum alarme.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = remindersOn, onCheckedChange = null)
            }

            Text("Adiar por quantos minutos?", style = MaterialTheme.typography.titleMedium)
            ChoiceRow(
                options = snoozeOptions.map { "$it min" },
                selected = snoozeOptions.indexOf(snooze).coerceAtLeast(0),
                onSelect = { AppSettings.setSnoozeMinutes(snoozeOptions[it]) }
            )
            Text(
                "Se não carregar em «Já tomei», o alarme volta a tocar passado este tempo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!ReminderScheduler.canNotify(context)) {
                InfoBanner(
                    emoji = "🔕",
                    title = "As notificações estão desligadas",
                    text = "Sem elas os alarmes não tocam.",
                    tone = Tone.Warning
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { ReminderScheduler.showTest(context) },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                ) { Text("Testar alarme", style = MaterialTheme.typography.titleMedium) }
                OutlinedButton(
                    onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        )
                    },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                ) { Text("Notificações", style = MaterialTheme.typography.titleMedium) }
            }
        }

        // ---------------------------------------------------- Idioma
        SettingsCard("🌍", "Idioma", Modifier.staggeredEntrance(4)) {
            Text("Português (Portugal)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(
                "A aplicação está só em português por agora. Outros idiomas serão acrescentados mais tarde.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ---------------------------------------------------- Conta
        SettingsCard("👤", "A minha conta", Modifier.staggeredEntrance(5)) {
            Text(
                user?.email?.takeIf { it.isNotBlank() } ?: "Entrou sem conta (convidado)",
                style = MaterialTheme.typography.titleMedium
            )
            if (user?.isAnonymous == true) {
                Text(
                    "Se terminar a sessão, perde os remédios e a lista. Crie uma conta no ecrã de entrada para os guardar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedButton(
                onClick = onLogout,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
            ) { Text("Terminar sessão", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error) }
        }

        Text(
            "Vita Care 1.0 · ULS Barcelos/Esposende\nOs seus dados ficam guardados na sua conta, de forma privada.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun SettingsCard(emoji: String, title: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("$emoji  $title", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            content()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChoiceRow(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEachIndexed { i, label ->
            FilterChip(
                selected = i == selected,
                onClick = { onSelect(i) },
                label = { Text(label, style = MaterialTheme.typography.titleMedium) },
                modifier = Modifier.heightIn(min = 52.dp)
            )
        }
    }
}
