package upca.example.vitacare.ui.home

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.vitacare.R
import upca.example.vitacare.Screen
import upca.example.vitacare.countdownText
import upca.example.vitacare.daysFromToday
import upca.example.vitacare.greeting
import upca.example.vitacare.toDisplayDate
import upca.example.vitacare.toHumanDuration
import upca.example.vitacare.ui.components.SectionTitle
import upca.example.vitacare.ui.components.ProgressRing
import upca.example.vitacare.ui.components.bounceClick
import upca.example.vitacare.ui.components.pulse
import upca.example.vitacare.ui.components.staggeredEntrance
import upca.example.vitacare.ui.theme.BrandNavy
import upca.example.vitacare.ui.theme.BrandTeal
import upca.example.vitacare.ui.theme.VitaCareTheme

@Composable
fun HomeView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
) {
    val viewModel: HomeViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        HomeHero(userName = uiState.userName)

        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            NextDoseCard(
                uiState = uiState,
                onClick = {
                    navController.navigate(
                        if (uiState.nextDose == null) Screen.AddMedication.route else Screen.MedicationList.route
                    )
                },
                modifier = Modifier.staggeredEntrance(0)
            )

            SurgeryCard(
                uiState = uiState,
                onClick = { navController.navigate(Screen.Surgery.route) },
                modifier = Modifier.staggeredEntrance(1)
            )

            SectionTitle("O que quer fazer?", modifier = Modifier.staggeredEntrance(2))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ModuleTile(
                    title = "Os meus remédios",
                    subtitle = "Horários e para que servem",
                    iconRes = R.drawable.outline_medication_24,
                    container = colors.primaryContainer,
                    content = colors.primary,
                    onClick = { navController.navigate(Screen.MedicationList.route) },
                    modifier = Modifier
                        .weight(1f)
                        .staggeredEntrance(3)
                )
                ModuleTile(
                    title = "Perguntas",
                    subtitle = "Para levar ao médico",
                    iconRes = R.drawable.outline_help_outline_24,
                    container = colors.secondaryContainer,
                    content = colors.secondary,
                    onClick = { navController.navigate(Screen.Questions.route) },
                    modifier = Modifier
                        .weight(1f)
                        .staggeredEntrance(3)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ModuleTile(
                    title = "A minha identificação",
                    subtitle = "Pulseira, nome e data",
                    iconRes = R.drawable.outline_badge_24,
                    container = colors.tertiaryContainer,
                    content = colors.tertiary,
                    onClick = { navController.navigate(Screen.Identification.route) },
                    modifier = Modifier
                        .weight(1f)
                        .staggeredEntrance(4)
                )
                ModuleTile(
                    title = "A minha unidade",
                    subtitle = "Serviços e como marcar",
                    iconRes = R.drawable.outline_local_hospital_24,
                    container = colors.primaryContainer,
                    content = colors.primary,
                    onClick = { navController.navigate(Screen.Unit.route) },
                    modifier = Modifier
                        .weight(1f)
                        .staggeredEntrance(4)
                )
            }

            EmergencyBar(
                onClick = { navController.navigate(Screen.EmergencyContacts.route) },
                modifier = Modifier.staggeredEntrance(5)
            )
        }
    }
}

@Composable
private fun HomeHero(userName: String?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(BrandNavy, BrandTeal)),
                RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)
            )
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp)
    ) {
        Column {
            Text(
                text = greeting(),
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.9f)
            )
            Text(
                text = userName ?: "Bem-vindo(a)",
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(12.dp))
            Surface(color = Color.White.copy(alpha = 0.18f), shape = CircleShape) {
                Text(
                    text = "ULS Barcelos / Esposende",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun NextDoseCard(
    uiState: HomeViewState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dose = uiState.nextDose
    val soon = dose != null && dose.minutosAte <= 30

    Card(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(onClickLabel = "Abrir os meus remédios", onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(32.dp)
                        .pulse(enabled = soon)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Próxima toma",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                if (dose != null) {
                    Text(
                        text = dose.medicamento.nome ?: "",
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val quando = if (dose.minutosAte <= 0) "agora" else "daqui a ${dose.minutosAte.toHumanDuration()}"
                    Text(
                        text = "às ${dose.hora} · $quando",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = "Ainda não tem remédios",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Toque aqui para adicionar o primeiro",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SurgeryCard(
    uiState: HomeViewState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val date = uiState.dataCirurgia
    val colors = MaterialTheme.colorScheme

    Card(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(onClickLabel = "Abrir Vou ser operado", onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = colors.tertiaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (date != null) {
                val progress = if (uiState.checklistTotal == 0) 0f
                else uiState.checklistDone.toFloat() / uiState.checklistTotal
                ProgressRing(
                    progress = progress,
                    ringSize = 72.dp,
                    color = colors.tertiary,
                    trackColor = colors.onTertiaryContainer.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "${uiState.checklistDone}/${uiState.checklistTotal}",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onTertiaryContainer
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(colors.tertiary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = colors.onTertiary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Vou ser operado",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.tertiary
                )
                if (date != null) {
                    Text(
                        text = date.toDisplayDate(),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onTertiaryContainer
                    )
                    Text(
                        text = countdownText(date.daysFromToday()),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onTertiaryContainer
                    )
                } else {
                    Text(
                        text = "Tem uma cirurgia marcada?",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onTertiaryContainer
                    )
                    Text(
                        text = "Registe a data e siga o guia passo a passo",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onTertiaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun ModuleTile(
    title: String,
    subtitle: String,
    iconRes: Int,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxHeight()
            .bounceClick(onClickLabel = title, onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .background(container, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = content,
                    modifier = Modifier.size(38.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun EmergencyBar(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .bounceClick(onClickLabel = "Abrir contactos de ajuda e emergência", onClick = onClick),
        color = colors.errorContainer,
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(colors.error, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.outline_phone_24),
                    contentDescription = null,
                    tint = colors.onError,
                    modifier = Modifier.size(30.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Preciso de ajuda",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onErrorContainer
                )
                Text(
                    text = "112 · Bombeiros · Polícia · SNS 24 · Intoxicações",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onErrorContainer
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onErrorContainer
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeViewPreview() {
    VitaCareTheme {
        HomeView()
    }
}
