package pt.upca.vita_care_project5010.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import pt.upca.vita_care_project5010.decodeURL
import pt.upca.vita_care_project5010.ui.screens.communication.CommunicationView
import pt.upca.vita_care_project5010.ui.screens.contacts.ContactsView
import pt.upca.vita_care_project5010.ui.screens.home.HomeView
import pt.upca.vita_care_project5010.ui.screens.identity.IdentityView
import pt.upca.vita_care_project5010.ui.screens.medication.MedsView
import pt.upca.vita_care_project5010.ui.screens.medication.add.AddNameView
import pt.upca.vita_care_project5010.ui.screens.medication.add.AddView
import pt.upca.vita_care_project5010.ui.screens.medication.add.AlertView
import pt.upca.vita_care_project5010.ui.screens.medication.detail.MedDetailView
import pt.upca.vita_care_project5010.ui.screens.medication.errors.MedErrorsView
import pt.upca.vita_care_project5010.ui.screens.medication.remind.RemindView
import pt.upca.vita_care_project5010.ui.screens.questions.QuestionsView
import pt.upca.vita_care_project5010.ui.screens.settings.SettingsView
import pt.upca.vita_care_project5010.ui.screens.unit.UnitView
import pt.upca.vita_care_project5010.ui.screens.welcome.WelcomeView

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Welcome.route) {
            WelcomeView(navController = navController)
        }
        composable(Screen.Home.route) {
            HomeView(navController = navController)
        }
        composable(Screen.Identity.route) {
            IdentityView(navController = navController)
        }
        composable(Screen.Questions.route) {
            QuestionsView(navController = navController)
        }
        composable(Screen.Unit.route) {
            UnitView(navController = navController)
        }
        composable(Screen.Contacts.route) {
            ContactsView(navController = navController)
        }
        composable(Screen.Communication.route) {
            CommunicationView(navController = navController)
        }
        composable(Screen.Meds.route) {
            MedsView(navController = navController)
        }
        composable(Screen.Add.route) {
            AddView(navController = navController)
        }
        composable(Screen.AddName.route) { backStackEntry ->
            val medicationId = backStackEntry.arguments?.getString("medicationId")?.decodeURL() ?: ""
            AddNameView(medicationId = medicationId, navController = navController)
        }
        composable(Screen.Alert.route) { backStackEntry ->
            val medName = backStackEntry.arguments?.getString("medName")?.decodeURL() ?: ""
            val duplicateIng = backStackEntry.arguments?.getString("duplicateIng")?.decodeURL() ?: ""
            AlertView(medName = medName, duplicateIngredient = duplicateIng, navController = navController)
        }
        composable(Screen.MedDetail.route) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.decodeURL() ?: ""
            MedDetailView(medId = id, navController = navController)
        }
        composable(Screen.Remind.route) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.decodeURL() ?: ""
            RemindView(userMedId = id, navController = navController)
        }
        composable(Screen.MedErrors.route) {
            MedErrorsView(navController = navController)
        }
        composable(Screen.Settings.route) {
            SettingsView(navController = navController)
        }
    }
}
