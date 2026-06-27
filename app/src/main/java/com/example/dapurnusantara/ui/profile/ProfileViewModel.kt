package com.example.dapurnusantara.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dapurnusantara.data.model.Profile
import com.example.dapurnusantara.data.repository.RecipeRepository
import kotlinx.coroutines.launch

/**
 * ViewModel to manage User Profile dashboard data and logout actions.
 */
class ProfileViewModel(
    private val repository: RecipeRepository = RecipeRepository()
) : ViewModel() {

    private val _profile = MutableLiveData<Profile?>()
    val profile: LiveData<Profile?> = _profile

    private val _favoriteCount = MutableLiveData<Int>()
    val favoriteCount: LiveData<Int> = _favoriteCount

    private val _logoutResult = MutableLiveData<Result<Unit>?>()
    val logoutResult: LiveData<Result<Unit>?> = _logoutResult

    fun loadProfileData() {
        viewModelScope.launch {
            val userProfile = repository.getCurrentUserProfile()
            _profile.value = userProfile

            val favs = repository.getFavorites()
            _favoriteCount.value = favs.size
        }
    }

    fun logout() {
        viewModelScope.launch {
            _logoutResult.value = repository.logout()
        }
    }

    fun resetLogoutResult() {
        _logoutResult.value = null
    }
}
