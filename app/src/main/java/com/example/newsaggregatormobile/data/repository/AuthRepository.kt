package com.example.newsaggregatormobile.data.repository

import com.example.newsaggregatormobile.data.model.*
import com.example.newsaggregatormobile.data.remote.api.AuthApi

class AuthRepository(private val authApi: AuthApi) {

    suspend fun sendRegistrationCode(request: SendRegistrationCodeRequest) =
        authApi.sendRegistrationCode(request)

    suspend fun verifyRegistrationCode(request: VerifyRegistrationCodeRequest) =
        authApi.verifyRegistrationCode(request)

    suspend fun register(request: RegisterRequest) = authApi.register(request)

    suspend fun readerLogin(request: LoginRequest) = authApi.readerLogin(request)

    suspend fun forgotPassword(request: ForgotPasswordRequest) = authApi.forgotPassword(request)

    suspend fun resetPassword(request: ResetPasswordRequest) = authApi.resetPassword(request)
}
