package com.example.newsaggregatormobile.viewmodel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.newsaggregatormobile.data.remote.api.AccountApi
import com.example.newsaggregatormobile.data.repository.ArticleRepository

class HomeViewModelFactory(
    private val repository: ArticleRepository,
    private val accountApi: AccountApi
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository, accountApi) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
