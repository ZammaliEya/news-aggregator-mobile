package com.example.newsaggregatormobile.data.model

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val categoryIds: List<String>,
    val language: String
)