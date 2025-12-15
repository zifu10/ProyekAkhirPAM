package com.example.pariwisataproject.screen

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pariwisataproject.viewmodel.PostViewModel
import kotlinx.coroutines.launch
import java.io.InputStream

fun Bitmap.toByteArray(): ByteArray {
    val stream = java.io.ByteArrayOutputStream()
    this.compress(Bitmap.CompressFormat.JPEG, 90, stream)
    return stream.toByteArray()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    onBack: () -> Unit
) {
    val vm: PostViewModel = viewModel()

    var content by remember { mutableStateOf("") }

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageBytes by remember { mutableStateOf<ByteArray?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val context = LocalContext.current

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Gallery launcher
    val pickImageLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                previewBitmap = null
                val input: InputStream? = context.contentResolver.openInputStream(uri)
                selectedImageBytes = input?.readBytes()
            }
        }

    // Camera launcher
    val takePictureLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            if (bitmap != null) {
                previewBitmap = bitmap
                selectedImageUri = null
                selectedImageBytes = bitmap.toByteArray()
            }
        }

    val loading by vm.loading.collectAsState()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Buat Postingan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {

            Column {

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Apa yang ingin kamu bagikan?") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(16.dp))

                // GALLERY button
                Button(
                    onClick = { pickImageLauncher.launch("image/*") },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Pilih dari Galeri") }

                Spacer(Modifier.height(8.dp))

                // CAMERA button
                Button(
                    onClick = { takePictureLauncher.launch() },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Ambil Foto dengan Kamera") }

                Spacer(Modifier.height(16.dp))

                // Preview IMAGE
                when {
                    previewBitmap != null -> {
                        Image(
                            bitmap = previewBitmap!!.asImageBitmap(),
                            contentDescription = "Preview Kamera",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                                .background(
                                    MaterialTheme.colorScheme.surface,
                                    RoundedCornerShape(8.dp)
                                )
                        )
                    }

                    selectedImageUri != null -> {
                        AsyncImage(
                            model = selectedImageUri,
                            contentDescription = "Preview Gallery",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(240.dp)
                                .background(
                                    MaterialTheme.colorScheme.surface,
                                    RoundedCornerShape(8.dp)
                                )
                        )
                    }
                }
            }

            // POST button
            Button(
                onClick = {
                    if (content.isBlank()) {
                        scope.launch { snackbarHostState.showSnackbar("Konten tidak boleh kosong") }
                        return@Button
                    }
                    if (selectedImageBytes == null) {
                        scope.launch { snackbarHostState.showSnackbar("Foto wajib diunggah") }
                        return@Button
                    }

                    vm.createPost(
                        content = content,
                        imageBytes = selectedImageBytes!!,
                        onSuccess = { onBack() },
                        onError = { msg ->
                            scope.launch { snackbarHostState.showSnackbar(msg ?: "Error") }
                        }
                    )
                },
                enabled = !loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (loading) "Mengunggah..." else "Posting")
            }
        }
    }
}
