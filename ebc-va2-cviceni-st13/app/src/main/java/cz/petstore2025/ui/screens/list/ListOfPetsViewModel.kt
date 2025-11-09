package cz.petstore2025.ui.screens.list

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.petstore2025.R
import cz.petstore2025.communication.CommunicationResult
import cz.petstore2025.communication.IPetsRemoteRepository
import cz.petstore2025.model.Pet
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class ListOfPetsViewModel @Inject constructor(
    private val petsRemoteRepository: IPetsRemoteRepository
) : ViewModel() {

    private val _uiState: MutableStateFlow<ListOfPetsScreenUIState> = MutableStateFlow(value = ListOfPetsScreenUIState())
    val uiState: StateFlow<ListOfPetsScreenUIState> get() = _uiState

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private var masterPetList: List<Pet> = emptyList()

    fun loadPets() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true) }

            // ZMENA: Pouzijeme status z UI state
            val statusToLoad = _uiState.value.selectedStatus

            val result = withContext(Dispatchers.IO){
                petsRemoteRepository.findByStatus(statusToLoad) // Pouzitie premennej
            }

            when(result){
                is CommunicationResult.ConnectionError -> {
                    _uiState.update {
                        it.copy(
                            loading = false,
                            pets = emptyList(), // Vymazeme stary zoznam
                            error = ListOfPetsScreenError(R.string.no_internet_connection)
                        )
                    }
                }
                is CommunicationResult.Error -> {
                    _uiState.update {
                        it.copy(
                            loading = false,
                            pets = emptyList(),
                            error = ListOfPetsScreenError(R.string.failed_to_load_pets)
                        )
                    }
                }
                is CommunicationResult.Exception -> {
                    _uiState.update {
                        it.copy(
                            loading = false,
                            pets = emptyList(),
                            error = ListOfPetsScreenError(R.string.exception)
                        )
                    }
                }
                is CommunicationResult.Success -> {
                    masterPetList = result.data
                    _uiState.update {
                        it.copy(
                            loading = false,
                            pets = masterPetList,
                            error = null
                        )
                    }
                    // Po uspesnom nacteni este raz prefiltrujeme podla aktualneho searchQuery
                    onSearchQueryChanged(_searchQuery.value)
                }
            }
        }
    }

    // PRIDANE: Nova funkcia pre zmenu statusu
    fun onStatusSelected(newStatus: String) {
        // Ak uz je vybrany, nerobime nic
        if (newStatus == _uiState.value.selectedStatus) return

        // Aktualizujeme stav a hned volame loadPets
        _uiState.update { it.copy(selectedStatus = newStatus) }
        onSearchQueryChanged("") // Vyresetujeme search
        loadPets() // Znovu nacteme data s novym statusom
    }

    fun onSearchQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery

        val filteredList = if (newQuery.isBlank()) {
            masterPetList
        } else {
            masterPetList.filter { pet ->
                pet.name?.contains(newQuery, ignoreCase = true) == true
            }
        }

        _uiState.update { it.copy(pets = filteredList) }
    }
}