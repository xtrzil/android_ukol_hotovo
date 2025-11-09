package cz.petstore2025.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.petstore2025.R
import cz.petstore2025.communication.CommunicationResult
import cz.petstore2025.communication.IPetsRemoteRepository
import cz.petstore2025.datastore.IDataStoreRepository
import cz.petstore2025.extensions.isValidEmail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val petsRemoteRepository: IPetsRemoteRepository,
    private val dataStoreRepository: IDataStoreRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Default)
    val uiState: StateFlow<LoginUiState> = _uiState

    fun login(username: String, password: String) {
        // Jednoducha validace, muzes pouzit i ty z extensions
        if (username.isBlank() || password.isBlank()) {
            _uiState.value = LoginUiState.Error("Email and password cannot be empty")
            return
        }

        _uiState.value = LoginUiState.Loading
        viewModelScope.launch {
            when (val result = petsRemoteRepository.loginUser(username, password)) {
                is CommunicationResult.Success -> {
                    dataStoreRepository.setLoginSuccessful() // Ulozime uspech
                    _uiState.value = LoginUiState.LoginSuccess
                }
                is CommunicationResult.Error -> {
                    // Zobrazime chybovou hlasku z R.strings
                    _uiState.value = LoginUiState.Error("Login failed")
                }
                is CommunicationResult.ConnectionError -> {
                    _uiState.value = LoginUiState.Error("Connection error")
                }
                is CommunicationResult.Exception -> {
                    _uiState.value = LoginUiState.Error("An exception occurred")
                }
            }
        }
    }

    fun resetError() {
        _uiState.update {
            if (it is LoginUiState.Error) LoginUiState.Default else it
        }
    }
}