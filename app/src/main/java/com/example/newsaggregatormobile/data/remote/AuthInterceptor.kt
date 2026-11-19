package com.example.newsaggregatormobile.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenProvider: () -> String?) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = tokenProvider()

        // Pas de token sur les routes publiques (login, inscription)
        val isPublic = request.url().encodedPath().startsWith("/api/auth/")

        return if (token.isNullOrBlank() || isPublic) {
            chain.proceed(request)
        } else {
            chain.proceed(
                request.newBuilder().header("Authorization", "Bearer $token").build()
            )
        }
    }
}