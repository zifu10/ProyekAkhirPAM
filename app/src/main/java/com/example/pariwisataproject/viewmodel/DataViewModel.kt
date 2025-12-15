package com.example.pariwisataproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DataViewModel : ViewModel() {

    private val _items = MutableStateFlow<List<String>>(emptyList())
    val items: StateFlow<List<String>> = _items

    fun fetchItems() {
        viewModelScope.launch {
            _items.value = listOf(
                "Pantai Kuta",
                "Gunung Bromo",
                "Candi Prambanan",
                "Danau Toba"
            )
        }
    }
}
