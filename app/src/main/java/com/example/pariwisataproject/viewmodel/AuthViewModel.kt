package com.example.pariwisataproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pariwisataproject.core.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    companion object {
        const val TIMEOUT_DURATION = 10 * 60 * 1000L // 10 menit
    }

    private var lastActiveTime = System.currentTimeMillis()

    init {
        viewModelScope.launch {
            // cek session saat app start
            val session = supabase.auth.currentSessionOrNull()
            _isLoggedIn.value = session != null
            _isLoading.value = false
            lastActiveTime = System.currentTimeMillis()
        }
    }

    fun updateActivity() {
        lastActiveTime = System.currentTimeMillis()
    }

    fun checkTimeout(): Boolean {
        val now = System.currentTimeMillis()
        return (now - lastActiveTime) > TIMEOUT_DURATION
    }

    fun forceLogout() {
        viewModelScope.launch {
            supabase.auth.signOut()
            _isLoggedIn.value = false
        }
    }

    fun register(username: String, email: String, password: String, callback: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                supabase.auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }

                val userId = supabase.auth.currentSessionOrNull()?.user?.id
                    ?: throw Exception("User ID tidak ditemukan")

                supabase.postgrest["profiles"].insert(
                    mapOf(
                        "id" to userId,
                        "username" to username,
                        "email" to email,
                        "picture_profile_url" to "https://tdxewfdnsjszclvqcmdo.supabase.co/storage/v1/object/public/image/ProfilePicture.png"
                    )
                )

                callback(true, null)

            } catch (e: Exception) {
                callback(false, e.message)
            }
        }
    }

    fun login(identifier: String, password: String, callback: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val emailToLogin = if (identifier.contains("@")) {
                    identifier
                } else {
                    val profileData = supabase.postgrest["profiles"]
                        .select {
                            filter { eq("username", identifier) }
                        }
                        .decodeList<Map<String, Any>>()
                        .firstOrNull()
                        ?: throw Exception("Username tidak ditemukan")

                    profileData["email"] as? String ?: throw Exception("Email tidak ditemukan")
                }

                val session = supabase.auth.signInWith(Email) {
                    email = emailToLogin
                    this.password = password
                }

                _isLoggedIn.value = session != null
                updateActivity()

                callback(true, null)

            } catch (e: Exception) {
                callback(false, e.message)
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            supabase.auth.signOut()
            _isLoggedIn.value = false
            onDone()
        }
    }
}
