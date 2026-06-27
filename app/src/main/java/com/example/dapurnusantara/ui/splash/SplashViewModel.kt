package com.example.dapurnusantara.ui.splash

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dapurnusantara.data.repository.RecipeRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for the Splash Screen.
 * Determines if a valid user session exists.
 */
class SplashViewModel(
    private val repository: RecipeRepository = RecipeRepository()
) : ViewModel() {

    private val _isUserLoggedIn = MutableLiveData<Boolean>()
    val isUserLoggedIn: LiveData<Boolean> = _isUserLoggedIn

    fun checkUserSession() {
        viewModelScope.launch {
            val profile = repository.getCurrentUserProfile()
            _isUserLoggedIn.value = profile != null
        }
    }
}
