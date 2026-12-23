package pt.upca.vita_care_project5010.ui.screens.medication.add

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.upca.vita_care_project5010.formatTime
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
            if (uiState.duplicateIngredientFound != null) {
                navController.navigate(
                    Screen.Alert.createRoute(uiState.name, uiState.duplicateIngredientFound!!)
                )
            } else {
                navController.navigate(Screen.Meds.route) {
                    popUpTo(Screen.Meds.route) { inclusive = true }
                }
            }
        }
    }

    LaunchedEffect(medicationId) {
        if (medicationId.isNotBlank()) {
            viewModel.initMedication(medicationId, "")
        }
    }

    AddNameViewContent(
        modifier = modifier,
        uiState = uiState,
        onDoseChange = { viewModel.updateDose(it) },
        onTimeChange = { h, m -> viewModel.updateTime(h, m) },
        onToggleDay = { viewModel.toggleDay(it) },
        onSave = { viewModel.saveUserMed() }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddNameViewContent(
    modifier: Modifier = Modifier,
    uiState: AddNameViewState = AddNameViewState(),
    onDoseChange: (String) -> Unit = {},
    onTimeChange: (Int, Int) -> Unit = { _, _ -> },
    onToggleDay: (Int) -> Unit = {},
    onSave: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Configurar Horário e Dose",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        if (uiState.name.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Medicamento Selecionado:", fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(text = uiState.name, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
        }

        OutlinedTextField(
            value = uiState.quantityPerDose,
            onValueChange = onDoseChange,
            label = { Text("Quantidade por toma (ex.: 1 comprimido, 2 gotas)") },
            modifier = Modifier.fillMaxWidth()
        )

        // Escolha da Hora e Minutos (Simples para Persona D. Maria)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Horário da Toma", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = formatTime(uiState.hour, uiState.minute),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Text(text = "Ajustar Hora:", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val newH = if (uiState.hour > 0) uiState.hour - 1 else 23
                            onTimeChange(newH, uiState.minute)
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("- 1 Hora", fontSize = 16.sp) }

                    Button(
                        onClick = {
                            val newH = (uiState.hour + 1) % 24
                            onTimeChange(newH, uiState.minute)
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("+ 1 Hora", fontSize = 16.sp) }
                }

                Text(text = "Ajustar Minutos:", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            val newM = (uiState.minute + 15) % 60
                            onTimeChange(uiState.hour, newM)
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("+15 min", fontSize = 16.sp) }

                    OutlinedButton(
                        onClick = {
                            val newM = (uiState.minute + 30) % 60
                            onTimeChange(uiState.hour, newM)
                        },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) { Text("+30 min", fontSize = 16.sp) }
                }
            }
        }

        // Dias da Semana (RF11)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Dias da Semana Programados", fontSize = 18.sp, fontWeight = FontWeight.Bold)

                val dayLabels = listOf(
                    1 to "Segunda", 2 to "Terça", 3 to "Quarta",
                    4 to "Quinta", 5 to "Sexta", 6 to "Sábado", 7 to "Domingo"
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    dayLabels.forEach { (dayNum, dayName) ->
                        val selected = uiState.daysOfWeek.contains(dayNum)
                        FilterChip(
                            selected = selected,
                            onClick = { onToggleDay(dayNum) },
                            label = { Text(dayName, fontSize = 14.sp) },
                            modifier = Modifier.heightIn(min = 44.dp)
                        )
                    }
                }
            }
        }

        Button(
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        ) {
            Text("Guardar Medicamento ✓", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddNameViewPreview() {
    AddNameViewContent()
}