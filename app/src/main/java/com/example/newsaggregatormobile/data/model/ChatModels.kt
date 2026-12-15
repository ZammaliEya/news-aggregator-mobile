package com.example.newsaggregatormobile.data.model

data class ChatRequest(
    val questionId: String,
    val categoryIds: List<String> = emptyList()
)

data class ChatSource(
    val id: String,
    val title: String,
    val sourceName: String? = null,
    val link: String? = null
)

data class ChatResponse(
    val answer: String,
    val sources: List<ChatSource> = emptyList()
)