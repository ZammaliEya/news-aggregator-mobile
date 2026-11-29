package com.example.newsaggregatormobile.data.repository

import com.example.newsaggregatormobile.data.local.ArticleDao
import com.example.newsaggregatormobile.data.local.toArticle
import com.example.newsaggregatormobile.data.local.toEntity
import com.example.newsaggregatormobile.data.model.Article
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineArticleRepository(private val articleDao: ArticleDao) {

    // Enregistrer un article hors ligne
    suspend fun saveArticle(article: Article): Boolean {
        val entity = article.toEntity() ?: return false
        articleDao.saveArticle(entity)
        return true
    }

    // Récupérer tous les articles sauvegardés
    fun getAllOfflineArticles(): Flow<List<Article>> {
        return articleDao.getAllOfflineArticles().map { articles ->
            articles.map { entity ->
                entity.toArticle()
            }
        }
    }

    // Vérifier si un article est déjà sauvegardé
    suspend fun isArticleSaved(article: Article): Boolean {
        val entity = article.toEntity() ?: return false
        return articleDao.isArticleSaved(entity.articleId)
    }

    // Supprimer un article sauvegardé
    suspend fun deleteArticle(article: Article) {
        val entity = article.toEntity() ?: return
        articleDao.deleteArticle(entity.articleId)
    }

    // Supprimer tous les articles sauvegardés
    suspend fun deleteAllArticles() {
        articleDao.deleteAllArticles()
    }
}
