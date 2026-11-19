package com.example.newsaggregatormobile.data.model

data class ArticlePageResponse(
    val items: List<Article>?,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int
) {
    val safeItems: List<Article> get() = items.orEmpty()
    val isLast: Boolean get() = page + 1 >= totalPages
}