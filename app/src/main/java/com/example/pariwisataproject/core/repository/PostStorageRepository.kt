package com.example.pariwisataproject.core.repository

import com.example.pariwisataproject.core.supabase
import io.github.jan.supabase.storage.storage

class PostStorageRepository {

    private val bucket = supabase.storage.from("posts-images")

    // UPLOAD IMAGE
    suspend fun uploadPostImage(
        userId: String,
        postId: String,
        bytes: ByteArray
    ): String {

        val path = "$userId/$postId.jpg"

        bucket.upload(
            path = path,
            data = bytes
        ) {
            upsert = true
        }

        return bucket.publicUrl(path)
    }

    // DELETE IMAGE
    suspend fun deletePostImage(
        userId: String,
        postId: String
    ) {
        val path = "$userId/$postId.jpg"
        bucket.delete(path)
    }
}
