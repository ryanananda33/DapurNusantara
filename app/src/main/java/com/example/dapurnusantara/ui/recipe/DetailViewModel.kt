package com.example.dapurnusantara.ui.recipe

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dapurnusantara.data.model.Meal
import com.example.dapurnusantara.data.repository.RecipeRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for display of a single recipe's details, handling formatting of ingredients
 * and managing favorite insertion/deletion operations with Supabase.
 */
class DetailViewModel(
    private val repository: RecipeRepository = RecipeRepository()
) : ViewModel() {

    private val _recipe = MutableLiveData<Meal?>()
    val recipe: LiveData<Meal?> = _recipe

    private val _isFavorite = MutableLiveData<Boolean>()
    val isFavorite: LiveData<Boolean> = _isFavorite

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _ingredientsText = MutableLiveData<String>()
    val ingredientsText: LiveData<String> = _ingredientsText

    fun loadRecipeDetails(recipeId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val meal = repository.getMealDetails(recipeId)
            _recipe.value = meal
            
            if (meal != null) {
                // Determine favorite state
                _isFavorite.value = repository.isFavorite(recipeId)
                // Format ingredients list
                _ingredientsText.value = formatIngredients(meal)
            }
            
            _isLoading.value = false
        }
    }

    fun toggleFavorite() {
        val meal = _recipe.value ?: return
        val currentFav = _isFavorite.value ?: false

        viewModelScope.launch {
            if (currentFav) {
                repository.removeFavorite(meal.idMeal)
                _isFavorite.value = false
            } else {
                repository.addFavorite(meal.idMeal, meal.strMeal, meal.strMealThumb)
                _isFavorite.value = true
            }
        }
    }

    /**
     * Extracts and builds a neat bulleted list of non-null, non-blank ingredients and measures.
     */
    private fun formatIngredients(meal: Meal): String {
        val builder = StringBuilder()
        
        // List of all ingredients and matching measures
        val ingredientPairs = listOf(
            meal.strIngredient1 to meal.strMeasure1,
            meal.strIngredient2 to meal.strMeasure2,
            meal.strIngredient3 to meal.strMeasure3,
            meal.strIngredient4 to meal.strMeasure4,
            meal.strIngredient5 to meal.strMeasure5,
            meal.strIngredient6 to meal.strMeasure6,
            meal.strIngredient7 to meal.strMeasure7,
            meal.strIngredient8 to meal.strMeasure8,
            meal.strIngredient9 to meal.strMeasure9,
            meal.strIngredient10 to meal.strMeasure10,
            meal.strIngredient11 to meal.strMeasure11,
            meal.strIngredient12 to meal.strMeasure12,
            meal.strIngredient13 to meal.strMeasure13,
            meal.strIngredient14 to meal.strMeasure14,
            meal.strIngredient15 to meal.strMeasure15,
            meal.strIngredient16 to meal.strMeasure16,
            meal.strIngredient17 to meal.strMeasure17,
            meal.strIngredient18 to meal.strMeasure18,
            meal.strIngredient19 to meal.strMeasure19,
            meal.strIngredient20 to meal.strMeasure20
        )

        var count = 1
        for ((ingredient, measure) in ingredientPairs) {
            if (!ingredient.isNullOrBlank()) {
                val qty = if (!measure.isNullOrBlank()) " ($measure)" else ""
                builder.append("•  ").append(ingredient).append(qty).append("\n")
                count++
            }
        }
        
        if (builder.isEmpty()) {
            return "Bahan-bahan tidak tersedia."
        }
        
        return builder.toString().trimEnd()
    }
}
