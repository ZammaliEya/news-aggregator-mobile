package com.example.newsaggregatormobile.data.repository

import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.data.remote.api.ReportRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import retrofit2.HttpException

// Objet unique : le bouton favori reste synchronisé entre tous les écrans
object FavoriteRepository {
    private val api get() = RetrofitClient.favoritesApi
    private val _ids = MutableStateFlow<Set<String>>(emptySet())
    val ids = _ids.asStateFlow()

    suspend fun refresh() {
        _ids.value = api.getIds().toSet()
    }

    suspend fun getAll(): List<Article> {
        val articles = mutableListOf<Article>()
        var page = 0
        do {
            val response = api.getFavorites(page++, 100)
            articles += response.safeItems
        } while (!response.isLast)
        _ids.value = articles.mapNotNull { it.id }.toSet()
        return articles
    }

    suspend fun setFavorite(id: String, favorite: Boolean) {
        val response = if (favorite) api.add(id) else api.remove(id)
        if (!response.isSuccessful) throw HttpException(response)
        _ids.update { if (favorite) it + id else it - id }
    }

    suspend fun report(id: String, reason: String) {
        api.report(id, ReportRequest(reason))
    }

    fun clear() {
        _ids.value = emptySet()
    }
}