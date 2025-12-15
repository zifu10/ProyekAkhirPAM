package com.example.pariwisataproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pariwisataproject.core.repository.FavoriteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class FavoriteViewModel(
    private val repo: FavoriteRepository = FavoriteRepository()
) : ViewModel() {

    private val _favoriteIds = MutableStateFlow<List<String>>(emptyList())
    val favoriteIds: StateFlow<List<String>> = _favoriteIds

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            _favoriteIds.value = repo.getFavorites()
        }
    }

    fun toggleFavorite(placeId: String, onUpdated: (() -> Unit)? = null) {
        viewModelScope.launch {
            val isFav = _favoriteIds.value.contains(placeId)

            if (isFav) repo.removeFavorite(placeId)
            else repo.addFavorite(placeId)

            loadFavorites()
            onUpdated?.invoke()   // 🔥 kasih tahu HomeViewModel ada perubahan
        }
    }
}
