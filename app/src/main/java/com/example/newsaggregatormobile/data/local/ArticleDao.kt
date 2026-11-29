package com.example.newsaggregatormobile.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ArticleDao {

    // Enregistrer un article.
    // Si l'article existe déjà, ses informations seront remplacées.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveArticle(article: ArticleEntity)

    // Récupérer tous les articles sauvegardés.
    // Les plus récents apparaissent en premier.
    @Query("SELECT * FROM offline_articles ORDER BY savedAt DESC")
    fun getAllOfflineArticles(): Flow<List<ArticleEntity>>

    // Récupérer un article à partir de son identifiant.
    @Query("SELECT * FROM offline_articles WHERE articleId = :id")
    suspend fun getArticleById(id: String): ArticleEntity?

    // Vérifier si un article est déjà sauvegardé.
    @Query("SELECT EXISTS(SELECT 1 FROM offline_articles WHERE articleId = :id)")
    suspend fun isArticleSaved(id: String): Boolean

    // Supprimer un article.
    @Query("DELETE FROM offline_articles WHERE articleId = :id")
    suspend fun deleteArticle(id: String)

    // Supprimer tous les articles sauvegardés.
    @Query("DELETE FROM offline_articles")
    suspend fun deleteAllArticles()
}
