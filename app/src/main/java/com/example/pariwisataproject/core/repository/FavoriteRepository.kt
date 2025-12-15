package com.example.pariwisataproject.core.repository

import com.example.pariwisataproject.core.model.Favorite
import com.example.pariwisataproject.core.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest

class FavoriteRepository {

    private val table = supabase.postgrest["favorites"]

    // Ambil semua favorite milik user
    suspend fun getFavorites(): List<String> {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return emptyList()

        return table.select {
            filter { eq("user_id", userId) }
        }.decodeList<Favorite>().map { it.place_id }
    }

    // Tambahkan favorite baru
    suspend fun addFavorite(placeId: String) {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return

        table.insert(
            mapOf(
                "user_id" to userId,
                "place_id" to placeId
            )
        )
    }

    // Hapus favorite
    suspend fun removeFavorite(placeId: String) {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return

        table.delete {
            filter {
                eq("user_id", userId)
                eq("place_id", placeId)
            }
        }
    }
}
