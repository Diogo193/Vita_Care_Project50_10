package upca.example.vitacare.ui.medication

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.vitacare.Screen
import upca.example.vitacare.ui.components.EmptyState
import upca.example.vitacare.ui.components.InfoBanner
import upca.example.vitacare.ui.components.LoadingState
import upca.example.vitacare.ui.components.Tone
import upca.example.vitacare.ui.components.staggeredEntrance
import upca.example.vitacare.ui.theme.VitaCareTheme

@Composable
fun MedicationListView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    val viewModel: MedicationListViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchMedicamentos()
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // RF13: aviso bem visível, entra e sai com animação
            item(key = "aviso") {
                AnimatedVisibility(
                    visible = uiState.duplicatedNames.isNotEmpty(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    InfoBanner(
                        emoji = "⚠️",
                        title = "Atenção: substância repetida",
                        text = "Tem mais do que um remédio com ${uiState.duplicatedNames.joinToString(", ")}. " +
                            "Mostre esta lista ao médico ou ao farmacêutico.",
                        tone = Tone.Danger
                    )
                }
            }

            when {
                uiState.isLoading && uiState.medicamentos.isEmpty() -> item(key = "loading") {
                    LoadingState("A carregar os seus remédios…")
                }

                uiState.error != null && uiState.medicamentos.isEmpty() -> item(key = "erro") {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        EmptyState(
                            emoji = "📡",
                            title = "Não foi possível abrir os remédios",
                            text = uiState.error.orEmpty()
                        )
                        Button(
                            onClick = { viewModel.fetchMedicamentos() },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.heightIn(min = 56.dp)
                        ) { Text("Tentar outra vez", style = MaterialTheme.typography.titleMedium) }
                    }
                }

                uiState.medicamentos.isEmpty() -> item(key = "vazio") {
                    EmptyState(
                        emoji = "💊",
                        title = "Ainda não tem remédios",
                        text = "Toque no botão verde para adicionar o primeiro."
                    )
                }

                else -> {
                    item(key = "titulo") {
                        Text(
                            text = "Os meus remédios (${uiState.medicamentos.size})",
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    itemsIndexed(
                        items = uiState.medicamentos,
                        key = { _, med -> med.id ?: med.nome.orEmpty() }
                    ) { index, med ->
                        MedicationViewRow(
                            medicamento = med,
                            isDuplicate = med.principioAtivo?.trim()?.lowercase()
                                ?.let { it in uiState.duplicatedKeys } ?: false,
                            onClick = {
                                navController.navigate(
                                    Screen.MedicationDetail.route.replace("{medId}", med.id ?: "")
                                )
                            },
                            modifier = Modifier.staggeredEntrance(index)
                        )
                    }
                }
            }
        }

        // RF09: botão grande para adicionar
        ExtendedFloatingActionButton(
            onClick = { navController.navigate(Screen.AddMedication.route) },
            icon = { Icon(Icons.Default.Add, contentDescription = null) },
            text = { Text("Adicionar remédio", style = MaterialTheme.typography.titleMedium) },
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MedicationListViewPreview() {
    VitaCareTheme {
        MedicationListView()
    }
}
