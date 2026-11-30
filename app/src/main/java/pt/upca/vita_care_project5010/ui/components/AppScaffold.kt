package pt.upca.vita_care_project5010.ui.components

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import pt.upca.vita_care_project5010.LocalSpeaker
import pt.upca.vita_care_project5010.LocalStore

@Composable
fun AppScaffold(
    nav: NavHostController,
    title: String,
    speak: String,
    bottom: Boolean = true,
    back: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val ctx = LocalContext.current
    val store = LocalStore.current
    val speaker = LocalSpeaker.current
    LaunchedEffect(speak) { if (store.voice) speaker.speak(speak) }
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(shadowElevation = 4.dp) {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (back) {
                        TextButton(onClick = { nav.popBackStack() }) { Text("◀", fontSize = 28.sp) }
                    }
                    Text(title, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Button(
                        onClick = { ctx.startActivity(Intent(Intent.ACTION_DIAL, "tel:112".toUri())) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828)),
                        modifier = Modifier.heightIn(min = 56.dp),
                    ) { Text("112", fontSize = 22.sp, fontWeight = FontWeight.Bold) }
                }
            }
        },
        bottomBar = {
            if (bottom) {
                val route = nav.currentBackStackEntryAsState().value?.destination?.route
                NavigationBar {
                    listOf(
                        Triple("home", "🏠", "Início"),
                        Triple("meds", "💊", "Medicação"),
                        Triple("contacts", "❓", "Ajuda"),
                        Triple("settings", "⚙️", "Definições"),
                    ).forEach { (r, e, l) ->
                        NavigationBarItem(
                            selected = route == r,
                            onClick = { nav.navigate(r) { popUpTo("home"); launchSingleTop = true } },
                            icon = { Text(e, fontSize = 26.sp) },
                            label = { Text(l, fontSize = 14.sp) },
                        )
                    }
                }
            }
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedButton(
                onClick = { speaker.speak(speak) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text("🔊 Ouvir", fontSize = 20.sp) }
            content()
        }
    }
}