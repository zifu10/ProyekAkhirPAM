package com.example.pariwisataproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pariwisataproject.core.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val profileRepo: ProfileRepository = ProfileRepository()
) : ViewModel() {

    private val _profile = MutableStateFlow<com.example.pariwisataproject.core.repository.Profile?>(null)
    val profile: StateFlow<com.example.pariwisataproject.core.repository.Profile?> = _profile

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error


    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            try {
                _loading.value = true
                val data = profileRepo.getCurrentUserProfile()
                _profile.value = data
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun updateUsername(newUsername: String, callback: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val result = profileRepo.updateUsername(newUsername)
                if (result) loadProfile()
                callback(result, null)
            } catch (e: Exception) {
                callback(false, e.message)
            }
        }
    }

    fun updatePicture(newUrl: String, callback: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val result = profileRepo.updateAvatarUrl(newUrl)
                if (result) loadProfile()
                callback(result, null)
            } catch (e: Exception) {
                callback(false, e.message)
            }
        }
    }
}
