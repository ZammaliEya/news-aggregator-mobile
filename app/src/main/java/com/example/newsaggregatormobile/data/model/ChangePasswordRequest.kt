package com.example.newsaggregatormobile.data.model

data class ChangePasswordRequest(
    val oldPassword: String,
    val newPassword: String
)