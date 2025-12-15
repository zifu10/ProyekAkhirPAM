package com.example.pariwisataproject.core.repository

import com.example.pariwisataproject.core.supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,
    val username: String,
    val email: String,
    val picture_profile_url: String? = null
)

class ProfileRepository {

    suspend fun getCurrentUserProfile(): Profile? {
        val session = supabase.auth.currentSessionOrNull() ?: return null
        val userId = session.user?.id ?: return null

        return supabase.postgrest["profiles"]
            .select { filter { eq("id", userId) } }
            .decodeList<Profile>()
            .firstOrNull()
    }

    suspend fun updateUsername(newUsername: String): Boolean {
        val userId = supabase.auth.currentSessionOrNull()?.user?.id ?: return false

        supabase.postgrest["profiles"].update(
            { set("username", newUsername) }
        ) {
            filter { eq("id", userId) }
        }

        return true
    }

    suspend fun updateAvatarUrl(newUrl: String): Boolean {
        val userId = supabase.auth.currentSessionOrNull()?.user?.id ?: return false

        supabase.postgrest["profiles"].update(
            { set("picture_profile_url", newUrl) }  // ← diperbaiki
        ) {
            filter { eq("id", userId) }
        }

        return true
    }
}
