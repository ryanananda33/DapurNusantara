package com.example.dapurnusantara.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.dapurnusantara.R
import com.example.dapurnusantara.data.model.Meal
import com.example.dapurnusantara.databinding.ItemRecipeCardBinding
import com.example.dapurnusantara.util.loadRecipeImage

/**
 * Adapter to display a list of recipe items (meals) retrieved from the API or local database.
 */
class RecipeAdapter(
    private var meals: List<Meal> = emptyList(),
    private val favoriteIds: Set<String> = emptySet(),
    private val onItemClick: (Meal) -> Unit,
    private val onFavClick: (Meal, Boolean) -> Unit // (meal, isCurrentlyFavorite)
) : RecyclerView.Adapter<RecipeAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemRecipeCardBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(meal: Meal) {
            binding.tvRecipeTitle.text = meal.strMeal
            binding.tvRecipeOrigin.text = meal.strArea ?: "Nusantara"
            binding.tvRecipeCategory.text = meal.strCategory ?: "Makanan"

            // Set heart icon depending on whether it's favorited
            val isFavorite = favoriteIds.contains(meal.idMeal)
            binding.ivFav.setImageResource(
                if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite
            )
            binding.ivFav.alpha = if (isFavorite) 1.0f else 0.4f

            // Load recipe image using Glide
            binding.ivRecipe.loadRecipeImage(meal.strMealThumb)

            binding.root.setOnClickListener {
                onItemClick(meal)
            }

            binding.ivFav.setOnClickListener {
                onFavClick(meal, isFavorite)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecipeCardBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(meals[position])
    }

    override fun getItemCount(): Int = meals.size

    /**
     * Helper to update data set.
     */
    fun submitList(newMeals: List<Meal>) {
        meals = newMeals
        notifyDataSetChanged()
    }
}
