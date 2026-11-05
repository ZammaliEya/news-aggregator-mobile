package com.example.newsaggregatormobile.data.model

data class LoginResponse (
    val token: String,
    val name: String,
    val email: String,
    val role: String
)
