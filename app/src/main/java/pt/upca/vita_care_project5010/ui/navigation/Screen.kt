package pt.upca.vita_care_project5010.ui.navigation

import pt.upca.vita_care_project5010.encodeURL

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Home : Screen("home")
    object Identity : Screen("identity")
    object Questions : Screen("questions")
    object Unit : Screen("unit")
    object Contacts : Screen("contacts")
    object Communication : Screen("communication")
    object Meds : Screen("meds")
    object Add : Screen("add")
    object AddName : Screen("addname/{medicationId}") {
        fun createRoute(medicationId: String): String {
            return "addname/${medicationId.encodeURL()}"
        }
    }
    object Alert : Screen("alert/{medName}/{duplicateIng}") {
        fun createRoute(medName: String, duplicateIng: String): String {
            return "alert/${medName.encodeURL()}/${duplicateIng.encodeURL()}"
        }
    }
    object MedDetail : Screen("med/{id}") {
        fun createRoute(id: String): String {
            return "med/${id.encodeURL()}"
        }
    }
    object Remind : Screen("remind/{id}") {
        fun createRoute(id: String): String {
            return "remind/${id.encodeURL()}"
        }
    }
    object MedErrors : Screen("mederrors")
    object Settings : Screen("settings")
}
