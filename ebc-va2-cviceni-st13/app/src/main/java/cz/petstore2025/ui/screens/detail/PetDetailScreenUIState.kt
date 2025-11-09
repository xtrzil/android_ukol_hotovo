package cz.petstore2025.ui.screens.detail

import cz.petstore2025.model.Pet
import cz.petstore2025.ui.screens.list.ListOfPetsScreenError
import java.io.Serializable

data class PetDetailScreenUIState(
    var loading: Boolean = true,
    var pet: Pet? = null,
    var error: Int? = null,
    var petDeleted: Boolean = false, // PRIDAT TENTO RIADOK
    var orderPlaced: Boolean = false // PRIDAT TENTO RIADOK
)