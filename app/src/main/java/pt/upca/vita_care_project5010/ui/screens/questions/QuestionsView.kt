package pt.upca.vita_care_project5010.ui.screens.questions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
fun QuestionsView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    viewModel: QuestionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    QuestionsViewContent(
        modifier = modifier,
        uiState = uiState,
        onToggleSelect = { viewModel.toggleSelect(it) },
        onAddQuestion = { viewModel.addQuestion(it) },
        onRemoveQuestion = { viewModel.removeQuestion(it) },
        onFilterToggle = { viewModel.setShowOnlySelected(it) }
    )
    LaunchedEffect(Unit) {
        viewModel.fetchQuestions()
    }
}

@Composable
fun QuestionsViewContent(
    modifier: Modifier = Modifier,
    uiState: QuestionsViewState = QuestionsViewState(),
    onToggleSelect: (Long) -> Unit = {},
    onAddQuestion: (String) -> Unit = {},
    onRemoveQuestion: (Long) -> Unit = {},
    onFilterToggle: (Boolean) -> Unit = {}
) {
    var newQuestionText by remember { mutableStateOf("") }

    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val selectedQuestions = uiState.questions.filter { it.selected }
    val displayedQuestions = if (uiState.showOnlySelected) selectedQuestions else uiState.questions

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Perguntas para o Profissional",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        if (uiState.error != null) {
            Text(
                text = uiState.error,
                color = MaterialTheme.colorScheme.error,
                fontSize = 16.sp
            )
        }

        // Resumo de Seleção (RF03)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Na sua próxima consulta médica:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Tem ${selectedQuestions.size} pergunta(s) selecionada(s) de um total de ${uiState.questions.size}.",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        // Filtro de Visualização
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!uiState.showOnlySelected) {
                Button(
                    onClick = { onFilterToggle(false) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("Todas (${uiState.questions.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { onFilterToggle(true) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("Selecionadas (${selectedQuestions.size})", fontSize = 16.sp)
                }
            } else {
                OutlinedButton(
                    onClick = { onFilterToggle(false) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("Todas (${uiState.questions.size})", fontSize = 16.sp)
                }
                Button(
                    onClick = { onFilterToggle(true) },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) {
                    Text("Selecionadas (${selectedQuestions.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Adicionar Nova Pergunta Personalizada
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newQuestionText,
                onValueChange = { newQuestionText = it },
                label = { Text("Escrever nova pergunta...") },
                singleLine = false,
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    if (newQuestionText.isNotBlank()) {
                        onAddQuestion(newQuestionText)
                        newQuestionText = ""
                    }
                },
                modifier = Modifier.heightIn(min = 56.dp)
            ) {
                Text("Adicionar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Lista de Perguntas
        if (displayedQuestions.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (uiState.showOnlySelected) "Nenhuma pergunta selecionada." else "Sem perguntas registadas.",
                    fontSize = 18.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(displayedQuestions) { _, question ->
                    QuestionViewRow(
                        question = question,
                        onToggleSelect = onToggleSelect,
                        onRemove = onRemoveQuestion
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun QuestionsViewPreview() {
    QuestionsViewContent()
}