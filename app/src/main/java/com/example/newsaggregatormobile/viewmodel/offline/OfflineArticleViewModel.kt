package com.example.newsaggregatormobile.viewmodel.offline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.data.repository.OfflineArticleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OfflineArticleViewModel(
    private val repository: OfflineArticleRepository
) : ViewModel() {

    // État de la sauvegarde
    private val _saveMessage = MutableStateFlow<String?>(null)
    val saveMessage: StateFlow<String?> = _saveMessage.asStateFlow()

    // Liste des articles sauvegardés
    val offlineArticles = repository.getAllOfflineArticles()

    // Enregistrer un article
    fun saveArticle(article: Article) {

        viewModelScope.launch {
            try {
                val saved = repository.saveArticle(article)
                _saveMessage.value = if (saved) {
                    "Article enregistré hors ligne."
                } else {
                    "Impossible d'enregistrer cet article."
                }

            } catch (e: Exception) {
                _saveMessage.value =
                    "Une erreur est survenue pendant la sauvegarde."
            }
        }
    }

    // Vérifier si un article est déjà enregistré
    fun checkIfSaved(article: Article, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                onResult(repository.isArticleSaved(article))
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }

    // Supprimer un article
    fun deleteArticle(article: Article) {
        viewModelScope.launch {
            repository.deleteArticle(article)
        }
    }

    // Réinitialiser le message
    fun clearSaveMessage() {
        _saveMessage.value = null
    }
}
