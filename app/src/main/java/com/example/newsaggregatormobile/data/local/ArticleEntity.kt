package com.example.newsaggregatormobile.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.newsaggregatormobile.data.model.Article

@Entity(tableName = "offline_articles")
data class ArticleEntity(

    @PrimaryKey
    val articleId: String,

    val title: String?,
    val link: String?,
    val description: String?,
    val content: String?,
    val publishedAt: String?,
    val sourceName: String?,
    val imageUrl: String?,
    val categoryName: String?,

    val savedAt: Long = System.currentTimeMillis()
)

// Transformer un Article en ArticleEntity
fun Article.toEntity(): ArticleEntity? {
    val stableId = id?.takeIf { it.isNotBlank() }
        ?: link?.takeIf { it.isNotBlank() }
        ?: return null

    return ArticleEntity(
        articleId = stableId,
        title = title,
        link = link,
        description = description,
        content = content,
        publishedAt = publishedAt,
        sourceName = sourceName,
        imageUrl = imageUrl,
        categoryName = categoryName
    )
}

// Transformer un ArticleEntity en Article
fun ArticleEntity.toArticle(): Article {
    return Article(
        id = articleId,
        title = title,
        link = link,
        description = description,
        content = content,
        publishedAt = publishedAt,
        sourceName = sourceName,
        imageUrl = imageUrl,
        categoryName = categoryName
    )
}
