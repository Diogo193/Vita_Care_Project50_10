package upca.example.vitacare.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import upca.example.vitacare.R
import upca.example.vitacare.Screen
import upca.example.vitacare.ui.theme.VitaCareTheme

data class BottomBarItem(
    val icon: Int,
    val label: String,
    val route: String
)

@Composable
fun MyBottomBar(
    navController: NavController = rememberNavController(),
    currentRoute: String = Screen.Home.route
) {
    val items = listOf(
        BottomBarItem(R.drawable.house_solid_full, "Início", Screen.Home.route),
        BottomBarItem(R.drawable.outline_medication_24, "Remédios", Screen.MedicationList.route),
        BottomBarItem(R.drawable.outline_help_outline_24, "Perguntas", Screen.Questions.route),
        BottomBarItem(R.drawable.outline_local_hospital_24, "Unidade", Screen.Unit.route),
        BottomBarItem(R.drawable.outline_phone_24, "Ajuda", Screen.EmergencyContacts.route)
    )

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        items.forEach { item ->
            val isSelected = currentRoute == item.route
            val isHelp = item.route == Screen.EmergencyContacts.route
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (!isSelected) {
                        if (item.route == Screen.Home.route) {
                            // Início: volta à base da pilha
                            navController.popBackStack(Screen.Home.route, inclusive = false)
                        } else {
                            navController.navigate(item.route) {
                                popUpTo(Screen.Home.route) { inclusive = false }
                                launchSingleTop = true
                            }
                        }
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(item.icon),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = if (isHelp) MaterialTheme.colorScheme.onErrorContainer
                    else MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = if (isHelp) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary,
                    indicatorColor = if (isHelp) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = if (isHelp) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = if (isHelp) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MyBottomBarPreview() {
    VitaCareTheme {
        MyBottomBar()
    }
}
