package upca.example.vitacare.ui.unit

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.vitacare.models.Servico
import upca.example.vitacare.ui.components.EmptyState
import upca.example.vitacare.ui.components.LoadingState
import upca.example.vitacare.ui.components.SpeakButton
import upca.example.vitacare.ui.components.bounceClick
import upca.example.vitacare.ui.components.staggeredEntrance
import upca.example.vitacare.ui.theme.VitaCareTheme

@Composable
fun UnitView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    val viewModel: UnitViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    var expandedId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { viewModel.fetchServicos() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "header") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("🏥 ${uiState.unitName}", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text(uiState.mainHospital, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
        item(key = "ouvir") {
            SpeakButton(
                text = "A minha unidade: ${uiState.unitName}. Toque num serviço para ver o horário, o contacto e como marcar ou desmarcar. " +
                    "Esta aplicação só dá informação: não faz marcações.",
                label = "Ouvir como funciona"
            )
        }
        item(key = "titulo") {
            Text("Serviços (toque para abrir)", style = MaterialTheme.typography.titleLarge)
        }

        when {
            uiState.isLoading && uiState.servicos.isEmpty() -> item(key = "loading") { LoadingState() }
            uiState.servicos.isEmpty() -> item(key = "vazio") {
                EmptyState("🏥", "Sem serviços", "Confirme a ligação à internet e volte a abrir este ecrã.")
            }
            else -> itemsIndexed(uiState.servicos, key = { _, s -> s.id ?: s.nome.orEmpty() }) { index, s ->
                ServicoCard(
                    servico = s,
                    expanded = expandedId == s.id,
                    onClick = { expandedId = if (expandedId == s.id) null else s.id },
                    modifier = Modifier.staggeredEntrance(index)
                )
            }
        }
    }
}

@Composable
private fun ServicoCard(servico: Servico, expanded: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val arrow by animateFloatAsState(if (expanded) 180f else 0f, label = "chevron")

    Card(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .bounceClick(onClickLabel = if (expanded) "Fechar" else "Abrir", onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(servico.nome.orEmpty(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(servico.descricao.orEmpty(), style = MaterialTheme.typography.bodyMedium)
                }
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, modifier = Modifier.graphicsLayer { rotationZ = arrow })
            }
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("📍 ${servico.localizacao.orEmpty()}", style = MaterialTheme.typography.bodyLarge)
                    Text("🕒 ${servico.horario.orEmpty()}", style = MaterialTheme.typography.bodyLarge)
                    Text("📞 ${servico.contacto.orEmpty()}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium) {
                        Column(Modifier.padding(12.dp)) {
                            Text("ℹ️ Como marcar ou desmarcar", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                            Text(servico.comoMarcar.orEmpty(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                    }
                    if (!servico.telefone.isNullOrBlank()) {
                        Button(
                            onClick = { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${servico.telefone}"))) },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                        ) {
                            Icon(Icons.Default.Phone, contentDescription = null)
                            Text("  Ligar", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun UnitViewPreview() {
    VitaCareTheme { UnitView() }
}
