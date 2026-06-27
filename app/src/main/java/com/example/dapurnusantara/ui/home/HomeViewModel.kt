package com.example.dapurnusantara.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dapurnusantara.data.model.Meal
import com.example.dapurnusantara.data.model.Profile
import com.example.dapurnusantara.data.repository.RecipeRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for Home Dashboard screen.
 * Feeds user greetings, search query logic, and popular recipes list.
 */
class HomeViewModel(
    private val repository: RecipeRepository = RecipeRepository()
) : ViewModel() {

    private val _userProfile = MutableLiveData<Profile?>()
    val userProfile: LiveData<Profile?> = _userProfile

    private val _meals = MutableLiveData<List<Meal>>()
    val meals: LiveData<List<Meal>> = _meals

    private val _favoriteIds = MutableLiveData<Set<String>>()
    val favoriteIds: LiveData<Set<String>> = _favoriteIds

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadDashboardData() {
        _isLoading.value = true
        viewModelScope.launch {
            // Load user profile
            val profile = repository.getCurrentUserProfile()
            _userProfile.value = profile

            // Load default/popular recipes (blank query returns traditional list)
            val popularMeals = repository.searchMeals("")
            _meals.value = popularMeals

            // Load favorites IDs
            val favs = repository.getFavorites()
            _favoriteIds.value = favs.map { it.recipe_id }.toSet()

            _isLoading.value = false
        }
    }

    fun searchRecipes(query: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val results = repository.searchMeals(query)
            _meals.value = results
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
