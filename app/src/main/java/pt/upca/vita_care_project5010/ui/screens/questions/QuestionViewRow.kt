package pt.upca.vita_care_project5010.ui.screens.questions

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun QuestionViewRow(
    question: QuestionItem,
    onToggleSelect: (Long) -> Unit = {},
    onRemove: (Long) -> Unit = {}
) {
    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = question.selected,
                onCheckedChange = { onToggleSelect(question.id) }
            )
            Text(
                text = question.text,
                fontSize = 18.sp,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )
            if (question.isCustom) {
                IconButton(onClick = { onRemove(question.id) }) {
                    Text("🗑️", fontSize = 20.sp)
                }
            }
        }
    }
}
