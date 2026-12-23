package pt.upca.vita_care_project5010.ui.screens.questions

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.upca.vita_care_project5010.R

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
            .clickable { onToggleSelect(question.id) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = question.selected,
                onCheckedChange = { onToggleSelect(question.id) },
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = question.text,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f)
            )
            if (question.isCustom) {
                IconButton(
                    onClick = { onRemove(question.id) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_delete),
                        contentDescription = "Remover pergunta",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}