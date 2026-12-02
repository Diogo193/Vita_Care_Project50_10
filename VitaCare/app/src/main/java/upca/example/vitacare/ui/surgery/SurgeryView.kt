package upca.example.vitacare.ui.surgery

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.vitacare.countdownText
import upca.example.vitacare.daysFromToday
import upca.example.vitacare.models.CirurgiaItem
import upca.example.vitacare.toDisplayDate
import upca.example.vitacare.toUtcPickerMillis
import upca.example.vitacare.ui.components.AnimatedCheck
import upca.example.vitacare.ui.components.InfoBanner
import upca.example.vitacare.ui.components.LoadingState
import upca.example.vitacare.ui.components.ProgressRing
import upca.example.vitacare.ui.components.SpeakButton
import upca.example.vitacare.ui.components.Tone
import upca.example.vitacare.ui.components.staggeredEntrance
import upca.example.vitacare.ui.theme.VitaCareTheme
import upca.example.vitacare.utcMillisToLocalDate
import java.util.Date

private val fases = listOf("Antes" to "Antes", "No Dia" to "No dia", "Depois" to "Depois")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurgeryView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    val viewModel: SurgeryViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.fetchSurgery() }

    val daFase = uiState.items.filter { it.fase == uiState.selectedFase }
    val feitasNaFase = daFase.count { it.id in uiState.concluidas }
    val totalFeitas = uiState.items.count { it.id in uiState.concluidas }
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // ---- Data da cirurgia (RF17)
        item(key = "data") {
            val date = uiState.dataCirurgia
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = colors.tertiaryContainer)
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("A minha cirurgia", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.tertiary)
                    if (date != null) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            ProgressRing(
                                progress = if (uiState.items.isEmpty()) 0f else totalFeitas.toFloat() / uiState.items.size,
                                color = colors.tertiary,
                                trackColor = colors.onTertiaryContainer.copy(alpha = 0.15f)
                            ) {
                                Text("$totalFeitas/${uiState.items.size}", style = MaterialTheme.typography.titleMedium, color = colors.onTertiaryContainer)
                            }
                            Column {
                                Text(date.toDisplayDate(), style = MaterialTheme.typography.titleLarge, color = colors.onTertiaryContainer)
                                Text(countdownText(date.daysFromToday()), style = MaterialTheme.typography.headlineMedium, color = colors.tertiary)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Mudar data") }
                            TextButton(onClick = { viewModel.setSurgeryDate(null) }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Remover") }
                        }
                    } else {
                        Text("Ainda não registou a data.", style = MaterialTheme.typography.bodyLarge, color = colors.onTertiaryContainer)
                        Button(
                            onClick = { showDatePicker = true },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = colors.tertiary, contentColor = colors.onTertiary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                        ) { Text("Registar data da cirurgia", style = MaterialTheme.typography.titleMedium) }
                    }
                }
            }
        }

        item(key = "aviso") {
            InfoBanner(
                emoji = "ℹ️",
                title = "Confirme sempre com a equipa",
                text = "Este guia é geral. A hora do jejum e os remédios a parar são os que a sua equipa lhe indicou.",
                tone = Tone.Info
            )
        }

        item(key = "ouvir") {
            SpeakButton(
                text = "Fase ${fases.first { it.first == uiState.selectedFase }.second}. " +
                    daFase.joinToString(". ") { "${it.titulo}. ${it.detalhe}" },
                label = "Ouvir esta fase"
            )
        }

        // ---- Seletor de fase
        item(key = "fases") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                fases.forEach { (key, label) ->
                    val itensDaFase = uiState.items.filter { it.fase == key }
                    val feitas = itensDaFase.count { it.id in uiState.concluidas }
                    PhaseTab(
                        label = label,
                        count = "$feitas/${itensDaFase.size}",
                        selected = uiState.selectedFase == key,
                        onClick = { viewModel.setFase(key) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item(key = "progresso") {
            val target = if (daFase.isEmpty()) 0f else feitasNaFase.toFloat() / daFase.size
            val animado by animateFloatAsState(target, tween(600, easing = FastOutSlowInEasing), label = "faseProgress")
            LinearProgressIndicator(
                progress = { animado },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 10.dp),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }

        if (uiState.isLoading && uiState.items.isEmpty()) {
            item(key = "loading") { LoadingState() }
        }

        items(daFase, key = { it.id ?: it.titulo.orEmpty() }) { item ->
            ChecklistRow(
                item = item,
                done = item.id in uiState.concluidas,
                onToggle = { item.id?.let(viewModel::toggleItem) },
                modifier = Modifier.animateItem()
            )
        }

        item(key = "completo") {
            AnimatedVisibility(
                visible = daFase.isNotEmpty() && feitasNaFase == daFase.size,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                InfoBanner("🎉", "Tudo pronto nesta fase!", "Muito bem. Pode passar à fase seguinte.", tone = Tone.Success)
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = (uiState.dataCirurgia ?: Date()).toUtcPickerMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { viewModel.setSurgeryDate(utcMillisToLocalDate(it)) }
                    showDatePicker = false
                }) { Text("Guardar", style = MaterialTheme.typography.titleMedium) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar", style = MaterialTheme.typography.titleMedium) }
            }
        ) { DatePicker(state = pickerState) }
    }
}

@Composable
private fun PhaseTab(label: String, count: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val container by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface,
        tween(250), label = "tabBg"
    )
    val content by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurface,
        tween(250), label = "tabFg"
    )
    Surface(
        modifier = modifier
            .heightIn(min = 64.dp)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        color = container,
        contentColor = content,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.padding(8.dp)) {
            Text(label, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(count, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun ChecklistRow(item: CirurgiaItem, done: Boolean, onToggle: () -> Unit, modifier: Modifier = Modifier) {
    val container by animateColorAsState(
        if (done) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        tween(250), label = "rowBg"
    )
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .toggleable(value = done, role = Role.Checkbox, onValueChange = { onToggle() })
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AnimatedCheck(checked = done)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    item.titulo.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(item.detalhe.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SurgeryViewPreview() {
    VitaCareTheme { SurgeryView() }
}
