package upca.example.vitacare.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.Row
import upca.example.vitacare.R
import upca.example.vitacare.Speaker

/** O [Speaker] é criado uma vez na MainActivity e fica disponível em todos os ecrãs. */
val LocalSpeaker = staticCompositionLocalOf<Speaker?> { null }

@Composable
private fun rememberSpokenText(): State<String?> {
    val speaker = LocalSpeaker.current
    return if (speaker != null) speaker.nowSpeaking.collectAsState() else remember { mutableStateOf<String?>(null) }
}

/** Botão grande "Ouvir": muda para "A ler… toque para parar" e o ícone pulsa enquanto fala. */
@Composable
fun SpeakButton(
    text: String,
    modifier: Modifier = Modifier,
    label: String = "Ouvir em voz alta",
    containerColor: Color = MaterialTheme.colorScheme.secondary,
    contentColor: Color = MaterialTheme.colorScheme.onSecondary
) {
    val speaker = LocalSpeaker.current
    val spoken by rememberSpokenText()
    val active = spoken == text
    val voiceMissing = speaker?.voiceMissing?.collectAsState()?.value ?: false

    Column(modifier = modifier) {
        Button(
            onClick = { speaker?.toggle(text) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor,
                contentColor = contentColor
            )
        ) {
            Icon(
                painter = painterResource(id = R.drawable.outline_volume_up_24),
                contentDescription = null,
                modifier = Modifier
                    .size(28.dp)
                    .pulse(enabled = active)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Crossfade(targetState = active, label = "speakLabel") { isActive ->
                Text(
                    text = if (isActive) "A ler… toque para parar" else label,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
        if (voiceMissing) {
            Text(
                text = "Sem voz em português neste telemóvel. Instale-a em Definições > Texto para voz.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Ícone de áudio para a barra superior ("ouvir este ecrã"). */
@Composable
fun SpeakIconButton(text: String) {
    val speaker = LocalSpeaker.current
    val spoken by rememberSpokenText()
    val active = spoken == text

    IconButton(onClick = { speaker?.toggle(text) }) {
        Icon(
            painter = painterResource(id = R.drawable.outline_volume_up_24),
            contentDescription = if (active) "Parar leitura" else "Ouvir este ecrã",
            modifier = Modifier
                .size(30.dp)
                .pulse(enabled = active)
        )
    }
}
