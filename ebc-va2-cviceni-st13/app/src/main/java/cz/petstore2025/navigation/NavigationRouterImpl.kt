package cz.petstore2025.navigation

import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController

class NavigationRouterImpl(private val navController: NavController) : INavigationRouter {

    override fun getNavController(): NavController = navController

    override fun returnBack() {
        navController.popBackStack()
    }

    override fun navigateToPetDetailScreen(petId: Long) {
        navController.navigate(PetDetailDestination(petId))
    }
    // PRIDAT
    override fun navigateToPetListScreen() {
        navController.navigate(Destination.ListOfPetsScreen.route) {
            // Vycistime back stack az po login obrazovku (vcetne)
            popUpTo(Destination.LoginScreen.route) {
                inclusive = true
            }
            // Zajistime, ze se nam obrazovka nespusti vickrat
            launchSingleTop = true
        }
    }
    // PRIDAT
    override fun navigateToAddPetScreen() {
        navController.navigate(Destination.AddPetScreen.route)
    }
}