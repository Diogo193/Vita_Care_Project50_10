package upca.example.vitacare

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.core.content.ContextCompat
import upca.example.vitacare.data.AppMessages
import upca.example.vitacare.settings.AppSettings
import upca.example.vitacare.settings.ThemeMode
import upca.example.vitacare.ui.settings.SettingsView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import upca.example.vitacare.ui.components.LocalSpeaker
import upca.example.vitacare.ui.components.MyBottomBar
import upca.example.vitacare.ui.components.MyTopBar
import upca.example.vitacare.ui.components.SpeakIconButton
import upca.example.vitacare.ui.contacts.EmergencyContactsView
import upca.example.vitacare.ui.home.HomeView
import upca.example.vitacare.ui.identification.IdentificationView
import upca.example.vitacare.ui.login.LoginView
import upca.example.vitacare.ui.medication.AddMedicationView
import upca.example.vitacare.ui.medication.MedicationDetailView
import upca.example.vitacare.ui.medication.MedicationListView
import upca.example.vitacare.ui.questions.QuestionsView
import upca.example.vitacare.ui.surgery.SurgeryView
import upca.example.vitacare.ui.theme.VitaCareTheme
import upca.example.vitacare.ui.unit.UnitView

const val TAG = "VitaCare"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // A barra superior é sempre azul-marinho: ícones da barra de estado sempre claros.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        setContent {
            val navController = rememberNavController()
            val context = LocalContext.current
            val speaker = remember { Speaker(context) }

            var title by remember { mutableStateOf("Vita Care") }
            var showTopBar by remember { mutableStateOf(true) }
            var showBackButton by remember { mutableStateOf(false) }
            var showBottomBar by remember { mutableStateOf(true) }
            var topBarActions by remember { mutableStateOf<@Composable () -> Unit>({}) }
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route ?: Screen.Home.route
            var showLogout by remember { mutableStateOf(false) }

            // Definições: tamanho da letra e tema
            val fontScale by AppSettings.fontScale.collectAsState()
            val themeMode by AppSettings.theme.collectAsState()
            val baseDensity = LocalDensity.current
            val scaledDensity = Density(baseDensity.density, baseDensity.fontScale * fontScale)
            val darkTheme = when (themeMode) {
                ThemeMode.System -> isSystemInDarkTheme()
                ThemeMode.Light -> false
                ThemeMode.Dark -> true
            }

            // Avisos de erros de gravação (ex.: regras do Firestore por publicar)
            LaunchedEffect(Unit) {
                AppMessages.events.collect { android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_LONG).show() }
            }

            // Android 13+: pedir autorização para mostrar o alarme dos remédios
            val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            // Destino inicial conforme exista ou não um utilizador autenticado.
            val startDestination = remember {
                if (Firebase.auth.currentUser != null) Screen.Home.route else Screen.Login.route
            }

            // Ao mudar de ecrã, pára a leitura em voz alta; ao sair da app, liberta o motor de voz.
            DisposableEffect(navController) {
                val listener = androidx.navigation.NavController.OnDestinationChangedListener { _, _, _ -> speaker.stop() }
                navController.addOnDestinationChangedListener(listener)
                onDispose {
                    navController.removeOnDestinationChangedListener(listener)
                    speaker.shutdown()
                }
            }

            VitaCareTheme(darkTheme = darkTheme) {
                CompositionLocalProvider(LocalSpeaker provides speaker, LocalDensity provides scaledDensity) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background,
                        topBar = {
                            if (showTopBar) {
                                MyTopBar(
                                    title = title,
                                    navController = navController,
                                    showBackButton = showBackButton,
                                    actions = topBarActions
                                )
                            }
                        },
                        bottomBar = {
                            if (showBottomBar) {
                                MyBottomBar(navController = navController, currentRoute = currentRoute)
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = startDestination,
                            modifier = Modifier.padding(innerPadding),
                            enterTransition = { fadeIn(tween(250)) + slideInHorizontally(tween(300)) { it / 12 } },
                            exitTransition = { fadeOut(tween(150)) },
                            popEnterTransition = { fadeIn(tween(250)) },
                            popExitTransition = { fadeOut(tween(150)) + slideOutHorizontally(tween(300)) { it / 12 } }
                        ) {
                            // 0. Login
                            composable(route = Screen.Login.route) {
                                showTopBar = false
                                showBackButton = false
                                showBottomBar = false
                                topBarActions = {}
                                LoginView(navController = navController)
                            }

                            // 1. Home
                            composable(route = Screen.Home.route) {
                                showTopBar = true
                                showBackButton = false
                                showBottomBar = true
                                title = "Vita Care"
                                topBarActions = {
                                    SpeakIconButton(
                                        "Ecrã inicial do Vita Care. Tem acesso aos seus remédios, às perguntas para a consulta, " +
                                            "à identificação, à sua unidade de saúde e à cirurgia."
                                    )
                                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                                        Icon(Icons.Default.Settings, contentDescription = "Definições")
                                    }
                                    IconButton(onClick = { showLogout = true }) {
                                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Terminar sessão")
                                    }
                                }
                                HomeView(navController = navController)
                            }

                            // 2. Medicação
                            composable(route = Screen.MedicationList.route) {
                                showTopBar = true
                                showBackButton = true
                                showBottomBar = true
                                title = "Os meus remédios"
                                topBarActions = {
                                    SpeakIconButton("Lista de remédios. Toque num remédio para ver para que serve e como tomar. Avisa se repetir a mesma substância.")
                                }
                                MedicationListView(navController = navController)
                            }

                            composable(route = Screen.MedicationDetail.route) { backStackEntry ->
                                val medId = backStackEntry.arguments?.getString("medId") ?: ""
                                showTopBar = true
                                showBackButton = true
                                showBottomBar = false
                                title = "Remédio"
                                topBarActions = {}
                                MedicationDetailView(navController = navController, medId = medId)
                            }

                            composable(route = Screen.AddMedication.route) {
                                showTopBar = true
                                showBackButton = true
                                showBottomBar = false
                                title = "Adicionar remédio"
                                topBarActions = {}
                                AddMedicationView(navController = navController)
                            }

                            // 3. Perguntas
                            composable(route = Screen.Questions.route) {
                                showTopBar = true
                                showBackButton = true
                                showBottomBar = true
                                title = "Perguntas para a consulta"
                                topBarActions = {
                                    SpeakIconButton("Perguntas prontas para levar ao médico ou enfermeiro. Toque nas que quer fazer.")
                                }
                                QuestionsView(navController = navController)
                            }

                            // 4. Identificação
                            composable(route = Screen.Identification.route) {
                                showTopBar = true
                                showBackButton = true
                                showBottomBar = false
                                title = "Identificação segura"
                                topBarActions = {}
                                IdentificationView(navController = navController)
                            }

                            // 5. Vou ser operado
                            composable(route = Screen.Surgery.route) {
                                showTopBar = true
                                showBackButton = true
                                showBottomBar = false
                                title = "Vou ser operado"
                                topBarActions = {}
                                SurgeryView(navController = navController)
                            }

                            // 6. Unidade
                            composable(route = Screen.Unit.route) {
                                showTopBar = true
                                showBackButton = true
                                showBottomBar = true
                                title = "A minha unidade"
                                topBarActions = {
                                    SpeakIconButton("Informação da ULS Barcelos e Esposende. Serviços, horários e como marcar ou desmarcar consultas.")
                                }
                                UnitView(navController = navController)
                            }

                            // 8. Definições
                            composable(route = Screen.Settings.route) {
                                showTopBar = true
                                showBackButton = true
                                showBottomBar = false
                                title = "Definições"
                                topBarActions = {}
                                SettingsView(navController = navController, onLogout = { showLogout = true })
                            }

                            // 7. Contactos de ajuda
                            composable(route = Screen.EmergencyContacts.route) {
                                showTopBar = true
                                showBackButton = true
                                showBottomBar = true
                                title = "Preciso de ajuda"
                                topBarActions = {}
                                EmergencyContactsView(navController = navController)
                            }
                        }
                    }

                    if (showLogout) {
                        val anonymous = Firebase.auth.currentUser?.isAnonymous == true
                        AlertDialog(
                            onDismissRequest = { showLogout = false },
                            title = { Text("Terminar sessão?") },
                            text = {
                                Text(
                                    if (anonymous) "Entrou sem conta: se sair, perde os seus remédios e a sua lista."
                                    else "Pode voltar a entrar quando quiser com o seu email.",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    showLogout = false
                                    Firebase.auth.signOut()
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(navController.graph.id) { inclusive = true }
                                    }
                                }) { Text("Sair", style = MaterialTheme.typography.titleMedium) }
                            },
                            dismissButton = {
                                TextButton(onClick = { showLogout = false }) {
                                    Text("Ficar", style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object MedicationList : Screen("medication_list")
    object MedicationDetail : Screen("medication_detail/{medId}")
    object AddMedication : Screen("add_medication")
    object Questions : Screen("questions")
    object Identification : Screen("identification")
    object Surgery : Screen("surgery")
    object Unit : Screen("unit")
    object EmergencyContacts : Screen("emergency_contacts")
    object Settings : Screen("settings")
}
