package com.example.dapurnusantara.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dapurnusantara.data.model.Favorite
import com.example.dapurnusantara.databinding.ItemRecipeFavoriteBinding
import com.example.dapurnusantara.util.loadRecipeImage

/**
 * Adapter to display a list of saved favorite recipes from Supabase.
 */
class FavoriteAdapter(
    private var favorites: List<Favorite> = emptyList(),
    private val onItemClick: (Favorite) -> Unit,
    private val onDeleteClick: (Favorite) -> Unit
) : RecyclerView.Adapter<FavoriteAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemRecipeFavoriteBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(favorite: Favorite) {
            binding.tvRecipeTitle.text = favorite.recipe_name
            binding.tvRecipeOrigin.text = "Nusantara"

            // Load recipe image
            binding.ivRecipe.loadRecipeImage(favorite.recipe_image)

            binding.root.setOnClickListener {
                onItemClick(favorite)
            }

            binding.btnDeleteFav.setOnClickListener {
                onDeleteClick(favorite)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecipeFavoriteBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(favorites[position])
    }

    override fun getItemCount(): Int = favorites.size

    fun submitList(newFavorites: List<Favorite>) {
        favorites = newFavorites
        notifyDataSetChanged()
    }
}
