package com.example.newsaggregatormobile.viewmodel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.data.model.ReaderProfile
import com.example.newsaggregatormobile.data.remote.api.AccountApi
import com.example.newsaggregatormobile.data.repository.ArticleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(repository: ArticleRepository, private val accountApi: AccountApi) : ViewModel() {
    // Chargement des articles
    val articles: Flow<PagingData<Article>> = repository.getFeed().cachedIn(viewModelScope)

    // Profil du lecteur
    private val _profile = MutableStateFlow<ReaderProfile?>(null)
    val profile: StateFlow<ReaderProfile?> = _profile.asStateFlow()

    // État du chargement du profil
    private val _profileLoading = MutableStateFlow(true)
    val profileLoading: StateFlow<Boolean> = _profileLoading.asStateFlow()

    // Erreur éventuelle
    private val _profileError = MutableStateFlow<String?>(null)
    val profileError: StateFlow<String?> = _profileError.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _profileLoading.value = true
            _profileError.value = null

            try {
                _profile.value = accountApi.getProfile()
            } catch (e: Exception) {
                _profileError.value =
                    e.message ?: "Impossible de récupérer votre profil."
            } finally {
                _profileLoading.value = false
            }
        }
    }
}
