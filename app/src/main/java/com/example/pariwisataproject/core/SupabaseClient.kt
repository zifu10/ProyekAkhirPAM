package com.example.pariwisataproject.core

import android.app.Application
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.realtime.Realtime

lateinit var supabase: io.github.jan.supabase.SupabaseClient
    private set

class App : Application() {
    override fun onCreate() {
        super.onCreate()

        supabase = createSupabaseClient(
            supabaseUrl = "https://tdxewfdnsjszclvqcmdo.supabase.co",
            supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InRkeGV3ZmRuc2pzemNsdnFjbWRvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjM5MDQwMTAsImV4cCI6MjA3OTQ4MDAxMH0.L0Y28gK3fC39gGKpncmaoEBDr3xoHDu8UaIKHg_hN4k"
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
            install(Realtime)
        }
    }
}
