package pt.upca.vita_care_project5010.ui.screens.medication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.upca.vita_care_project5010.R
import pt.upca.vita_care_project5010.formatTime
import pt.upca.vita_care_project5010.ui.navigation.Screen
import pt.upca.vita_care_project5010.ui.theme.Vita_Care_Project5010Theme

@Composable
fun MedsView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    viewModel: MedsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    MedsViewContent(
        modifier = modifier,
        uiState = uiState,
        navController = navController,
        onMarkTaken = { viewModel.markTaken(it) },
        onEditMed = { id, qty, hour, minute, days ->
            viewModel.updateUserMed(id, qty, hour, minute, days)
        },
        onRemoveMed = { viewModel.removeMed(it) }
    )
    LaunchedEffect(Unit) {
        viewModel.fetchMeds()
    }
}

@Composable
fun MedsViewContent(
    modifier: Modifier = Modifier,
    uiState: MedsViewState = MedsViewState(),
    navController: NavController = rememberNavController(),
    onMarkTaken: (Long) -> Unit = {},
    onEditMed: (Long, String, Int, Int, List<Int>) -> Unit = { _, _, _, _, _ -> },
    onRemoveMed: (Long) -> Unit = {}
) {
    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var idToRemove by rememberSaveable { mutableStateOf<Long?>(null) }
    var medToEdit by remember { mutableStateOf<UserMedItem?>(null) }
    // Um cartão por remédio, com todas as suas horas
    val groups = uiState.meds.groupBy { it.medicationId.ifBlank { it.name } }.values.toList()

    Box(modifier = modifier.fillMaxSize()) {
        if (groups.isEmpty()) {
            EmptyMeds(modifier = Modifier.align(Alignment.TopCenter))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                // Espaço em baixo para o botão não tapar o último cartão
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("Os meus remédios (${groups.size})", style = MaterialTheme.typography.titleLarge)
                }
                items(groups) { schedules ->
                    MedViewRow(
                        schedules = schedules,
                        onItemClick = { med ->
                            if (med.medicationId.isNotBlank()) {
                                navController.navigate(Screen.MedDetail.createRoute(med.medicationId))
                            }
                        },
                        onMarkTaken = onMarkTaken,
                        onEdit = { medToEdit = it },
                        onRemove = { idToRemove = it }
                    )
                }
            }
        }

        uiState.error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
            )
        }

        ExtendedFloatingActionButton(
            onClick = { navController.navigate(Screen.Add.route) },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Text("+  Adicionar remédio", style = MaterialTheme.typography.titleMedium)
        }
    }

    idToRemove?.let { id ->
        AlertDialog(
            onDismissRequest = { idToRemove = null },
            title = { Text("Tirar esta toma da lista?") },
            text = { Text("O lembrete desta hora também é apagado.") },
            confirmButton = {
                TextButton(onClick = { onRemoveMed(id); idToRemove = null }) {
                    Text("Sim, tirar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { idToRemove = null }) { Text("Não, manter") }
            }
        )
    }

    medToEdit?.let { item ->
        EditUserMedDialog(
            item = item,
            onDismiss = { medToEdit = null },
            onSave = { qty, hour, minute, days ->
                onEditMed(item.id, qty, hour, minute, days)
                medToEdit = null
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditUserMedDialog(
    item: UserMedItem,
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, List<Int>) -> Unit
) {
    var quantity by remember(item.id) { mutableStateOf(item.quantityPerDose) }
    var hour by remember(item.id) { mutableIntStateOf(item.hour) }
    var minute by remember(item.id) { mutableIntStateOf(item.minute) }
    var selectedDays by remember(item.id) { mutableStateOf(item.daysOfWeek.ifEmpty { listOf(1, 2, 3, 4, 5, 6, 7) }) }
    val dayLabels = listOf("Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar ${item.name}", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Hora: ${formatTime(hour, minute)}", style = MaterialTheme.typography.headlineSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Hora", modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { hour = (hour + 23) % 24 }, modifier = Modifier.heightIn(min = 48.dp)) { Text("−") }
                    OutlinedButton(onClick = { hour = (hour + 1) % 24 }, modifier = Modifier.heightIn(min = 48.dp)) { Text("+") }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Minutos", modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { minute = (minute + 45) % 60 }, modifier = Modifier.heightIn(min = 48.dp)) { Text("−") }
                    OutlinedButton(onClick = { minute = (minute + 15) % 60 }, modifier = Modifier.heightIn(min = 48.dp)) { Text("+") }
                }
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantidade por toma") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Dias da semana", style = MaterialTheme.typography.titleMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    dayLabels.forEachIndexed { index, label ->
                        val day = index + 1
                        FilterChip(
                            selected = day in selectedDays,
                            onClick = {
                                selectedDays = if (day in selectedDays) {
                                    if (selectedDays.size > 1) selectedDays - day else selectedDays
                                } else {
                                    (selectedDays + day).sorted()
                                }
                            },
                            label = { Text(label) },
                            modifier = Modifier.heightIn(min = 48.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(quantity, hour, minute, selectedDays) },
                enabled = quantity.isNotBlank(),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun EmptyMeds(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(96.dp).background(colors.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painterResource(R.drawable.ic_med),
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Ainda não tem remédios",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )
        Text(
            "Toque no botão verde para adicionar o primeiro.",
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MedsViewPreview() {
    Vita_Care_Project5010Theme {
        MedsViewContent(
            uiState = MedsViewState(
                meds = listOf(
                    UserMedItem(id = 1, medicationId = "a", name = "Aspirina GR 100 mg", hour = 8),
                    UserMedItem(id = 2, medicationId = "a", name = "Aspirina GR 100 mg", hour = 20)
                )
            )
        )
    }
}
