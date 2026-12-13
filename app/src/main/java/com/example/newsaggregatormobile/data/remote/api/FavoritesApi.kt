package com.example.newsaggregatormobile.data.remote.api

import com.example.newsaggregatormobile.data.model.ArticlePageResponse
import retrofit2.Response
import retrofit2.http.*

data class ReportRequest(val reason: String)

interface FavoritesApi {
    @GET("api/reader/favorites")
    suspend fun getFavorites(@Query("page") page: Int, @Query("size") size: Int): ArticlePageResponse

    @GET("api/reader/favorites/ids")
    suspend fun getIds(): List<String>

    @PUT("api/reader/favorites/{id}")
    suspend fun add(@Path("id") id: String): Response<Unit>

    @DELETE("api/reader/favorites/{id}")
    suspend fun remove(@Path("id") id: String): Response<Unit>

    @POST("api/reader/articles/{id}/reports")
    suspend fun report(@Path("id") id: String, @Body request: ReportRequest): Map<String, String>
}