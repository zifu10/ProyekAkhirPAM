package com.example.pariwisataproject.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.pariwisataproject.core.uploadProfileImage
import com.example.pariwisataproject.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = viewModel(),
    onLogout: () -> Unit = {},
    onBack: () -> Unit = {}
) {
    val profile by viewModel.profile.collectAsState()
    val loading by viewModel.loading.collectAsState()
    val error by viewModel.error.collectAsState()

    var newUsername by remember { mutableStateOf("") }
    var showEditUsername by remember { mutableStateOf(false) }
    var showPickerDialog by remember { mutableStateOf(false) }

    var uploading by remember { mutableStateOf(false) }
    var uploadError by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Pilih foto dari galeri
    val galleryLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let { selected ->
                uploading = true
                scope.launch {
                    try {
                        val fileName = "profile_${System.currentTimeMillis()}.jpg"
                        val bytes = context.contentResolver.openInputStream(selected)!!.readBytes()
                        val url = uploadProfileImage(bytes, fileName)
                        viewModel.updatePicture(url) { _, _ -> }
                    } catch (e: Exception) {
                        uploadError = e.message
                    } finally { uploading = false }
                }
            }
        }

    // kamera
    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
            if (bitmap != null) {
                uploading = true
                scope.launch {
                    try {
                        val fileName = "profile_${System.currentTimeMillis()}.jpg"

                        // convert bitmap → byte array
                        val stream = java.io.ByteArrayOutputStream()
                        bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, stream)
                        val bytes = stream.toByteArray()

                        // upload manual
                        val url = uploadProfileImage(bytes, fileName)

                        viewModel.updatePicture(url) { _, _ -> }

                    } catch (e: Exception) {
                        uploadError = e.message
                    } finally { uploading = false }
                }
            }
        }

    // ==========================
    // LOADING
    // ==========================
    if (loading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    // ==========================
    // ERROR
    // ==========================
    error?.let {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Error: $it", color = MaterialTheme.colorScheme.error)
        }
        return
    }

    // ==========================
    // SUCCESS
    // ==========================
    profile?.let { data ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {

            // TOP BAR
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profil Saya",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Kembali",
                    modifier = Modifier.clickable { onBack() },
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.height(20.dp))

            // ==========================
            // FOTO PROFILE (Tengah)
            // ==========================
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {

                    AsyncImage(
                        model = data.picture_profile_url
                            ?: "https://via.placeholder.com/150",
                        contentDescription = "Avatar",
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape)
                    )

                    // ICON EDIT FOTO (kecil, kiri bawah)
                    IconButton(
                        onClick = { showPickerDialog = true },
                        modifier = Modifier
                            .offset(x = (-10).dp, y = (-10).dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Photo",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            if (uploading) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Mengupload foto...")
                }
            }

            uploadError?.let {
                Text("Error upload: $it", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(20.dp))

            // USERNAME
            Text(
                text = data.username,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // EMAIL
            Text(
                text = data.email,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(30.dp))

            // EDIT USERNAME BUTTON
            Button(
                onClick = {
                    newUsername = data.username
                    showEditUsername = true
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Edit Username")
            }

            Spacer(Modifier.height(10.dp))

            // LOGOUT BUTTON
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Logout", color = MaterialTheme.colorScheme.error)
            }
        }

        // ==========================
        // DIALOG PILIHAN FOTO
        // ==========================
        if (showPickerDialog) {
            AlertDialog(
                onDismissRequest = { showPickerDialog = false },
                title = { Text("Ganti Foto Profil") },
                text = { Text("Pilih sumber gambar") },
                confirmButton = {
                    TextButton(onClick = {
                        showPickerDialog = false
                        galleryLauncher.launch("image/*")
                    }) { Text("Pilih dari Gallery") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showPickerDialog = false
                        cameraLauncher.launch(null)
                    }) { Text("Ambil Foto") }
                }
            )
        }

        // ==========================
        // EDIT USERNAME DIALOG
        // ==========================
        if (showEditUsername) {
            AlertDialog(
                onDismissRequest = { showEditUsername = false },
                title = { Text("Edit Username") },
                text = {
                    OutlinedTextField(
                        value = newUsername,
                        onValueChange = { newUsername = it },
                        label = { Text("Username baru") },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.updateUsername(newUsername) { _, _ -> }
                            showEditUsername = false
                        }
                    ) { Text("Simpan") }
                },
                dismissButton = {
                    TextButton(onClick = { showEditUsername = false }) {
                        Text("Batal") }
                }
            )
        }
    }
}
