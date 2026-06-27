package com.example.dapurnusantara.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dapurnusantara.data.model.Profile
import com.example.dapurnusantara.data.repository.RecipeRepository
import kotlinx.coroutines.launch

/**
 * ViewModel to handle profile edits and updates to Supabase profiles database.
 */
class EditProfileViewModel(
    private val repository: RecipeRepository = RecipeRepository()
) : ViewModel() {

    private val _profile = MutableLiveData<Profile?>()
    val profile: LiveData<Profile?> = _profile

    private val _updateResult = MutableLiveData<Result<Profile>?>()
    val updateResult: LiveData<Result<Profile>?> = _updateResult

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    fun loadProfile() {
        viewModelScope.launch {
            val userProfile = repository.getCurrentUserProfile()
            _profile.value = userProfile
        }
    }

    fun updateProfile(name: String, photoUrl: String) {
        _isLoading.value = true
        viewModelScope.launch {
            _updateResult.value = repository.updateProfile(name, photoUrl)
            _isLoading.value = false
        }
    }

    fun resetUpdateResult() {
        _updateResult.value = null
    }
}
