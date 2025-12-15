package com.example.pariwisataproject.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Destinasi (
    val id: String,
    val name: String,
    val description: String,
    val image_url: String,
    val location: String? = null,
    val category: String? = null
)
