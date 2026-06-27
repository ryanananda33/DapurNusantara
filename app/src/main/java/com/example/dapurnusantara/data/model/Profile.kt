package com.example.dapurnusantara.data.model

import kotlinx.serialization.Serializable

/**
 * Data class representing a User Profile mapped to the Supabase database profiles table.
 * Includes user metadata fields such as name, email, and photo url.
 */
@Serializable
data class Profile(
    val id: String,
    val nama: String? = null,
    val email: String? = null,
    val foto_url: String? = null,
    val created_at: String? = null
)
