package com.example.pariwisataproject.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pariwisataproject.viewmodel.HomeViewModel
import com.example.pariwisataproject.core.components.PlaceCard
import com.example.pariwisataproject.core.components.PostPreviewCard
import com.example.pariwisataproject.core.model.Post
import com.example.pariwisataproject.core.repository.PostRepository

@Composable
fun HomeScreen(
    onProfileClick: () -> Unit,
    onSeeAllDestinations: () -> Unit,
    onCommunityClick: () -> Unit,
    onSeeFavorites: () -> Unit
) {
    val vm: HomeViewModel = viewModel()

    val username by vm.username.collectAsState()
    val photoUrl by vm.profilePicture.collectAsState()
    val recommendations by vm.recommendations.collectAsState()
    val favoritePlaces by vm.favoritePlaces.collectAsState()

    // 🔄 Refresh favorit dan Photo Profile saat screen dibuka
    LaunchedEffect(Unit) {
        vm.refreshUserProfile()
        vm.loadFavoritePreview()
    }

    // Preview komunitas
    var previewPosts by remember { mutableStateOf<List<Post>>(emptyList()) }
    val postRepo = remember { PostRepository() }

    LaunchedEffect(Unit) {
        previewPosts = postRepo.getAllPosts().take(3)
    }

    // =======================================
    //              SCROLLABLE HOME
    // =======================================
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // ================= HEADER =================
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Hi, $username 👋",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "Temukan destinasi wisata terbaik!",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                AsyncImage(
                    model = photoUrl ?: "",
                    contentDescription = "",
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onProfileClick() }
                )
            }
        }

        // ================= FAVORITE PREVIEW =================
        if (favoritePlaces.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Favorit Kamu",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Lihat Semua →",
                        modifier = Modifier.clickable { onSeeFavorites() }
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(favoritePlaces) { place ->
                        PlaceCard(destinasi = place) {}
                    }
                }
            }
        }

        // ================= REKOMENDASI =================
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Rekomendasi",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Lihat Semua →",
                    modifier = Modifier.clickable { onSeeAllDestinations() }
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(recommendations) { place ->
                    PlaceCard(destinasi = place) {}
                }
            }
        }

        // ================= POST KOMUNITAS =================
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Postingan Komunitas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Lihat Semua →",
                    modifier = Modifier.clickable { onCommunityClick() }
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(previewPosts) { post ->
                    PostPreviewCard(post)
                }
            }
        }
    }
}
