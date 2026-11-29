package com.example.newsaggregatormobile.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.data.remote.api.ArticlesApi
import kotlinx.coroutines.flow.Flow

class ArticleRepository(private val api: ArticlesApi) {

    fun getFeed(categoryId: String? = null): Flow<PagingData<Article>> = Pager(
        config = PagingConfig(pageSize = 20, initialLoadSize = 20, enablePlaceholders = false),
        pagingSourceFactory = { ArticlesPagingSource(api,categoryId) }
    ).flow
}