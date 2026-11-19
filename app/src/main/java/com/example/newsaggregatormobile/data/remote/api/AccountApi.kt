package com.example.newsaggregatormobile.data.remote.api

import com.example.newsaggregatormobile.data.model.ChangePasswordRequest
import retrofit2.http.Body
import retrofit2.http.PUT

interface AccountApi {
    @PUT("api/account/password")
    suspend fun changePassword(@Body request: ChangePasswordRequest): Map<String, String>
}