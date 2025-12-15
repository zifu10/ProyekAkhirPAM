package com.example.pariwisataproject.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Post(
    val id: String,
    val user_id: String,
    val content: String,
    val image_url: String,
    val created_at: String? = null
)

/**
 * Map (record) -> Post mapper (useful for realtime handlers)
 */
fun mapToPost(record: Map<String, Any?>): Post {
    return Post(
        id = record["id"]?.toString() ?: "",
        user_id = record["user_id"]?.toString() ?: "",
        content = record["content"] as? String ?: "",
        image_url = record["image_url"] as? String ?: "",
        created_at = record["created_at"]?.toString()
    )
}

/**
 * Post -> Map helper for inserts/updates (kept minimal)
 */
fun Post.toMapForInsert(): Map<String, Any?> {
    return mapOf(
        "id" to if (id.isNotBlank()) id else null,
        "user_id" to user_id,
        "content" to content,
        "image_url" to image_url
    )
}
