package com.example.dapurnusantara.ui.recipe

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dapurnusantara.data.model.Meal
import com.example.dapurnusantara.data.repository.RecipeRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for display of recipe listings filtered by regional category.
 */
class RecipeListViewModel(
    private val repository: RecipeRepository = RecipeRepository()
) : ViewModel() {

    private val _recipes = MutableLiveData<List<Meal>>()
    val recipes: LiveData<List<Meal>> = _recipes

    private val _favoriteIds = MutableLiveData<Set<String>>()
    val favoriteIds: LiveData<Set<String>> = _favoriteIds

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadRecipesByRegion(region: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val list = repository.getMealsByRegion(region)
            _recipes.value = list

            val favs = repository.getFavorites()
            _favoriteIds.value = favs.map { it.recipe_id }.toSet()
            
            _isLoading.value = false
        }
    }

    fun toggleFavorite(meal: Meal, isCurrentlyFav: Boolean) {
        viewModelScope.launch {
            if (isCurrentlyFav) {
                repository.removeFavorite(meal.idMeal)
            } else {
                repository.addFavorite(
                    recipeId = meal.idMeal,
                    recipeName = meal.strMeal,
                    recipeImage = meal.strMealThumb
                )
            }
            // Refresh favorites cache
            val favs = repository.getFavorites()
            _favoriteIds.value = favs.map { it.recipe_id }.toSet()
        }
    }
}
