package pt.upca.vita_care_project5010.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BigButton(text: String, modifier: Modifier = Modifier, filled: Boolean = true, color: Color? = null, onClick: () -> Unit) {
    val m = modifier.fillMaxWidth().heightIn(min = 72.dp)
    val shape = RoundedCornerShape(16.dp)
    if (filled) {
        Button(
            onClick, m, shape = shape,
            colors = if (color != null) ButtonDefaults.buttonColors(containerColor = color) else ButtonDefaults.buttonColors(),
        ) { Text(text, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
    } else {
        OutlinedButton(onClick, m, shape = shape) { Text(text, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
    }
}
