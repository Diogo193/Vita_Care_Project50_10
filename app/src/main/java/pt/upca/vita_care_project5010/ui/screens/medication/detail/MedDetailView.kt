package pt.upca.vita_care_project5010.ui.screens.medication.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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

@Composable
fun MedDetailView(
    medId: String,
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    viewModel: MedDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    LaunchedEffect(medId) {
        viewModel.fetchDetail(medId)
    }
    MedDetailViewContent(modifier = modifier, uiState = uiState)
}

@Composable
fun MedDetailViewContent(
    modifier: Modifier = Modifier,
    uiState: MedDetailViewState = MedDetailViewState(
        medInfo = MedDetailInfo(
            name = "Paracetamol",
            ingredients = listOf("Paracetamol"),
            purpose = "Alivia a dor e baixa a febre.",
            howToTake = "Tomar com água após a refeição.",
            storage = "Guardar em local fresco e seco.",
            disposal = "Entregar embalagens vazias ou fora de uso na farmácia (Valormed)."
        )
    )
) {
    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val info = uiState.medInfo

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (info != null) {
            Text(text = info.name, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            DetailSection(title = "Substâncias / Princípios Ativos", content = info.ingredients.joinToString(", "))
            DetailSection(title = "Finalidade / Para que serve", content = info.purpose)
            DetailSection(title = "Como tomar", content = info.howToTake)
            DetailSection(title = "Conservação", content = info.storage)
            DetailSection(title = "Eliminação de embalagens", content = info.disposal)
        } else {
            Text(text = "Informação não encontrada.", fontSize = 18.sp)
        }
    }
}

@Composable
fun DetailSection(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = content, fontSize = 18.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MedDetailViewPreview() {
    MedDetailViewContent()
}
