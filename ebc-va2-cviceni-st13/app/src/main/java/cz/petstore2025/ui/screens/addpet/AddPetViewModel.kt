package cz.petstore2025.ui.screens.addpet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.petstore2025.R
import cz.petstore2025.communication.CommunicationResult
import cz.petstore2025.communication.IPetsRemoteRepository
import cz.petstore2025.model.Category
import cz.petstore2025.model.Pet
import cz.petstore2025.model.Tag
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class AddPetViewModel @Inject constructor(
    private val petsRemoteRepository: IPetsRemoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddPetUiState()) // Pouziti noveho UI state
    val uiState: StateFlow<AddPetUiState> = _uiState

    // ZMENA: Upravena funkce addPet pro validaci
    fun addPet(name: String, status: String, photoUrl: String, categoryName: String, tagsString: String) {
        // 1. Validace
        val isNameValid = name.isNotBlank()
        val isStatusValid = status.isNotBlank()
        val isCategoryValid = categoryName.isNotBlank()
        val isTagsValid = tagsString.isNotBlank()

        // Kontrola, zda jsou vsechna povinna pole validni
        val isFormValid = isNameValid && isStatusValid && isCategoryValid && isTagsValid

        if (!isFormValid) {
            // Pokud formular neni validni, nastavime chybove stavy
            _uiState.update {
                it.copy(
                    isNameError = !isNameValid,
                    isStatusError = !isStatusValid,
                    isCategoryError = !isCategoryValid,
                    isTagsError = !isTagsValid,
                    snackbarMessage = R.string.validation_error_empty // Chybova hlaska
                )
            }
            return // Ukoncime funkci
        }

        // 2. Pokud je validace OK, pokracujeme s volanim API
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) } // Zapneme loading

            val category = Category(name = categoryName.trim())
            val tags = tagsString.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { Tag(name = it) }

            val newPet = Pet(
                name = name,
                status = status,
                photoUrls = if (photoUrl.isNotBlank()) listOf(photoUrl) else emptyList(),
                category = category,
                tags = tags
            )

            val result = withContext(Dispatchers.IO) {
                petsRemoteRepository.addPet(newPet)
            }

            when (result) {
                is CommunicationResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isPetAdded = true, // Signal pro UI, ze je hotovo
                            snackbarMessage = R.string.add_pet_success // Hlaska o uspechu
                        )
                    }
                }
                is CommunicationResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, snackbarMessage = R.string.failed_to_load_pet) }
                }
                is CommunicationResult.ConnectionError -> {
                    _uiState.update { it.copy(isLoading = false, snackbarMessage = R.string.no_internet_connection) }
                }
                is CommunicationResult.Exception -> {
                    _uiState.update { it.copy(isLoading = false, snackbarMessage = R.string.exception) }
                }
            }
        }
    }

    // Funkce pro resetovani stavu snackbaru
    fun resetSnackbarMessage() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    // Funkce pro kompletni reset stavu (po uspesnem pridani)
    fun resetState() {
        _uiState.value = AddPetUiState()
    }
}