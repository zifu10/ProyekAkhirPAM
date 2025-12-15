package com.example.pariwisataproject.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pariwisataproject.core.model.Destinasi
import com.example.pariwisataproject.core.repository.DestinasiRepository
import com.example.pariwisataproject.core.supabase
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DestinasiViewModel(
    private val repo: DestinasiRepository = DestinasiRepository()
) : ViewModel() {

    private val _destinations = MutableStateFlow<List<Destinasi>>(emptyList())
    val destinations: StateFlow<List<Destinasi>> = _destinations

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private var isRealtimeActive = false

    // ==============================
    // LOAD DATA + AKTIFKAN REALTIME
    // ==============================
    fun loadDestinations() {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                // Data awal dari database
                val initialData = repo.getAllDestinations()
                _destinations.value = initialData

                // Aktifkan realtime hanya sekali
                if (!isRealtimeActive) {
                    subscribeRealtime()
                    isRealtimeActive = true
                }

            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    // ==========================================
    // SUPABASE REALTIME: LISTEN INSERT/UPDATE/DELETE
    // ==========================================
    private fun subscribeRealtime() {
        viewModelScope.launch {

            val channel = supabase.realtime.channel("realtime:public:places")

            channel.postgresChangeFlow<PostgresAction>("public") {
                table = "places"
            }.collect { event ->

                when (event) {

                    is PostgresAction.Insert -> {
                        val newDest = repo.mapToDestinasi(event.record)
                        _destinations.value = _destinations.value + newDest
                    }

                    is PostgresAction.Update -> {
                        val updated = repo.mapToDestinasi(event.record)
                        _destinations.value = _destinations.value.map {
                            if (it.id == updated.id) updated else it
                        }
                    }

                    is PostgresAction.Delete -> {
                        val deletedId = event.oldRecord["id"]?.toString()
                        if (deletedId != null) {
                            _destinations.value =
                                _destinations.value.filter { it.id != deletedId }
                        }
                    }
                    is PostgresAction.Select -> {
                        // Untuk realtime SELECT tidak dipakai
                    }
                }
            }

            channel.subscribe()
        }
    }


    // ================================
    // FILTER & SEARCH TETAP BEKERJA
    // ================================
    fun search(query: String) {
        viewModelScope.launch {
            _destinations.value = repo.searchDestinations(query)
        }
    }

    fun filter(category: String) {
        viewModelScope.launch {
            _destinations.value = repo.filterByCategory(category)
        }
    }

    fun addDestination(
        name: String,
        description: String,
        imageUrl: String,
        location: String,
        category: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repo.addDestination(name, description, imageUrl, location, category)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Gagal menambahkan destinasi")
            } finally {
                _isLoading.value = false
            }
        }
    }
}
