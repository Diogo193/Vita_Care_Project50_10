package pt.upca.vita_care_project5010.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import pt.upca.vita_care_project5010.ui.navigation.Screen

data class BottomNavItem(
    val title: String,
    val iconText: String,
    val route: String
)

@Composable
fun MyBottomBar(navController: NavController) {
    val items = listOf(
        BottomNavItem("Início", "🏠", Screen.Home.route),
        BottomNavItem("Remédio", "💊", Screen.Meds.route),
        BottomNavItem("Pergunta", "❓", Screen.Questions.route),
        BottomNavItem("Unidade", "🏥", Screen.Unit.route),
        BottomNavItem("Ajuda", "🚨", Screen.Contacts.route)
    )

    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    NavigationBar(modifier = Modifier.heightIn(min = 64.dp)) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationBarItem(
                selected = selected,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Text(item.iconText, fontSize = 22.sp) },
                label = { Text(item.title, fontSize = 14.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) }
            )
        }
    }
}
