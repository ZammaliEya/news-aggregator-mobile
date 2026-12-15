package com.example.newsaggregatormobile.data.remote.api

import com.example.newsaggregatormobile.data.model.ForgotPasswordRequest
import com.example.newsaggregatormobile.data.model.LoginRequest
import com.example.newsaggregatormobile.data.model.LoginResponse
import com.example.newsaggregatormobile.data.model.RegisterRequest
import com.example.newsaggregatormobile.data.model.ResetPasswordRequest
import com.example.newsaggregatormobile.data.model.SendRegistrationCodeRequest
import com.example.newsaggregatormobile.data.model.VerifyRegistrationCodeRequest
import retrofit2.http.Body
import retrofit2.http.POST
import com.example.newsaggregatormobile.data.model.VerifyResetCodeRequest
interface AuthApi {
    @POST("api/auth/send-registration-code")
    suspend fun sendRegistrationCode(
        @Body request: SendRegistrationCodeRequest
    ): Map<String, String>

    @POST("api/auth/verify-registration-code")
    suspend fun verifyRegistrationCode(
        @Body request: VerifyRegistrationCodeRequest
    ): Map<String, String>

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): LoginResponse

    @POST("api/auth/reader/login")
    suspend fun readerLogin(
        @Body request: LoginRequest
    ): LoginResponse

    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(
        @Body request: ForgotPasswordRequest
    ): Map<String, String>

    @POST("api/auth/reset-password")
    suspend fun resetPassword(
        @Body request: ResetPasswordRequest
    ): Map<String, String>
    @POST("api/auth/verify-reset-code")
    suspend fun verifyResetCode(@Body request: VerifyResetCodeRequest)

}