package pt.upca.vita_care_project5010.ui.screens.medication.add

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import pt.upca.vita_care_project5010.ui.navigation.Screen

@Composable
fun AddView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    viewModel: AddViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.foundMedicationId) {
        val medId = uiState.foundMedicationId
        if (!medId.isNullOrBlank()) {
            viewModel.clearNavigation()
            navController.navigate(Screen.AddName.createRoute(medId))
        }
    }

    AddViewContent(
        modifier = modifier,
        uiState = uiState,
        navController = navController,
        onQueryChange = { viewModel.updateSearchQuery(it) },
        onSearch = { viewModel.searchMedications() },
        onToggleScanner = { viewModel.toggleScanner(it) },
        onSimulateBarcodeScan = { viewModel.onBarcodeScanned(it) }
    )
}

@Composable
fun AddViewContent(
    modifier: Modifier = Modifier,
    uiState: AddViewState = AddViewState(),
    navController: NavController = rememberNavController(),
    onQueryChange: (String) -> Unit = {},
    onSearch: () -> Unit = {},
    onToggleScanner: (Boolean) -> Unit = {},
    onSimulateBarcodeScan: (String) -> Unit = {}
) {
    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Adicionar Medicamento",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        if (!uiState.isScannerActive) {
            Button(
                onClick = { onToggleScanner(true) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Text("📷 Ler Código QR / Código de Barras", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Aponta a câmara para o código do medicamento",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "O leitor por câmara MLKit funciona localmente e sem Internet.",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    OutlinedButton(
                        onClick = { onToggleScanner(false) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Cancelar Leitura", fontSize = 16.sp)
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onQueryChange,
                label = { Text("Pesquisar por nome do medicamento") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = onSearch,
                modifier = Modifier.heightIn(min = 56.dp)
            ) {
                Text("Pesquisar", fontSize = 16.sp)
            }
        }

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 16.sp
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(uiState.searchResults) { _, result ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            navController.navigate(Screen.AddName.createRoute(result.id))
                        },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = result.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(text = result.purpose, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AddViewPreview() {
    AddViewContent()
}
