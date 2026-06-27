package com.example.dapurnusantara.data.model

import kotlinx.serialization.Serializable

/**
 * Data class representing a Saved Recipe (Favorite) mapped to the Supabase favorites table.
 */
@Serializable
data class Favorite(
    val id: String? = null,
    val user_id: String? = null,
    val recipe_id: String,
    val recipe_name: String,
    val recipe_image: String,
    val created_at: String? = null
)
