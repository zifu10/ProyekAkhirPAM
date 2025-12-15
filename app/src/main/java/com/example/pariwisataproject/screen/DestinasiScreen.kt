package com.example.pariwisataproject.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.pariwisataproject.core.components.PlaceItem
import com.example.pariwisataproject.core.navigation.AppRoute
import com.example.pariwisataproject.viewmodel.DestinasiViewModel
import com.example.pariwisataproject.viewmodel.FavoriteViewModel
import com.example.pariwisataproject.viewmodel.HomeViewModel

@Composable
fun DestinasiScreen(
    onBack: () -> Unit,
    navController: NavHostController,
    vm: DestinasiViewModel = viewModel()
) {
    val data by vm.destinations.collectAsState()
    val loading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    val favVM: FavoriteViewModel = viewModel()
    val homeVM: HomeViewModel = viewModel()
    val favoriteIds by favVM.favoriteIds.collectAsState()

    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Semua") }

    LaunchedEffect(Unit) {
        vm.loadDestinations()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(AppRoute.ADD_DESTINASI) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Destinasi")
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
        ) {

            // HEADER
            Text(
                text = "Daftar Destinasi",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(16.dp))

            // SEARCH
            OutlinedTextField(
                value = searchText,
                onValueChange = {
                    searchText = it
                    vm.search(it)
                },
                label = { Text("Cari destinasi...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            // FILTER CATEGORY
            val categories = listOf("Semua", "Alam", "Budaya", "Landmark", "Edukasi","Lainnya")

            DropdownMenuCategory(
                selected = selectedCategory,
                items = categories,
                onSelect = {
                    selectedCategory = it
                    if (it == "Semua") vm.loadDestinations()
                    else vm.filter(it)
                }
            )

            Spacer(Modifier.height(20.dp))

            // CONTENT
            when {
                loading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                error != null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error: $error")
                }

                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(data) { place ->
                            PlaceItem(
                                place = place,
                                isFavorite = favoriteIds.contains(place.id),
                                onFavoriteClick = {
                                    favVM.toggleFavorite(place.id) {
                                        homeVM.loadFavoritePreview()
                                    }
                                },
                                onClick = { /* detail */ }
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun DropdownMenuCategory(
    selected: String,
    items: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(selected)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = {
                        expanded = false
                        onSelect(item)
                    }
                )
            }
        }
    }
}
