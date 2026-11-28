package com.example.newsaggregatormobile.data.model

data class ReaderProfile(
    val name: String,
    val email: String,
    val categoryIds: List<String>,
    val categories: List<String>,
    val language: String
)