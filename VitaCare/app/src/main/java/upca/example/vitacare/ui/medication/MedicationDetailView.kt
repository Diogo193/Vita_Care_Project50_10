package upca.example.vitacare.ui.medication

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.selection.toggleable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import upca.example.vitacare.models.Medicamento
import upca.example.vitacare.ui.components.EmptyState
import upca.example.vitacare.ui.components.InfoBanner
import upca.example.vitacare.ui.components.LoadingState
import upca.example.vitacare.ui.components.SpeakButton
import upca.example.vitacare.ui.components.Tone
import upca.example.vitacare.ui.components.staggeredEntrance

@Composable
fun MedicationDetailView(
    navController: NavController,
    medId: String,
    modifier: Modifier = Modifier
) {
    val viewModel: MedicationDetailViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    var showDelete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(medId) { viewModel.fetchMedicamento(medId) }

    val med = uiState.medicamento
    when {
        med == null && uiState.isLoading -> LoadingState(modifier = modifier)
        med == null -> EmptyState(
            emoji = "🔍",
            title = "Remédio não encontrado",
            text = "Pode ter sido removido da lista.",
            modifier = modifier
        )
        else -> Content(
            med = med,
            isDuplicate = uiState.isDuplicate,
            onSuspender = viewModel::setSuspenderCirurgia,
            onLembrete = viewModel::setLembrete,
            onDelete = { showDelete = true },
            modifier = modifier
        )
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Remover este remédio?") },
            text = { Text("Vai sair da sua lista. Pode voltar a adicioná-lo quando quiser.", style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = {
                    showDelete = false
                    viewModel.deleteMedicamento { navController.popBackStack() }
                }) { Text("Remover", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleMedium) }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Cancelar", style = MaterialTheme.typography.titleMedium) }
            }
        )
    }
}

@Composable
private fun Content(
    med: Medicamento,
    isDuplicate: Boolean,
    onSuspender: (Boolean) -> Unit,
    onLembrete: (Boolean) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val fala = "${med.nome}. Serve para: ${med.paraQueServe ?: "informação não disponível"}. " +
        "Como tomar: ${med.comoTomar ?: "siga a indicação do seu médico"}. ${med.horario.orEmpty()}."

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
            colors = CardDefaults.cardColors(containerColor = colors.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "💊 ${med.nome.orEmpty()}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onPrimaryContainer
                )
                val sub = listOfNotNull(med.principioAtivo, med.dosagem, med.forma).filter { it.isNotBlank() }
                if (sub.isNotEmpty()) {
                    Text(
                        text = sub.joinToString(" · "),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                }
            }
        }

        SpeakButton(text = fala, label = "Ouvir a explicação", modifier = Modifier.staggeredEntrance(1))

        AnimatedVisibility(visible = isDuplicate) {
            InfoBanner(
                emoji = "⚠️",
                title = "Substância repetida",
                text = "Tem outro remédio com ${med.principioAtivo}. Tomar os dois pode dar dose a mais. Pergunte ao médico ou ao farmacêutico.",
                tone = Tone.Danger
            )
        }

        DetailSection("🩺", "Para que serve?", med.paraQueServe ?: "Sem informação. Pergunte ao seu médico.", Modifier.staggeredEntrance(2))
        DetailSection(
            "🥛", "Como deve tomar?",
            (med.comoTomar ?: "Siga a indicação do seu médico.") +
                if (!med.horario.isNullOrBlank()) "\n\n⏰ ${med.horario}" else "",
            Modifier.staggeredEntrance(3)
        )

        // Alarme (só faz sentido se o remédio tem horas)
        if (!med.horas.isNullOrEmpty()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .staggeredEntrance(4),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = if (med.lembrete) colors.secondaryContainer else colors.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .toggleable(value = med.lembrete, role = Role.Switch, onValueChange = onLembrete)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("🔔 Alarme à hora de tomar", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "O telemóvel toca e pergunta se já tomou. Pode adiar 10 minutos.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Switch(checked = med.lembrete, onCheckedChange = null)
                }
            }
        }

        // RF20
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .staggeredEntrance(4),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = if (med.suspenderCirurgia) colors.tertiaryContainer else colors.surface
            )
        ) {
            Row(
                modifier = Modifier
                    .toggleable(
                        value = med.suspenderCirurgia,
                        role = Role.Switch,
                        onValueChange = onSuspender
                    )
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("🛑 Suspender antes da cirurgia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "Ligue só se a equipa de saúde lhe disse para parar este remédio.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Switch(checked = med.suspenderCirurgia, onCheckedChange = null)
            }
        }

        OutlinedButton(
            onClick = onDelete,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error)
        ) {
            Icon(Icons.Default.Delete, contentDescription = null)
            Text("  Remover da lista", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun DetailSection(emoji: String, title: String, text: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("$emoji  $title", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary)
            Text(text, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
