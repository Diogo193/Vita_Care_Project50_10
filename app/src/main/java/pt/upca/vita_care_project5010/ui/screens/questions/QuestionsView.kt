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
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
        onRemoveQuestion = { viewModel.removeQuestion(it) }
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
    onRemoveQuestion: (Long) -> Unit = {}
) {
    var newQuestionText by remember { mutableStateOf("") }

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
        Text(
            text = "Perguntas para o Profissional",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Selecione as perguntas que quer colocar na sua próxima consulta:",
            fontSize = 16.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newQuestionText,
                onValueChange = { newQuestionText = it },
                label = { Text("Nova Pergunta") },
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
                Text("Adicionar", fontSize = 16.sp)
            }
        }

        if (uiState.questions.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("Sem perguntas registadas.", fontSize = 18.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(uiState.questions) { _, question ->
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
