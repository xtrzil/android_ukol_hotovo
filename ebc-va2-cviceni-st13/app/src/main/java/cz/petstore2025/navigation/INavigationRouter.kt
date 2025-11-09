package cz.petstore2025.navigation

import androidx.navigation.NavController

interface INavigationRouter {
    fun getNavController(): NavController
    fun returnBack()
    fun navigateToPetDetailScreen(petId: Long)
    // PRIDAT
    fun navigateToPetListScreen()
    // PRIDAT
    fun navigateToAddPetScreen()
}