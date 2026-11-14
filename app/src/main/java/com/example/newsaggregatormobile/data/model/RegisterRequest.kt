package com.example.newsaggregatormobile.data.model

data class RegisterRequest (
    val name: String,
    val email: String,
    val password: String,
    val topicCodes: List<String>,
    val language: String
)
