package pt.upca.vita_care_project5010.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import pt.upca.vita_care_project5010.R
import pt.upca.vita_care_project5010.ui.navigation.Screen

data class BottomNavItem(
    val title: String,
    val iconRes: Int,
    val route: String
)

@Composable
fun MyBottomBar(navController: NavController) {
    val items = listOf(
        BottomNavItem("Início", R.drawable.ic_home, Screen.Home.route),
        BottomNavItem("Remédio", R.drawable.ic_med, Screen.Meds.route),
        BottomNavItem("Pergunta", R.drawable.ic_question, Screen.Questions.route),
        BottomNavItem("Unidade", R.drawable.ic_unit, Screen.Unit.route),
        BottomNavItem("Ajuda", R.drawable.ic_help, Screen.Contacts.route)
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
                icon = {
                    Icon(
                        painter = painterResource(id = item.iconRes),
                        contentDescription = item.title,
                        modifier = Modifier.size(24.dp)
                    )
                },
                label = { Text(item.title, fontSize = 16.sp, maxLines = 1, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) }
            )
        }
    }
}
