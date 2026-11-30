package pt.upca.vita_care_project5010.ui.screens.medication

import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import pt.upca.vita_care_project5010.LocalStore
import pt.upca.vita_care_project5010.data.Med
import pt.upca.vita_care_project5010.data.MedInfo
import pt.upca.vita_care_project5010.data.Reminders
import java.util.UUID

@Composable
fun AddNameScreen(nav: NavHostController) {
    val store = LocalStore.current
    val ctx = LocalContext.current
    var name by remember { mutableStateOf("") }
    var h by remember { mutableIntStateOf(8) }
    var m by remember { mutableIntStateOf(0) }
    AppScaffold(nav, "Nome e hora", "Escreva o nome do medicamento e escolha a hora da toma.", back = true) {
        if (store.pendingPhoto != null) MedPhoto(store.pendingPhoto, 120.dp)
        if (store.pendingCode != null) Text("Código lido: ${store.pendingCode}", fontSize = 16.sp)
        OutlinedTextField(
            value = name, onValueChange = { name = it },
            label = { Text("Nome do medicamento", fontSize = 18.sp) },
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 24.sp),
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Text("Hora da toma", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        TimeStepper(h, m, { h = it }) { m = it }
        BigButton("Guardar") {
            if (name.isBlank()) return@BigButton
            val info = MedInfo.lookup(name)
            val med = Med(
                UUID.randomUUID().toString(),
                name.trim(),
                info.purpose,
                info.how,
                h,
                m,
                store.pendingPhoto,
                info.ingredient,
                ""
            )
            val dup = store.meds.firstOrNull { it.ingredient == info.ingredient }
            store.add(med)
            if (store.reminders) Reminders.schedule(ctx, med)
            store.pendingPhoto = null
            store.pendingCode = null
            if (dup != null) nav.navigate("alert/${med.id}/${dup.id}") { popUpTo("meds") }
            else nav.navigate("meds") { popUpTo("meds") { inclusive = true } }
        }
    }
}