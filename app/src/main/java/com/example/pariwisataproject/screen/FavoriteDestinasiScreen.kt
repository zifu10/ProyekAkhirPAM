package com.example.pariwisataproject.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pariwisataproject.core.components.PlaceItem
import com.example.pariwisataproject.core.model.Destinasi
import com.example.pariwisataproject.viewmodel.DestinasiViewModel
import com.example.pariwisataproject.viewmodel.FavoriteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoriteDestinasiScreen(
    onBack: () -> Unit = {}
) {
    val destinasiVM: DestinasiViewModel = viewModel()
    val favoriteVM: FavoriteViewModel = viewModel()

    val allDestinations by destinasiVM.destinations.collectAsState()
    val favoriteIds by favoriteVM.favoriteIds.collectAsState()

    // Filter destinasi yang ada di favorite
    val favoritesList: List<Destinasi> = allDestinations.filter { favoriteIds.contains(it.id) }

    LaunchedEffect(Unit) {
        destinasiVM.loadDestinations()
        favoriteVM.loadFavorites()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Destinasi Favorit") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {

            // Jika kosong
            if (favoritesList.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada destinasi favorit.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            // Jika ada favorit → tampilkan list-nya
            else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(favoritesList) { place ->
                        PlaceItem(
                            place = place,
                            onClick = { /* Tidak ada detail, biarkan kosong */ },
                            showBookmark = false
                        )
                    }
                }
            }
        }
    }
}
