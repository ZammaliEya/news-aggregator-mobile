package com.example.newsaggregatormobile.data.remote.api

import com.example.newsaggregatormobile.data.model.ArticlePageResponse
import com.example.newsaggregatormobile.data.model.ChatRequest
import com.example.newsaggregatormobile.data.model.ChatResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

data class SummaryResponse(val summary: String)

interface ArticlesApi {
    @GET("api/articles/feed")
    suspend fun getFeed(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("categoryId") categoryId: String? = null
    ): ArticlePageResponse

    @POST("api/reader/articles/{id}/summary")
    suspend fun getSummary(@Path("id") id: String): SummaryResponse

    @POST("api/reader/chat")
    suspend fun chat(@Body request: ChatRequest): ChatResponse
}