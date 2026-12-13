package com.example.newsaggregatormobile.data.remote.api

import com.example.newsaggregatormobile.data.model.ChangePasswordRequest
import com.example.newsaggregatormobile.data.model.ReaderProfile
import com.example.newsaggregatormobile.data.model.UpdateCategoriesRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

interface AccountApi {
    @PUT("api/account/password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Map<String, String>

    @GET("api/account/profile")
    suspend fun getProfile(): ReaderProfile

    @PUT("api/account/categories")
    suspend fun updateCategories(@Body request: UpdateCategoriesRequest): ReaderProfile
}