package com.example.pariwisataproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pariwisataproject.core.repository.ProfileRepository
import com.example.pariwisataproject.core.repository.DestinasiRepository
import com.example.pariwisataproject.core.repository.FavoriteRepository
import com.example.pariwisataproject.core.model.Destinasi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val profileRepository: ProfileRepository = ProfileRepository(),
    private val destinasiRepository: DestinasiRepository = DestinasiRepository(),
    private val favoriteRepository: FavoriteRepository = FavoriteRepository()
) : ViewModel() {

    private val _username = MutableStateFlow("User")
    val username: StateFlow<String> = _username

    private val _profilePicture = MutableStateFlow<String?>(null)
    val profilePicture: StateFlow<String?> = _profilePicture

    private val _recommendations = MutableStateFlow<List<Destinasi>>(emptyList())
    val recommendations: StateFlow<List<Destinasi>> = _recommendations

    private val _favoritePlaces = MutableStateFlow<List<Destinasi>>(emptyList())
    val favoritePlaces: StateFlow<List<Destinasi>> = _favoritePlaces

    init {
        loadUserData()
        loadRecommendations()
        loadFavoritePreview()
    }

    private fun loadUserData() {
        viewModelScope.launch {
            val profile = profileRepository.getCurrentUserProfile()
            _username.value = profile?.username ?: "User"
            _profilePicture.value = profile?.picture_profile_url
        }
    }

    private fun loadRecommendations() {
        viewModelScope.launch {
            try {
                _recommendations.value = destinasiRepository.getLimitedDestinations(3)
            } catch (_: Exception) { }
        }
    }

    fun loadFavoritePreview() {
        viewModelScope.launch {
            try {
                val favoriteIds = favoriteRepository.getFavorites()
                val all = destinasiRepository.getAllDestinations()

                _favoritePlaces.value = all.filter { favoriteIds.contains(it.id) }.take(3)

            } catch (_: Exception) { }
        }
    }

    fun refreshUserProfile() {
        viewModelScope.launch {
            loadUserData()
        }
    }
}
