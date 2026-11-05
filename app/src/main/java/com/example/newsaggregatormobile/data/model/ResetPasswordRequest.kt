package com.example.newsaggregatormobile.data.model


data class ResetPasswordRequest (
    val email: String,
    val code: String,
    val newPassword: String
)
