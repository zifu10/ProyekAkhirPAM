package com.example.pariwisataproject.core.repository

import com.example.pariwisataproject.core.model.Post
import com.example.pariwisataproject.core.model.mapToPost
import com.example.pariwisataproject.core.supabase
import io.github.jan.supabase.postgrest.postgrest

class PostRepository {

    private val table = supabase.postgrest["posts"]

    // GET ALL POSTS (descending newest first)
    suspend fun getAllPosts(): List<Post> {
        val list = table.select()
            .decodeList<Post>()

        return list.sortedByDescending { it.created_at }
    }

    // CREATE POST
    suspend fun createPost(
        userId: String,
        content: String,
        imageUrl: String
    ) {
        table.insert(
            mapOf(
                "user_id" to userId,
                "content" to content,
                "image_url" to imageUrl
            )
        )
    }

    // UPDATE POST CONTENT ONLY (image update dilakukan lewat storage)
    suspend fun updatePost(
        postId: String,
        newContent: String
    ) {
        table.update(
            {
                set("content", newContent)
            }
        ) {
            filter { eq("id", postId) }
        }
    }

    // DELETE POST
    suspend fun deletePost(postId: String) {
        table.delete {
            filter { eq("id", postId) }
        }
    }

    // Helper untuk realtime event
    fun mapRecordToPost(record: Map<String, Any?>): Post = mapToPost(record)
}
