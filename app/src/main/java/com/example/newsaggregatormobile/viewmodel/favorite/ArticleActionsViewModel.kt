package com.example.newsaggregatormobile.viewmodel.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.data.repository.FavoriteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import java.io.IOException

class ArticleActionsViewModel : ViewModel() {
    val ids = FavoriteRepository.ids

    private val _favorites = MutableStateFlow<List<Article>?>(null)
    val favorites = _favorites.asStateFlow()

    private val _loadError = MutableStateFlow(false)
    val loadError = _loadError.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    fun refresh() = run("Impossible de récupérer vos favoris.") { FavoriteRepository.refresh() }

    fun loadFavorites() {
        viewModelScope.launch {
            _loadError.value = false
            try {
                _favorites.value = FavoriteRepository.getAll()
            } catch (e: Exception) {
                _loadError.value = true
            }
        }
    }

    fun toggle(id: String) = run("Action impossible. Vérifiez votre connexion.") {
        val add = id !in ids.value
        FavoriteRepository.setFavorite(id, add)
        _message.value = if (add) "Ajouté aux favoris" else "Retiré des favoris"
    }

    fun report(id: String, reason: String) = run("Le signalement n'a pas pu être envoyé.") {
        try {
            FavoriteRepository.report(id, reason)
            _message.value = "Signalement enregistré. Merci."
        } catch (e: HttpException) {
            if (e.code() != 409) throw e
            _message.value = "Vous avez déjà signalé cet article."
        }
    }

    private val _summary = MutableStateFlow<String?>(null)
    val summary = _summary.asStateFlow()

    private val _summaryLoading = MutableStateFlow(false)
    val summaryLoading = _summaryLoading.asStateFlow()

    fun loadSummary(id: String) {
        if (_summaryLoading.value) return
        viewModelScope.launch {
            _summaryLoading.value = true
            try {
                _summary.value = RetrofitClient.articlesApi.getSummary(id).summary
            } catch (e: HttpException) {
                _message.value = if (e.code() == 422) "Cet article est trop court pour être résumé."
                else "Le résumé est indisponible pour le moment."
            } catch (e: IOException) {
                _message.value = "Connexion impossible ou délai dépassé."
            } finally {
                _summaryLoading.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    private fun run(error: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                block()
            } catch (e: Exception) {
                _message.value = error
            }
        }
    }
}