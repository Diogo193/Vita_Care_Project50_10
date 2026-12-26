package pt.upca.vita_care_project5010.ui.screens.medication.add

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.upca.vita_care_project5010.formatTime
import pt.upca.vita_care_project5010.ui.components.AppCard
import pt.upca.vita_care_project5010.ui.components.BottomActions
import pt.upca.vita_care_project5010.ui.components.StepHeader
import pt.upca.vita_care_project5010.ui.navigation.Screen

@Composable
fun AddNameView(
    modifier: Modifier = Modifier,
    medicationId: String = "",
    navController: NavController = rememberNavController(),
    viewModel: AddNameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            // Sai do fluxo de adicionar, para o "voltar" não gravar outra vez
            navController.navigate(Screen.Meds.route) {
                popUpTo(Screen.Home.route)
            }
        }
    }

    LaunchedEffect(medicationId) {
        if (medicationId.isNotBlank()) {
            viewModel.initMedication(medicationId, "")
        }
    }

    BackHandler(enabled = uiState.step == 3) { viewModel.goToStep(2) }

    val duplicate = uiState.duplicateIngredientFound
    if (duplicate != null && !uiState.isSaved) {
        AlertViewContent(
            modifier = modifier,
            uiState = AlertViewState(medName = uiState.name, duplicateIngredient = duplicate),
            onUnderstandClick = { viewModel.saveUserMed(confirmed = true) },
            onCancelClick = {
                navController.navigate(Screen.Meds.route) {
                    popUpTo(Screen.Home.route)
                }
            }
        )
        return
    }

    AddNameViewContent(
        modifier = modifier,
        uiState = uiState,
        onFrequencyChange = { viewModel.selectFrequency(it) },
        onDoseChange = { viewModel.updateDose(it) },
        onTimeChange = { i, h, m -> viewModel.updateTime(i, h, m) },
        onAddTime = { viewModel.addTime() },
        onRemoveTime = { viewModel.removeTime(it) },
        onToggleDay = { viewModel.toggleDay(it) },
        onBack = { if (uiState.step == 3) viewModel.goToStep(2) else navController.popBackStack() },
        onContinue = { viewModel.goToStep(3) },
        onSave = { viewModel.saveUserMed() }
    )
}

