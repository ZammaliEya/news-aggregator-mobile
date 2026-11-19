package com.example.newsaggregatormobile.viewmodel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.data.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow

class HomeViewModel(repository: ArticleRepository) : ViewModel() {
    val articles: Flow<PagingData<Article>> = repository.getFeed().cachedIn(viewModelScope)
}