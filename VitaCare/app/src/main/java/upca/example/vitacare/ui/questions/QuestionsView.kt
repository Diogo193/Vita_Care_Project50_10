package upca.example.vitacare.ui.questions

import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.vitacare.ui.components.AnimatedCheck
import upca.example.vitacare.ui.components.SpeakButton
import upca.example.vitacare.ui.components.SpeakIconButton
import upca.example.vitacare.ui.components.staggeredEntrance

/** Uma linha do ecrã: pergunta da lista ou escrita pelo próprio utente. */
private data class QItem(
    val key: String,
    val texto: String,
    val categoria: String,
    val marcada: Boolean,
    val propria: Boolean,
    val id: String? = null
)

private fun emojiDe(categoria: String) = when (categoria) {
    CATEGORIA_TODAS -> "📋"
    "Consulta" -> "🩺"
    "Medicação" -> "💊"
    "Cirurgia" -> "🏥"
    "Exames" -> "🔬"
    "Em casa" -> "🏠"
    CATEGORIA_MINHAS -> "✏️"
    else -> "❓"
}

@Composable
fun QuestionsView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    val viewModel: QuestionsViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var consultaMode by remember { mutableStateOf(false) }
    var showAdd by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.fetchPerguntas() }

    // Lista única: as da ULSBE + as que o utente escreveu (essas contam sempre como marcadas)
    val todas = uiState.perguntas.map {
        QItem(it.id ?: it.texto.orEmpty(), it.texto.orEmpty(), it.categoria.orEmpty(), it.id in uiState.marcadas, false, it.id)
    } + uiState.minhas.map {
        QItem("u:$it", it, CATEGORIA_MINHAS, true, true)
    }
    val categorias = listOf(CATEGORIA_TODAS) + todas.map { it.categoria }.filter { it.isNotBlank() }.distinct()
    val categoria = if (uiState.selectedCategory in categorias) uiState.selectedCategory else CATEGORIA_TODAS
    val filtradas = if (categoria == CATEGORIA_TODAS) todas else todas.filter { it.categoria == categoria }
    val marcadas = todas.filter { it.marcada }
    val textoParaOuvir = if (marcadas.isEmpty()) "Ainda não marcou nenhuma pergunta."
    else marcadas.joinToString(". ") { it.texto }

    Column(modifier = modifier.fillMaxSize()) {
        // Cabeçalho
        Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "O que perguntar ao profissional",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            "Toque nas perguntas que quer fazer. Na consulta, mostre-as ao médico.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Surface(color = MaterialTheme.colorScheme.secondary, shape = MaterialTheme.shapes.large) {
                        Text(
                            "${marcadas.size}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 10.dp)
            ) {
                items(categorias) { cat ->
                    FilterChip(
                        selected = categoria == cat,
                        onClick = { viewModel.setCategory(cat) },
                        label = { Text("${emojiDe(cat)} $cat", style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "escrever") {
                OutlinedButton(
                    onClick = { showAdd = true },
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Text("  Escrever a minha pergunta", style = MaterialTheme.typography.titleMedium)
                }
            }
            itemsIndexed(filtradas, key = { _, p -> p.key }) { index, p ->
                QuestionRow(
                    item = p,
                    onToggle = { p.id?.let(viewModel::toggleMarcada) },
                    onDelete = { viewModel.removeMinha(p.texto) },
                    modifier = Modifier.staggeredEntrance(index)
                )
            }
            if (filtradas.isEmpty()) {
                item(key = "vazio") {
                    Text(
                        "Ainda não escreveu nenhuma pergunta. Toque em «Escrever a minha pergunta».",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Ações: ouvir, mostrar, partilhar
        Surface(tonalElevation = 6.dp, color = MaterialTheme.colorScheme.surface) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SpeakButton(
                        text = textoParaOuvir,
                        label = "Ouvir (${marcadas.size})",
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { consultaMode = true },
                        enabled = marcadas.isNotEmpty(),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp)
                    ) { Text("Mostrar ao médico", style = MaterialTheme.typography.titleMedium) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TextButton(
                        onClick = {
                            val texto = "Perguntas para a consulta:\n" +
                                marcadas.mapIndexed { i, q -> "${i + 1}. ${q.texto}" }.joinToString("\n")
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, texto)
                            }
                            context.startActivity(Intent.createChooser(send, "Partilhar perguntas"))
                        },
                        enabled = marcadas.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) { Text("📤 Partilhar", style = MaterialTheme.typography.titleMedium) }
                    TextButton(
                        onClick = viewModel::limparMarcadas,
                        enabled = uiState.marcadas.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) { Text("🧹 Limpar", style = MaterialTheme.typography.titleMedium) }
                }
            }
        }
    }

    if (consultaMode) ConsultaDialog(marcadas.map { it.texto }) { consultaMode = false }
    if (showAdd) AddQuestionDialog(
        onDismiss = { showAdd = false },
        onConfirm = {
            showAdd = false
            viewModel.addMinha(it)
            viewModel.setCategory(CATEGORIA_MINHAS)
        }
    )
}

@Composable
private fun QuestionRow(
    item: QItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val container by animateColorAsState(
        targetValue = if (item.marcada) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        animationSpec = tween(250),
        label = "questionBg"
    )
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .toggleable(
                        value = item.marcada,
                        enabled = !item.propria,
                        role = Role.Checkbox,
                        onValueChange = { onToggle() }
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AnimatedCheck(checked = item.marcada)
                Column {
                    Text(
                        item.texto,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (item.marcada) FontWeight.Bold else FontWeight.Normal
                    )
                    Text(
                        "${emojiDe(item.categoria)} ${item.categoria}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (item.propria) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Apagar esta pergunta", tint = MaterialTheme.colorScheme.error)
                }
            }
            SpeakIconButton(item.texto)
        }
    }
}

@Composable
private fun AddQuestionDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var texto by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("A minha pergunta") },
        text = {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text("Escreva aqui") },
                minLines = 3,
                textStyle = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(texto) }, enabled = texto.isNotBlank()) {
                Text("Guardar", style = MaterialTheme.typography.titleMedium)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", style = MaterialTheme.typography.titleMedium) }
        }
    )
}

/** "Modo consulta": ecrã inteiro, letra enorme, só as perguntas escolhidas. */
@Composable
private fun ConsultaDialog(perguntas: List<String>, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Perguntas para o profissional", style = MaterialTheme.typography.headlineLarge)
                perguntas.forEachIndexed { i, texto ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "${i + 1}. $texto",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
                Button(
                    onClick = onClose,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp)
                ) { Text("Fechar", style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
}
