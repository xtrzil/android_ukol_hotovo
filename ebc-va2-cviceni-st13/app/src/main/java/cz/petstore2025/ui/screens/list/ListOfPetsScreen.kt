package cz.petstore2025.ui.screens.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape // Import zustava
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check // Import zustava
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip // Import zustava
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip // Import zustava
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import coil.compose.AsyncImage
import cz.petstore2025.R
import cz.petstore2025.model.Pet
import cz.petstore2025.navigation.INavigationRouter
import cz.petstore2025.ui.elements.BaseScreen
import cz.petstore2025.ui.elements.PlaceholderScreenContent
import cz.petstore2025.ui.theme.basicMargin
import cz.petstore2025.ui.theme.halfMargin


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListOfPetsScreen(
    navigation: INavigationRouter,
    viewModel: ListOfPetsViewModel = hiltViewModel()
){
    // ... (Tato cast sa nemeni) ...
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.loadPets()
        }
    }

    BaseScreen(
        topBarText = stringResource(R.string.list_of_pets),
        showLoading = state.loading,
        placeholderScreenContent = if (state.error != null) {
            PlaceholderScreenContent(
                image = R.drawable.placeholder_error,
                title = stringResource(R.string.failed_to_load_pets),
                text = stringResource(state.error!!.communicationError)
            )
        } else null,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navigation.navigateToAddPetScreen() },
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Pet"
                )
            }
        }
    ) {
        ListOfPetsScreenContent(
            paddingValues = it,
            navigation = navigation,
            pets = state.pets,
            searchQuery = searchQuery,
            onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
            selectedStatus = state.selectedStatus,
            onStatusSelected = { viewModel.onStatusSelected(it) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListOfPetsScreenContent(
    paddingValues: PaddingValues,
    navigation: INavigationRouter,
    pets: List<Pet>?,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    selectedStatus: String,
    onStatusSelected: (String) -> Unit
){
    // ... (Tato cast sa nemeni, obsahuje fajfky) ...
    Column(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChanged,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = basicMargin(), vertical = halfMargin()),
            label = { Text("Search by name...") },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search")
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChanged("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = basicMargin()),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            val availableSelected = selectedStatus == "available"
            FilterChip(
                selected = availableSelected,
                onClick = { onStatusSelected("available") },
                label = { Text("Available") },
                leadingIcon = {
                    if (availableSelected) {
                        Icon(Icons.Default.Check, contentDescription = "Selected")
                    }
                }
            )
            val pendingSelected = selectedStatus == "pending"
            FilterChip(
                selected = pendingSelected,
                onClick = { onStatusSelected("pending") },
                label = { Text("Pending") },
                leadingIcon = {
                    if (pendingSelected) {
                        Icon(Icons.Default.Check, contentDescription = "Selected")
                    }
                }
            )
            val soldSelected = selectedStatus == "sold"
            FilterChip(
                selected = soldSelected,
                onClick = { onStatusSelected("sold") },
                label = { Text("Sold") },
                leadingIcon = {
                    if (soldSelected) {
                        Icon(Icons.Default.Check, contentDescription = "Selected")
                    }
                }
            )
        }

        pets?.let { petsList ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = halfMargin())
            ) {
                items(items = petsList){
                    PetRow(
                        pet = it
                    ) {
                        it.id?.let { id ->
                            navigation.navigateToPetDetailScreen(id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PetRow(
    pet: Pet,
    onClick: () -> Unit
){
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = basicMargin(), vertical = halfMargin())
            .clickable {
                onClick()
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(basicMargin()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ZMENA: Vracime sa k povodnej, jednoduchsej logike
            // Tato ikona bude teraz vzdy cierna, kvoli tintu v XML
            val placeholderIcon = painterResource(id = R.drawable.baseline_pets_24)

            AsyncImage(
                model = pet.photoUrls?.firstOrNull(),
                contentDescription = pet.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape),
                placeholder = placeholderIcon, // Cierna packa
                error = placeholderIcon, // Cierna packa
                fallback = placeholderIcon // Cierna packa (pre pripad null)
            )

            Spacer(modifier = Modifier.width(basicMargin()))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (pet.name.isNullOrBlank() || pet.name == "string") "Unnamed Pet" else pet.name,
                    style = MaterialTheme.typography.titleLarge
                )
                pet.status?.let {
                    Text(text = "Status: $it", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

// Funkcia PurpleIconPlaceholder() bola odstranena