package cz.petstore2025.ui.screens.addpet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.petstore2025.R
import cz.petstore2025.navigation.INavigationRouter
import cz.petstore2025.ui.elements.BaseScreen
import cz.petstore2025.ui.theme.basicMargin
import kotlinx.coroutines.delay

@Composable
fun AddPetScreen(
    navigation: INavigationRouter,
    viewModel: AddPetViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    var name by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("available") }
    var photoUrl by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("") }

    // ZMENA: Upraveny LaunchedEffect pro snackbary a navigaci
    LaunchedEffect(state.snackbarMessage, state.isPetAdded) {
        // Zobrazeni snackbaru (pro chybu i uspech)
        state.snackbarMessage?.let {
            val message = context.getString(it)
            snackbarHostState.showSnackbar(message = message)
            viewModel.resetSnackbarMessage() // Resetujeme, aby se nezobrazil znovu
        }

        // Navigace zpet po uspechu
        if (state.isPetAdded) {
            delay(500) // Pockame chvili, aby si uzivatel stihl precist snackbar
            navigation.returnBack()
            viewModel.resetState() // Resetujeme cely stav
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        BaseScreen(
            topBarText = stringResource(R.string.add_pet_title),
            onBackClick = { navigation.returnBack() },
            showLoading = state.isLoading, // Pripojeni na state
            content = { basePaddingValues ->
                AddPetScreenContent(
                    paddingValues = PaddingValues(
                        top = basePaddingValues.calculateTopPadding(),
                        bottom = basePaddingValues.calculateBottomPadding(),
                        start = paddingValues.calculateLeftPadding(androidx.compose.ui.unit.LayoutDirection.Ltr),
                        end = paddingValues.calculateRightPadding(androidx.compose.ui.unit.LayoutDirection.Ltr)
                    ),
                    name = name,
                    status = status,
                    photoUrl = photoUrl,
                    category = category,
                    tags = tags,
                    onNameChange = { name = it },
                    onStatusChange = { status = it },
                    onPhotoUrlChange = { photoUrl = it },
                    onCategoryChange = { category = it },
                    onTagsChange = { tags = it },
                    onSubmitClick = {
                        viewModel.addPet(name, status, photoUrl, category, tags)
                    },
                    isLoading = state.isLoading,
                    // Predavame chybove stavy
                    isNameError = state.isNameError,
                    isStatusError = state.isStatusError,
                    isCategoryError = state.isCategoryError,
                    isTagsError = state.isTagsError
                )
            }
        )
    }
}

@Composable
fun AddPetScreenContent(
    paddingValues: PaddingValues,
    name: String,
    status: String,
    photoUrl: String,
    category: String,
    tags: String,
    onNameChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onPhotoUrlChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onTagsChange: (String) -> Unit,
    onSubmitClick: () -> Unit,
    isLoading: Boolean,
    // Parametry pro validaci
    isNameError: Boolean,
    isStatusError: Boolean,
    isCategoryError: Boolean,
    isTagsError: Boolean
) {
    Column(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(basicMargin())
    ) {
        Text(
            text = stringResource(R.string.add_pet_details),
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(basicMargin()))

        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.pet_name_required)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = isNameError // Zcervenani pole
        )
        Spacer(modifier = Modifier.height(basicMargin()))

        OutlinedTextField(
            value = status,
            onValueChange = onStatusChange,
            label = { Text(stringResource(R.string.status_required)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = isStatusError // Zcervenani pole
        )
        Spacer(modifier = Modifier.height(basicMargin()))

        OutlinedTextField(
            value = category,
            onValueChange = onCategoryChange,
            label = { Text(stringResource(R.string.category_required)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = isCategoryError // Zcervenani pole
        )
        Spacer(modifier = Modifier.height(basicMargin()))

        OutlinedTextField(
            value = tags,
            onValueChange = onTagsChange,
            label = { Text(stringResource(R.string.tags_required)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = isTagsError // Zcervenani pole
        )
        Spacer(modifier = Modifier.height(basicMargin()))

        // URL fotky neni povinne
        OutlinedTextField(
            value = photoUrl,
            onValueChange = onPhotoUrlChange,
            label = { Text(stringResource(R.string.photo_url)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = false
        )
        Spacer(modifier = Modifier.height(basicMargin()))

        Button(
            onClick = onSubmitClick,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(stringResource(R.string.add_pet_button))
            }
        }
    }
}