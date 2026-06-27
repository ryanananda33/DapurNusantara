package com.example.dapurnusantara.util

import android.widget.ImageView
import com.bumptech.glide.Glide

/**
 * Extension function for ImageView to load images from either online URL or local drawable resource name.
 * Automatically cleans/strips file extensions (e.g. .png, .jpg, .jpeg, .webp) for local drawable matching.
 */
fun ImageView.loadRecipeImage(imagePath: String?) {
    if (imagePath.isNullOrBlank()) {
        setImageResource(android.R.drawable.ic_menu_gallery)
        return
    }

    if (imagePath.startsWith("http://") || imagePath.startsWith("https://")) {
        Glide.with(context)
            .load(imagePath)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .into(this)
    } else {
        // Strip image extensions if they were included (e.g. "rendang_baru.png" -> "rendang_baru")
        var resourceName = imagePath.trim()
        val extensionIndex = resourceName.lastIndexOf('.')
        if (extensionIndex > 0) {
            val extension = resourceName.substring(extensionIndex).lowercase()
            if (extension == ".png" || extension == ".jpg" || extension == ".jpeg" || extension == ".webp") {
                resourceName = resourceName.substring(0, extensionIndex)
            }
        }

        // Try to get resource identifier by name
        val resId = context.resources.getIdentifier(resourceName, "drawable", context.packageName)
        if (resId != 0) {
            Glide.with(context)
                .load(resId)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(this)
        } else {
            // Fallback: try loading the original path directly
            Glide.with(context)
                .load(imagePath)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(this)
        }
    }
}
