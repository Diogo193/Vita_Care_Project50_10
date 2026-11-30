package pt.upca.vita_care_project5010

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import pt.upca.vita_care_project5010.data.Reminders
import java.util.*

val LocalStore = staticCompositionLocalOf<Store> { error("no store") }
val LocalSpeaker = staticCompositionLocalOf<Speaker> { error("no speaker") }

class MainActivity : ComponentActivity() {
    private lateinit var speaker: Speaker
    private var remindId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Reminders.channel(this)
        val store = Store(this)
        speaker = Speaker(this)
        remindId = intent.getStringExtra("medId")
        setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(
                LocalStore provides store,
                LocalSpeaker provides speaker,
                LocalDensity provides Density(d.density, store.fontScale),
            ) {
                MaterialTheme(
                    colorScheme = lightColorScheme(
                        primary = Color(0xFF0B5FA5), onPrimary = Color.White,
                        secondary = Color(0xFF2E7D32), background = Color(0xFFF7F9FC), surface = Color.White,
                    ),
                ) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        App(store, remindId) { remindId = null }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        remindId = intent.getStringExtra("medId")
    }

    override fun onDestroy() { speaker.shutdown(); super.onDestroy() }
}

@Composable
fun App(store: Store, remind: String?, consumed: () -> Unit) {
    val nav = rememberNavController()
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33) perm.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    LaunchedEffect(remind) {
        if ((remind != null) && (store.med(remind) != null)) { nav.navigate("remind/$remind"); consumed() }
    }
    NavHost(nav, startDestination = if (store.onboarded) "home" else "welcome") {
        composable("welcome") { WelcomeScreen(nav) }
        composable("home") { HomeScreen(nav) }
        composable("meds") { MedsScreen(nav) }
        composable("med/{id}") { MedDetailScreen(nav, it.arguments?.getString("id") ?: "") }
        composable("add") { AddScreen(nav) }
        composable("addname") { AddNameScreen(nav) }
        composable("alert/{a}/{b}") {
            AlertScreen(nav, it.arguments?.getString("a") ?: "", it.arguments?.getString("b") ?: "")
        }
        composable("remind/{id}") { RemindScreen(nav, it.arguments?.getString("id") ?: "") }
        composable("identity") { IdentityScreen(nav) }
        composable("unit") { UnitScreen(nav) }
        composable("surgery") { SurgeryScreen(nav) }
        composable("contacts") { ContactsScreen(nav) }
        composable("settings") { SettingsScreen(nav) }
    }
}





