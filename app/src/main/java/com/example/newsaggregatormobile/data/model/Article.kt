package com.example.newsaggregatormobile.data.model
data class Article(
    val id: String?,
    val title: String?,
    val link: String?,
    val description: String?,
    val content: String? = null,
    val publishedAt: String?,
    val sourceName: String?,
    val imageUrl: String?,
    val categoryName: String?
)