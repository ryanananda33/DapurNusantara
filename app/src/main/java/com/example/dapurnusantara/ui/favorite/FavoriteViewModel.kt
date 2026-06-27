package com.example.dapurnusantara.ui.favorite

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dapurnusantara.data.model.Favorite
import com.example.dapurnusantara.data.repository.RecipeRepository
import kotlinx.coroutines.launch

/**
 * ViewModel to pull saved favorite items from Supabase database.
 */
class FavoriteViewModel(
    private val repository: RecipeRepository = RecipeRepository()
) : ViewModel() {

    private val _favorites = MutableLiveData<List<Favorite>>()
    val favorites: LiveData<List<Favorite>> = _favorites

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadFavorites() {
        _isLoading.value = true
        viewModelScope.launch {
            val list = repository.getFavorites()
            _favorites.value = list
            _isLoading.value = false
        }
    }

    fun removeFavorite(recipeId: String) {
        viewModelScope.launch {
            repository.removeFavorite(recipeId)
            // Reload list
            val list = repository.getFavorites()
            _favorites.value = list
        }
    }
}
