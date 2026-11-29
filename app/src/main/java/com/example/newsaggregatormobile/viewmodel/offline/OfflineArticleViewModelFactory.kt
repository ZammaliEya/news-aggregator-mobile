package com.example.newsaggregatormobile.viewmodel.offline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.newsaggregatormobile.data.repository.OfflineArticleRepository

class OfflineArticleViewModelFactory(
    private val repository: OfflineArticleRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {

        if (modelClass.isAssignableFrom(OfflineArticleViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return OfflineArticleViewModel(repository) as T
        }

        throw IllegalArgumentException("ViewModel inconnu")
    }
}
