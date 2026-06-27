package com.example.dapurnusantara.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dapurnusantara.data.model.Profile
import com.example.dapurnusantara.data.repository.RecipeRepository
import kotlinx.coroutines.launch

/**
 * ViewModel handling authentication events (Login, Register).
 */
class AuthViewModel(
    private val repository: RecipeRepository = RecipeRepository()
) : ViewModel() {

    private val _loginResult = MutableLiveData<Result<Profile>?>()
    val loginResult: LiveData<Result<Profile>?> = _loginResult

    private val _registerResult = MutableLiveData<Result<Profile>?>()
    val registerResult: LiveData<Result<Profile>?> = _registerResult

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginResult.value = repository.login(email, password)
        }
    }

    fun register(email: String, password: String, name: String) {
        viewModelScope.launch {
            _registerResult.value = repository.register(email, password, name)
        }
    }

    fun resetResults() {
        _loginResult.value = null
        _registerResult.value = null
    }
}
