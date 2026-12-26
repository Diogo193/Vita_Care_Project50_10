package pt.upca.vita_care_project5010.ui.screens.medication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import pt.upca.vita_care_project5010.R
import pt.upca.vita_care_project5010.formatTime
import pt.upca.vita_care_project5010.ui.components.AppCard

/** Cartão de um remédio. Cada elemento de [schedules] é uma hora de toma. */
@Composable
fun MedViewRow(
    schedules: List<UserMedItem>,
    onItemClick: (UserMedItem) -> Unit = {},
    onMarkTaken: (Long) -> Unit = {},
    onEdit: (UserMedItem) -> Unit = {},
    onRemove: (Long) -> Unit = {}
) {
    val med = schedules.first()
    val colors = MaterialTheme.colorScheme

    AppCard(onClick = { onItemClick(med) }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(56.dp)
                    .background(colors.primaryContainer, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painterResource(R.drawable.ic_med),
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column {
                Text(med.name, style = MaterialTheme.typography.titleMedium)
                if (med.ingredients.isNotEmpty()) {
                    Text(med.ingredients.joinToString(", "), color = colors.onSurfaceVariant)
                }
            }
        }
        schedules.forEach { schedule ->
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.surfaceVariant)
            ScheduleRow(schedule, onMarkTaken, onEdit, onRemove)
        }
    }
}

@Composable
private fun ScheduleRow(
    schedule: UserMedItem,
    onMarkTaken: (Long) -> Unit,
    onEdit: (UserMedItem) -> Unit,
    onRemove: (Long) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val status = when (schedule.reminderStatus) {
        "TAKEN" -> "Tomado"
        "POSTPONED" -> "Adiado"
        else -> "Por tomar"
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Às ${formatTime(schedule.hour, schedule.minute)}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(schedule.quantityPerDose)
                if (schedule.daysOfWeek.isNotEmpty() && schedule.daysOfWeek.size < 7) {
                    Text(formatDaysOfWeek(schedule.daysOfWeek), color = colors.onSurfaceVariant)
                }
                Text(
                    status,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (schedule.reminderStatus == "POSTPONED") colors.tertiary else colors.primary
                )
            }
            if (schedule.reminderStatus != "TAKEN") {
                Button(
                    onClick = { onMarkTaken(schedule.id) },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Já tomei")
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { onEdit(schedule) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Text("Editar")
            }
            OutlinedButton(
                onClick = { onRemove(schedule.id) },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(
                    painterResource(R.drawable.ic_delete),
                    contentDescription = "Tirar esta toma",
                    tint = colors.error
                )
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
