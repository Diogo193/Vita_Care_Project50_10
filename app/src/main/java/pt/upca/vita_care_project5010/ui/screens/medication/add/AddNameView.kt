package pt.upca.vita_care_project5010.ui.screens.medication.add

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
        onSave = {
            viewModel.saveUserMed()
        }
    )
}

@Composable
fun AddNameViewContent(
    modifier: Modifier = Modifier,
    uiState: AddNameViewState = AddNameViewState(),
    onDoseChange: (String) -> Unit = {},
    onTimeChange: (Int, Int) -> Unit = { _, _ -> },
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

        OutlinedTextField(
            value = uiState.quantityPerDose,
            onValueChange = onDoseChange,
            label = { Text("Quantidade por toma (ex.: 1 comprimido)") },
            modifier = Modifier.fillMaxWidth()
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Horário Programado", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(text = formatTime(uiState.hour, uiState.minute), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }

        Button(
            onClick = onSave,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        ) {
            Text("Guardar Medicamento", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddNameViewPreview() {
    AddNameViewContent()
}