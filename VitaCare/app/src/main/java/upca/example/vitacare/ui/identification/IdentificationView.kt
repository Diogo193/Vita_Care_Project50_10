package upca.example.vitacare.ui.identification

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.vitacare.ui.components.AnimatedCheck
import upca.example.vitacare.ui.components.InfoBanner
import upca.example.vitacare.ui.components.SpeakButton
import upca.example.vitacare.ui.components.Tone
import upca.example.vitacare.ui.components.staggeredEntrance
import upca.example.vitacare.ui.theme.VitaCareTheme

private const val FALA = "Porque usamos a pulseira? A pulseira branca tem o seu nome completo e a data de nascimento. " +
    "Antes de qualquer injeção, comprimido ou exame, a equipa lê a sua pulseira. " +
    "Nunca aceite ser tratado só pelo número da cama ou do quarto. Se tiver alergias, a pulseira é vermelha."

private val passos = listOf(
    "Digo o meu nome completo à chegada.",
    "Digo o dia, o mês e o ano em que nasci.",
    "Se a pulseira estiver estragada ou molhada, peço uma nova."
)

@Composable
fun IdentificationView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    val feitos = remember { mutableStateListOf(false, false, false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(0),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("A minha identificação", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(
                    "Serve para o tratamento certo chegar à pessoa certa.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        SpeakButton(text = FALA, label = "Ouvir a explicação", modifier = Modifier.staggeredEntrance(1))

        Text("As pulseiras", style = MaterialTheme.typography.titleLarge, modifier = Modifier.staggeredEntrance(2))
        // As pulseiras são objetos reais: cores fixas nos dois temas.
        Wristband("NOME COMPLETO · DD/MM/AAAA", "Pulseira branca: nome e data de nascimento.", Color.White, Color.Black,
            Modifier.staggeredEntrance(2))
        Wristband("⚠ ALERGIA", "Pulseira vermelha: alergia grave (ex.: penicilina, látex).", Color(0xFFD32F2F), Color.White,
            Modifier.staggeredEntrance(3))

        InfoBanner(
            emoji = "🗣️",
            title = "Nunca seja «o senhor da cama 4»",
            text = "Peça sempre para ser tratado pelo seu nome.",
            tone = Tone.Warning,
            modifier = Modifier.staggeredEntrance(4)
        )

        Text("O que confirmo sempre", style = MaterialTheme.typography.titleLarge, modifier = Modifier.staggeredEntrance(5))
        passos.forEachIndexed { i, texto ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = if (feitos[i]) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .toggleable(value = feitos[i], role = Role.Checkbox, onValueChange = { feitos[i] = it })
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AnimatedCheck(checked = feitos[i])
                    Text(texto, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                }
            }
        }
        if (feitos.all { it }) {
            InfoBanner("✅", "Está preparado!", "Já sabe o que dizer quando lhe perguntarem quem é.", tone = Tone.Success)
        }
    }
}

@Composable
private fun Wristband(label: String, legenda: String, color: Color, onColor: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            color = color,
            shape = RoundedCornerShape(50),
            border = BorderStroke(2.dp, Color(0xFF9E9E9E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                label,
                color = onColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 20.dp)
            )
        }
        Text(legenda, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true)
@Composable
fun IdentificationViewPreview() {
    VitaCareTheme { IdentificationView() }
}
