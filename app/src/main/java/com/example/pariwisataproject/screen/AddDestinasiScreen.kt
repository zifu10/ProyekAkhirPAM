package com.example.pariwisataproject.screen

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.pariwisataproject.viewmodel.DestinasiViewModel
import com.example.pariwisataproject.core.supabase
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.util.UUID

@Composable
fun AddDestinasiScreen(
    onBack: () -> Unit,
    vm: DestinasiViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedImageBytes by remember { mutableStateOf<ByteArray?>(null) }

    var uploading by remember { mutableStateOf(false) }
    var showPickerDialog by remember { mutableStateOf(false) }

    val loading by vm.isLoading.collectAsState()

    // ------------------------------
    // PICK FROM GALLERY
    // ------------------------------
    val galleryLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                selectedImageUri = it
                selectedImageBytes = context.contentResolver.openInputStream(it)?.readBytes()
            }
        }

    // ------------------------------
    // CAMERA (SAFE LIKE PROFILE SCREEN)
    // ------------------------------
    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            if (bitmap != null) {
                val out = ByteArrayOutputStream()
                bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, out)

                selectedImageBytes = out.toByteArray()
                selectedImageUri = null
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Tambah Destinasi",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nama Destinasi") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Deskripsi") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = { showPickerDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Pilih Foto (Kamera / Galeri)")
        }

        // ------------------------------
        // PREVIEW IMAGE (URI ATAU BYTEARRAY)
        // ------------------------------
        when {
            selectedImageUri != null -> {
                Spacer(Modifier.height(12.dp))
                Image(
                    painter = rememberAsyncImagePainter(selectedImageUri),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )
            }

            selectedImageBytes != null -> {
                Spacer(Modifier.height(12.dp))
                val bitmap = remember(selectedImageBytes) {
                    BitmapFactory.decodeByteArray(
                        selectedImageBytes, 0, selectedImageBytes!!.size
                    )
                }
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = location,
            onValueChange = { location = it },
            label = { Text("Lokasi") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Kategori") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                scope.launch {
                    if (selectedImageBytes == null) {
                        println("Foto belum dipilih")
                        return@launch
                    }

                    uploading = true

                    try {
                        val fileName = "destinasi_${UUID.randomUUID()}.jpg"
                        val bucket = supabase.storage.from("image")

                        bucket.upload(fileName, selectedImageBytes!!) { upsert = true }

                        val imageUrl = bucket.publicUrl(fileName)

                        vm.addDestination(
                            name,
                            description,
                            imageUrl,
                            location,
                            category,
                            onSuccess = { onBack() },
                            onError = { println("Error: $it") }
                        )

                    } catch (e: Exception) {
                        println("Upload Error: ${e.message}")
                    }

                    uploading = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading && !uploading
        ) {
            Text(if (loading || uploading) "Menyimpan..." else "Tambah Destinasi")
        }
    }

    // ------------------------------
    // DIALOG
    // ------------------------------
    if (showPickerDialog) {
        AlertDialog(
            onDismissRequest = { showPickerDialog = false },
            title = { Text("Pilih Sumber Foto") },
            text = { Text("Ambil foto atau pilih dari galeri") },
            confirmButton = {
                TextButton(onClick = {
                    showPickerDialog = false
                    galleryLauncher.launch("image/*")
                }) {
                    Text("Galeri")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPickerDialog = false
                    cameraLauncher.launch(null)
                }) {
                    Text("Kamera")
                }
            }
        )
    }
}
