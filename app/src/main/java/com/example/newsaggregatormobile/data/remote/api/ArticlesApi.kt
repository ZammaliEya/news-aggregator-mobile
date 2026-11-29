package com.example.newsaggregatormobile.data.remote.api

import com.example.newsaggregatormobile.data.model.ArticlePageResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ArticlesApi {
    @GET("api/articles/feed")
    suspend fun getFeed(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("categoryId") categoryId: String? = null
    ): ArticlePageResponse
}
