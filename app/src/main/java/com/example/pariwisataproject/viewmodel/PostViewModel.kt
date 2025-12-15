package com.example.pariwisataproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pariwisataproject.core.model.Post
import com.example.pariwisataproject.core.repository.PostRepository
import com.example.pariwisataproject.core.repository.PostStorageRepository
import com.example.pariwisataproject.core.supabase
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class PostViewModel(
    private val postRepository: PostRepository = PostRepository(),
    private val storageRepository: PostStorageRepository = PostStorageRepository()
) : ViewModel() {

    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> get() = _posts

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> get() = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> get() = _error


    // ============================================
    // LOAD POSTS
    // ============================================
    fun loadPosts() {
        viewModelScope.launch {
            try {
                _loading.value = true
                val data = postRepository.getAllPosts()
                _posts.value = data
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }


    // ============================================
    // CREATE POST (content + image wajib)
    // ============================================
    fun createPost(
        content: String,
        imageBytes: ByteArray,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _loading.value = true

                val userId = supabase.auth.currentSessionOrNull()?.user?.id
                if (userId == null) {
                    onError("User belum login")
                    return@launch
                }

                val postId = UUID.randomUUID().toString()

                // Upload gambar ke supabase storage
                val imageUrl = storageRepository.uploadPostImage(
                    userId = userId,
                    postId = postId,
                    bytes = imageBytes
                )

                // Insert ke tabel posts
                postRepository.createPost(
                    userId = userId,
                    content = content,
                    imageUrl = imageUrl
                )

                // Refresh list
                loadPosts()

                onSuccess()

            } catch (e: Exception) {
                onError(e.message ?: "Terjadi kesalahan")
            } finally {
                _loading.value = false
            }
        }
    }


    // ============================================
    // DELETE POST
    // ============================================
    fun deletePost(
        post: Post,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _loading.value = true

                val userId = post.user_id
                val postId = post.id

                // Hapus file di storage
                storageRepository.deletePostImage(userId, postId)

                // Hapus row di database
                postRepository.deletePost(postId)

                // Refresh list
                loadPosts()

                onSuccess()

            } catch (e: Exception) {
                onError(e.message ?: "Gagal menghapus post")
            } finally {
                _loading.value = false
            }
        }
    }


    // ============================================
    // UPDATE POST (hanya edit text)
    // ============================================
    fun updatePost(
        postId: String,
        newContent: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _loading.value = true

                postRepository.updatePost(postId, newContent)

                loadPosts()

                onSuccess()

            } catch (e: Exception) {
                onError(e.message ?: "Gagal update post")
            } finally {
                _loading.value = false
            }
        }
    }
}
