package com.example.pariwisataproject.core.repository

import com.example.pariwisataproject.core.model.Destinasi
import com.example.pariwisataproject.core.supabase
import io.github.jan.supabase.postgrest.postgrest

class DestinasiRepository {

    // ========================================
    // GET ALL DESTINATIONS
    // ========================================
    suspend fun getAllDestinations(): List<Destinasi> {
        return supabase.postgrest["places"]
            .select()
            .decodeList<Destinasi>()
    }

    // ========================================
    // GET LIMITED DESTINATIONS FOR HOME
    // ========================================
    suspend fun getLimitedDestinations(limit: Int): List<Destinasi> {
        val toIndex = if (limit <= 0) 0L else (limit - 1).toLong()
        return supabase.postgrest["places"]
            .select {
                range(0L, toIndex)
            }
            .decodeList<Destinasi>()
    }

    // ========================================
    // SEARCH BY NAME (ILIKE)
    // ========================================
    suspend fun searchDestinations(query: String): List<Destinasi> {
        return supabase.postgrest["places"]
            .select {
                filter {
                    ilike("name", "%$query%")
                }
            }
            .decodeList<Destinasi>()
    }

    // ========================================
    // FILTER BY CATEGORY
    // ========================================
    suspend fun filterByCategory(category: String): List<Destinasi> {
        return supabase.postgrest["places"]
            .select {
                filter {
                    eq("category", category)
                }
            }
            .decodeList<Destinasi>()
    }

    // ========================================
    // REALTIME HELPERS: MAP RECORD TO DESTINASI
    // ========================================
    fun mapToDestinasi(record: Map<String, Any?>): Destinasi {
        return Destinasi(
            id = record["id"].toString(),
            name = record["name"] as? String ?: "-",
            description = record["description"] as? String ?: "-",
            image_url = record["image_url"] as? String ?: "",
            category = record["category"] as? String ?: "-",
            location = record["location"] as? String ?: "-"
        )
    }

    suspend fun addDestination(
        name: String,
        description: String,
        imageUrl: String,
        location: String,
        category: String
    ) {
        supabase.postgrest["places"].insert(
            mapOf(
                "name" to name,
                "description" to description,
                "image_url" to imageUrl,
                "location" to location,
                "category" to category
            )
        )
    }
}