@Composable
fun AddNameViewContent(
    modifier: Modifier = Modifier,
    uiState: AddNameViewState = AddNameViewState(),
    onFrequencyChange: (Frequency) -> Unit = {},
    onDoseChange: (String) -> Unit = {},
    onTimeChange: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onAddTime: () -> Unit = {},
    onRemoveTime: (Int) -> Unit = {},
    onToggleDay: (Int) -> Unit = {},
    onBack: () -> Unit = {},
    onContinue: () -> Unit = {},
    onSave: () -> Unit = {}
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.step == 2) {
                ScheduleStep(
                    uiState, onFrequencyChange, onDoseChange, onTimeChange,
                    onAddTime, onRemoveTime, onToggleDay
                )
            } else {
                ConfirmStep(uiState)
            }
        }
        BottomActions {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).heightIn(min = 56.dp)) {
                Text("Voltar")
            }
            Button(
                onClick = if (uiState.step == 2) onContinue else onSave,
                enabled = uiState.name.isNotBlank() && !uiState.isSaving &&
                    uiState.quantityPerDose.isNotBlank() &&
                    (uiState.step == 2 || uiState.times.any { it !in uiState.existingTimes }),
                modifier = Modifier.weight(1.5f).heightIn(min = 56.dp)
            ) {
                Text(if (uiState.step == 2) "Continuar" else "Guardar remédio")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScheduleStep(
    uiState: AddNameViewState,
    onFrequencyChange: (Frequency) -> Unit,
    onDoseChange: (String) -> Unit,
    onTimeChange: (Int, Int, Int) -> Unit,
    onAddTime: () -> Unit,
    onRemoveTime: (Int) -> Unit,
    onToggleDay: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    StepHeader(step = 2, question = "Quando toma este remédio?")
    Text("Escolha o que o médico lhe disse. Depois pode mudar as horas.")

    Frequency.entries.forEach { option ->
        val selected = option == uiState.frequency
        AppCard(
            color = if (selected) colors.primaryContainer else colors.surface,
            onClick = { onFrequencyChange(option) }
        ) {
            Text(
                if (selected) "${option.title} (selecionado)" else option.title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(option.subtitle)
        }
    }

    Text("Horas", style = MaterialTheme.typography.titleLarge)
    uiState.times.forEachIndexed { index, time ->
        AppCard {
            Text(formatTime(time.hour, time.minute), style = MaterialTheme.typography.headlineSmall)
            AdjustRow(
                label = "Hora",
                onLess = { onTimeChange(index, (time.hour + 23) % 24, time.minute) },
                onMore = { onTimeChange(index, (time.hour + 1) % 24, time.minute) }
            )
            AdjustRow(
                label = "Minutos",
                onLess = { onTimeChange(index, time.hour, (time.minute + 45) % 60) },
                onMore = { onTimeChange(index, time.hour, (time.minute + 15) % 60) }
            )
            if (uiState.frequency == Frequency.CUSTOM && uiState.times.size > 1) {
                TextButton(onClick = { onRemoveTime(index) }) {
                    Text("Tirar esta hora", color = colors.error)
                }
            }
        }
    }
    if (uiState.frequency == Frequency.CUSTOM) {
        OutlinedButton(onClick = onAddTime, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text("+  Juntar outra hora")
        }
    }

    OutlinedTextField(
        value = uiState.quantityPerDose,
        onValueChange = onDoseChange,
        label = { Text("Quantidade de cada vez") },
        modifier = Modifier.fillMaxWidth()
    )

    Text("Em que dias?", style = MaterialTheme.typography.titleLarge)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo")
            .forEachIndexed { index, name ->
                val day = index + 1
                FilterChip(
                    selected = day in uiState.daysOfWeek,
                    onClick = { onToggleDay(day) },
                    label = { Text(name) },
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
    }
}

@Composable
private fun AdjustRow(label: String, onLess: () -> Unit, onMore: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, modifier = Modifier.weight(1f))
        OutlinedButton(onClick = onLess, modifier = Modifier.heightIn(min = 48.dp)) { Text("−") }
        OutlinedButton(onClick = onMore, modifier = Modifier.heightIn(min = 48.dp)) { Text("+") }
    }
}

@Composable
private fun ConfirmStep(uiState: AddNameViewState) {
    val days = if (uiState.daysOfWeek.size == 7) {
        "Todos os dias"
    } else {
        val names = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")
        uiState.daysOfWeek.joinToString(", ") { names[it - 1] }
    }
    val times = uiState.times.distinct()
        .sortedBy { it.hour * 60 + it.minute }
        .joinToString(", ") { formatTime(it.hour, it.minute) }

    StepHeader(step = 3, question = "Está tudo certo?")
    AppCard(color = MaterialTheme.colorScheme.primaryContainer) {
        Text(uiState.name, style = MaterialTheme.typography.headlineSmall)
        Text(uiState.quantityPerDose)
        Text("Às $times", style = MaterialTheme.typography.titleMedium)
        Text(days)
    }
    val repeated = uiState.times.distinct().filter { it in uiState.existingTimes }
    if (repeated.isNotEmpty()) {
        val hours = repeated.joinToString(", ") { formatTime(it.hour, it.minute) }
        AppCard(color = MaterialTheme.colorScheme.errorContainer) {
            Text("Já tem este remédio às $hours", style = MaterialTheme.typography.titleMedium)
            Text("Essa hora não é repetida. Para a mudar, apague-a primeiro na lista.")
        }
    }
    AppCard(color = MaterialTheme.colorScheme.tertiaryContainer) {
        Text("Lembrete no telemóvel", style = MaterialTheme.typography.titleMedium)
        Text("Avisa à hora certa. Pode responder «Já tomei» ou «Mais tarde».")
    }
}

@Preview(showBackground = true)
@Composable
fun AddNameViewPreview() {
    AddNameViewContent(uiState = AddNameViewState(name = "Aspirina GR 100 mg"))
}
