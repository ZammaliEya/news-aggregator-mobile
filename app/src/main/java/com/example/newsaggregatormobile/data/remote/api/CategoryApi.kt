package com.example.newsaggregatormobile.data.remote.api

import com.example.newsaggregatormobile.data.model.Category
import retrofit2.Response
import retrofit2.http.GET

interface CategoryApi {
    @GET("api/categories")
    suspend fun getAllCategories(): Response<List<Category>>
}
