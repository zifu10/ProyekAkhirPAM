package com.example.pariwisataproject.core

import com.example.pariwisataproject.core.supabase
import io.github.jan.supabase.storage.storage

suspend fun uploadProfileImage(bytes: ByteArray, fileName: String): String {

    val bucket = supabase.storage.from("image")

    bucket.upload(
        path = fileName,
        data = bytes
    ) {
        upsert = true
    }

    return bucket.publicUrl(fileName)
}
