package pt.upca.vita_care_project5010.ui.screens.medication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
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
    onRemoveMed: (Long) -> Unit = {}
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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = { navController.navigate(Screen.Add.route) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
        ) {
            Text("➕ Adicionar Medicamento", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        if (uiState.error != null) {
            Text(
                text = uiState.error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 16.sp
            )
        }

        if (uiState.meds.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Ainda não tem medicamentos registados.",
                    fontSize = 18.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(uiState.meds) { _, med ->
                    MedViewRow(
                        med = med,
                        onItemClick = {
                            if (med.medicationId.isNotBlank()) {
                                navController.navigate(Screen.MedDetail.createRoute(med.medicationId))
                            }
                        },
                        onMarkTaken = onMarkTaken,
                        onRemove = onRemoveMed
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MedsViewPreview() {
    MedsViewContent()
}
