package com.example.pariwisataproject.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pariwisataproject.viewmodel.PostViewModel
import com.example.pariwisataproject.core.model.Post

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommunityScreen(
    onCreatePost: () -> Unit
) {
    val vm: PostViewModel = viewModel()

    val posts by vm.posts.collectAsState()
    val loading by vm.loading.collectAsState()
    val error by vm.error.collectAsState()

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<Post?>(null) }
    var deletingPost by remember { mutableStateOf<Post?>(null) }

    LaunchedEffect(Unit) {
        vm.loadPosts()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onCreatePost) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Postingan")
            }
        }
    ) { padding ->

        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            when {
                loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))

                error != null -> Text(
                    text = error ?: "Terjadi kesalahan",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.error
                )

                posts.isEmpty() -> Text(
                    text = "Belum ada postingan.",
                    modifier = Modifier.align(Alignment.Center)
                )

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(posts) { post ->
                            PostItem(
                                post = post,
                                onEdit = {
                                    editingPost = it
                                    showEditDialog = true
                                },
                                onDelete = {
                                    deletingPost = it
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // ======= EDIT DIALOG =======
    if (showEditDialog && editingPost != null) {
        EditPostDialog(
            post = editingPost!!,
            onDismiss = { showEditDialog = false },
            onSubmit = { newContent ->
                vm.updatePost(
                    postId = editingPost!!.id,
                    newContent = newContent,
                    onSuccess = { showEditDialog = false },
                    onError = {}
                )
            }
        )
    }

    // ======= DELETE DIALOG =======
    if (showDeleteDialog && deletingPost != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Post") },
            text = { Text("Yakin ingin menghapus postingan ini?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.deletePost(
                            post = deletingPost!!,
                            onSuccess = { showDeleteDialog = false },
                            onError = {}
                        )
                    }
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun PostItem(
    post: Post,
    onEdit: (Post) -> Unit,
    onDelete: (Post) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {

        // Menu titik tiga
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "Menu")
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {
                DropdownMenuItem(
                    text = { Text("Edit Post") },
                    onClick = {
                        menuExpanded = false
                        onEdit(post)
                    }
                )

                DropdownMenuItem(
                    text = { Text("Hapus Post") },
                    onClick = {
                        menuExpanded = false
                        onDelete(post)
                    }
                )
            }
        }

        // Gambar post
        AsyncImage(
            model = post.image_url,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(12.dp))
        )

        Spacer(Modifier.height(8.dp))

        // Isi post
        Text(
            text = post.content,
            style = MaterialTheme.typography.bodyLarge
        )

        post.created_at?.let {
            Spacer(Modifier.height(4.dp))
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
    }
}
