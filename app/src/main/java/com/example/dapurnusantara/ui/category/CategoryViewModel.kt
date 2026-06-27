package com.example.dapurnusantara.ui.category

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

/**
 * ViewModel to manage and supply Indonesian regional categories.
 */
class CategoryViewModel : ViewModel() {

    private val _regions = MutableLiveData<List<String>>()
    val regions: LiveData<List<String>> = _regions

    init {
        _regions.value = listOf(
            "Sumatera",
            "Jawa",
            "Kalimantan",
            "Sulawesi",
            "Bali & Nusa Tenggara",
            "Maluku & Papua"
        )
    }
}
