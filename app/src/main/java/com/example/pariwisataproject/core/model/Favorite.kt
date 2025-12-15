package com.example.pariwisataproject.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Favorite(
    val id: String,
    val user_id: String,
    val place_id: String
)
