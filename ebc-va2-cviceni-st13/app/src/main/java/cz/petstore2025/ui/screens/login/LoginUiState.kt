package cz.petstore2025.ui.screens.login


// Pomocny sealed class pro UI state
sealed class LoginUiState {
    object Default : LoginUiState()
    object Loading : LoginUiState()
    object LoginSuccess : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}