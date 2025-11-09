package cz.petstore2025.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.petstore2025.R
import cz.petstore2025.communication.CommunicationResult
import cz.petstore2025.communication.IPetsRemoteRepository
import cz.petstore2025.ui.screens.list.ListOfPetsScreenError
import cz.petstore2025.ui.screens.list.ListOfPetsScreenUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update // PRIDAT IMPORT
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import cz.petstore2025.communication.IStoreRemoteRepository // PRIDAT IMPORT
import cz.petstore2025.model.Order // PRIDAT IMPORT
import java.time.Instant // PRIDAT IMPORT

@HiltViewModel
class PetDetailScreenViewModel @Inject constructor(
    private val petsRemoteRepository: IPetsRemoteRepository,
    private val storeRemoteRepository: IStoreRemoteRepository // PRIDAT ZAVISLOST
) : ViewModel() {

    private val _uiState: MutableStateFlow<PetDetailScreenUIState> = MutableStateFlow(value = PetDetailScreenUIState())
    val uiState: StateFlow<PetDetailScreenUIState> get() = _uiState

    fun loadPetDetail(petId: Long){
        viewModelScope.launch {

            _uiState.update { it.copy(loading = true) } // Zapneme loading pri starte

            val result = withContext(Dispatchers.IO){
                petsRemoteRepository.findPetById(petId)
            }


            when(result){
                is CommunicationResult.ConnectionError -> {
                    _uiState.value = _uiState.value.copy(
                        loading = false, // Vypneme loading i pri chybe
                        error = R.string.no_internet_connection
                    )
                }
                is CommunicationResult.Error -> {
                    _uiState.value = _uiState.value.copy(
                        loading = false, // Vypneme loading i pri chybe
                        error = R.string.failed_to_load_pets
                    )
                }
                is CommunicationResult.Exception -> {
                    _uiState.value = _uiState.value.copy(
                        loading = false, // Vypneme loading i pri chybe
                        error = R.string.exception
                    )
                }
                is CommunicationResult.Success -> {
                    _uiState.value = _uiState.value.copy(
                        loading = false,
                        pet = result.data
                    )
                }
            }
        }
    }

    // PRIDAT CELU TUTO FUNKCI
    fun deletePet() {
        val petId = _uiState.value.pet?.id ?: return // Bezpecnostna kontrola

        viewModelScope.launch {
            _uiState.update { it.copy(loading = true) } // Zobrazime loading
            val result = withContext(Dispatchers.IO) {
                petsRemoteRepository.deletePet(petId)
            }

            when (result) {
                is CommunicationResult.Success -> {
                    // Signalizujeme UI, ze mazlicek byl smazan
                    _uiState.update { it.copy(loading = false, petDeleted = true) }
                }
                // V pripade chyby mazani zobrazime hlasku (idealne cez Snackbar, tu pouzijeme error state)
                is CommunicationResult.Error -> {
                    _uiState.update { it.copy(loading = false, error = R.string.something_went_wrong) }
                }
                is CommunicationResult.ConnectionError -> {
                    _uiState.update { it.copy(loading = false, error = R.string.no_internet_connection) }
                }
                is CommunicationResult.Exception -> {
                    _uiState.update { it.copy(loading = false, error = R.string.exception) }
                }
            }
        }
    }
    // PRIDAT CELU TUTO FUNKCIU
    fun placeOrder(quantity: Int) {
        val petId = _uiState.value.pet?.id ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, error = null) }

            // Vytvorime objednavku, zvysok atributov vyplnime automaticky
            val order = Order(
                petId = petId,
                quantity = quantity,
                shipDate = Instant.now().toString(), // ISO-8601 format
                status = "placed",
                complete = false
            )

            val result = withContext(Dispatchers.IO) {
                storeRemoteRepository.placeOrder(order)
            }

            when (result) {
                is CommunicationResult.Success -> {
                    _uiState.update { it.copy(loading = false, orderPlaced = true) }
                }
                is CommunicationResult.Error -> {
                    _uiState.update { it.copy(loading = false, error = R.string.something_went_wrong) }
                }
                is CommunicationResult.ConnectionError -> {
                    _uiState.update { it.copy(loading = false, error = R.string.no_internet_connection) }
                }
                is CommunicationResult.Exception -> {
                    _uiState.update { it.copy(loading = false, error = R.string.exception) }
                }
            }
        }
    }

    // PRIDAT: Funkcia na resetovanie stavu (aby sa snackbar zobrazil len raz)
    fun resetOrderPlacedStatus() {
        _uiState.update { it.copy(orderPlaced = false) }
    }

    // PRIDAT: Funkcia na resetovanie erroru
    fun resetErrorStatus() {
        _uiState.update { it.copy(error = null) }
    }
}