package pt.upca.vita_care_project5010.ui.screens.medication

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pt.upca.vita_care_project5010.R
import pt.upca.vita_care_project5010.formatTime

@Composable
fun MedViewRow(
    med: UserMedItem,
    onItemClick: (UserMedItem) -> Unit = {},
    onMarkTaken: (Long) -> Unit = {},
    onRemove: (Long) -> Unit = {}
) {
    val daysLabel = formatDaysOfWeek(med.daysOfWeek)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onItemClick(med) },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = med.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Horário: ${formatTime(med.hour, med.minute)} - Dose: ${med.quantityPerDose}",
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Dias: $daysLabel",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                IconButton(
                    onClick = { onRemove(med.id) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_delete),
                        contentDescription = "Remover medicamento",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (med.reminderStatus) {
                    "TAKEN" -> {
                        Text(
                            text = "Toma Concluída",
                            fontSize = 16.sp,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    "POSTPONED" -> {
                        Text(
                            text = "Adiado (10 min)",
                            fontSize = 16.sp,
                            color = Color(0xFFE65100),
                            fontWeight = FontWeight.Bold
                        )
                    }
                    else -> {
                        Text(
                            text = "Agendado",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (med.reminderStatus != "TAKEN") {
                    Button(
                        onClick = { onMarkTaken(med.id) },
                        modifier = Modifier.heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("Já tomei", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

fun formatDaysOfWeek(days: List<Int>): String {
    if (days.isEmpty() || days.size == 7) return "Todos os dias"
    val dayNames = mapOf(
        1 to "Seg", 2 to "Ter", 3 to "Qua", 4 to "Qui",
        5 to "Sex", 6 to "Sáb", 7 to "Dom"
    )
    return days.sorted().mapNotNull { dayNames[it] }.joinToString(", ")
}
