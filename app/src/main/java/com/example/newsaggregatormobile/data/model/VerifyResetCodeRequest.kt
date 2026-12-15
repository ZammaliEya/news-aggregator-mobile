package com.example.newsaggregatormobile.data.model

data class VerifyResetCodeRequest(
    val email: String,
    val code: String
)