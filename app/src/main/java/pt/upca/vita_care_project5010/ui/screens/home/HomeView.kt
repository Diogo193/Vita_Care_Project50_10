package pt.upca.vita_care_project5010.ui.screens.home

import pt.upca.vita_care_project5010.ui.theme.Vita_Care_Project5010Theme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pt.upca.vita_care_project5010.ui.components.AppCard
import java.util.Calendar
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import pt.upca.vita_care_project5010.R
import pt.upca.vita_care_project5010.ui.navigation.Screen

@Composable
fun HomeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    HomeViewContent(
        modifier = modifier,
        uiState = uiState,
        navController = navController
    )
    LaunchedEffect(Unit) {
        viewModel.fetchHomeData()
    }
}

@Composable
fun HomeViewContent(
    modifier: Modifier = Modifier,
    uiState: HomeViewState = HomeViewState(),
    navController: NavController = rememberNavController()
) {
    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        HomeHeader(userName = uiState.userName)
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            uiState.error?.let { Text(it, color = colors.error) }
            NextMedCard(
                nextMed = uiState.nextMed,
                onClick = {
                    val screen = if (uiState.nextMed == null) Screen.Add else Screen.Meds
                    navController.navigate(screen.route)
                }
            )
            Text("O que quer fazer?", style = MaterialTheme.typography.titleLarge)
            TileRow {
                HomeTile("Os meus remédios", "Horários e para que servem", R.drawable.ic_med,
                    colors.primaryContainer, colors.primary) { navController.navigate(Screen.Meds.route) }
                HomeTile("Perguntas", "Para levar ao médico", R.drawable.ic_question,
                    colors.secondaryContainer, colors.secondary) { navController.navigate(Screen.Questions.route) }
            }
            TileRow {
                HomeTile("A minha identificação", "Pulseira, nome e data", R.drawable.ic_badge,
                    colors.tertiaryContainer, colors.tertiary) { navController.navigate(Screen.Identity.route) }
                HomeTile("A minha unidade", "Serviços e como marcar", R.drawable.ic_unit,
                    colors.primaryContainer, colors.primary) { navController.navigate(Screen.Unit.route) }
            }
            TileRow {
                HomeTile("Erros de medicação", "Como os evitar", R.drawable.ic_warning,
                    colors.tertiaryContainer, colors.tertiary) { navController.navigate(Screen.MedErrors.route) }
                HomeTile("Como comunicar", "Falar com a equipa", R.drawable.ic_chat,
                    colors.secondaryContainer, colors.secondary) { navController.navigate(Screen.Communication.route) }
            }
            HelpCard(onClick = { navController.navigate(Screen.Contacts.route) })
        }
    }
}

@Composable
private fun HomeHeader(userName: String) {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when {
        hour < 12 -> "Bom dia"
        hour < 20 -> "Boa tarde"
        else -> "Boa noite"
    }
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.horizontalGradient(listOf(colors.secondary, colors.primary)),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(greeting, color = colors.onPrimary)
        Text(userName, style = MaterialTheme.typography.headlineSmall, color = colors.onPrimary)
        Spacer(Modifier.height(12.dp))
        Surface(shape = CircleShape, color = colors.onPrimary.copy(alpha = 0.18f), contentColor = colors.onPrimary) {
            Text(
                "ULS Barcelos / Esposende",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun CircleIcon(iconRes: Int, background: Color, tint: Color) {
    Box(
        modifier = Modifier.size(56.dp).background(background, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(iconRes), contentDescription = null, tint = tint, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun NextMedCard(nextMed: NextMedItem?, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIcon(R.drawable.ic_schedule, colors.primaryContainer, colors.primary)
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Próxima toma", style = MaterialTheme.typography.labelLarge, color = colors.primary)
                Text(
                    nextMed?.name ?: "Ainda não tem remédios",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    nextMed?.let { "${it.time} · ${it.dose}" } ?: "Toque aqui para adicionar o primeiro",
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

/** Dois cartões lado a lado, com a mesma altura. */
@Composable
private fun TileRow(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.HomeTile(
    title: String,
    subtitle: String,
    iconRes: Int,
    iconBackground: Color,
    iconTint: Color,
    onClick: () -> Unit
) {
    AppCard(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally,
        onClick = onClick
    ) {
        CircleIcon(iconRes, iconBackground, iconTint)
        Spacer(Modifier.height(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
private fun HelpCard(onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    AppCard(color = colors.errorContainer, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleIcon(R.drawable.ic_help, colors.error, colors.onError)
            Spacer(Modifier.width(14.dp))
            Column {
                Text("Preciso de ajuda", style = MaterialTheme.typography.titleLarge)
                Text("112 · SNS 24 · Gabinete do Cidadão")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeViewPreview() {
    Vita_Care_Project5010Theme {
        HomeViewContent()
    }
}
