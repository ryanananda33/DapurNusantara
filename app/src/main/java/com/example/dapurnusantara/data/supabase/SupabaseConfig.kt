package com.example.dapurnusantara.data.supabase

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

/**
 * Configuration object to initialize and hold reference to the Supabase Client.
 *
 * NOTE: Replace the placeholders with your actual Supabase project credentials.
 */
object SupabaseConfig {
    
    // Replace with your Supabase Project URL, e.g. "https://abcdefgh.supabase.co"
    private const val SUPABASE_URL = "https://kcsidwtbfjykopjgnkrp.supabase.co"
    
    // Replace with your Supabase Anon Key
    private const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imtjc2lkd3RiZmp5a29wamdua3JwIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODIzMTg4NTgsImV4cCI6MjA5Nzg5NDg1OH0.c4tc4i8C2K8RC17yVNiAOEZ19E1g_RTIyGRCX9lhLFM"

    val client by lazy {
        try {
            createSupabaseClient(
                supabaseUrl = if (SUPABASE_URL.contains("YOUR_SUPABASE_PROJECT_URL")) "https://placeholder.supabase.co" else SUPABASE_URL,
                supabaseKey = if (SUPABASE_ANON_KEY.contains("YOUR_SUPABASE_ANON_KEY")) "placeholder_key" else SUPABASE_ANON_KEY
            ) {
                install(Auth)
                install(Postgrest)
                install(Storage)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}
