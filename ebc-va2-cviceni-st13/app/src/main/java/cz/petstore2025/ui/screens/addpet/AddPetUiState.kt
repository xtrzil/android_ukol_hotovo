package cz.petstore2025.ui.screens.addpet

// ZMENA: Prepnuto ze sealed class na data class pro lepsi drzeni stavu
data class AddPetUiState(
    val isLoading: Boolean = false,
    val isPetAdded: Boolean = false,
    val snackbarMessage: Int? = null, // ID stringu pro snackbar

    // Stavy pro validaci poli
    val isNameError: Boolean = false,
    val isStatusError: Boolean = false,
    val isCategoryError: Boolean = false,
    val isTagsError: Boolean = false
)