
package com.example.newsaggregatormobile.viewmodel.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.data.model.ReaderProfile
import com.example.newsaggregatormobile.data.remote.api.AccountApi
import com.example.newsaggregatormobile.data.repository.ArticleRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: ArticleRepository,
    private val accountApi: AccountApi
) : ViewModel() {

    // Catégorie sélectionnée : null signifie Toutes
    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    val selectedCategoryId: StateFlow<String?> = _selectedCategoryId.asStateFlow()

    // Articles rechargés selon la catégorie sélectionnée
    val articles: Flow<PagingData<Article>> =
        _selectedCategoryId.flatMapLatest { categoryId -> repository.getFeed(categoryId) }.cachedIn(viewModelScope)

    // Profil du lecteur
    private val _profile = MutableStateFlow<ReaderProfile?>(null)
    val profile: StateFlow<ReaderProfile?> = _profile.asStateFlow()

    // Chargement du profil
    private val _profileLoading = MutableStateFlow(true)
    val profileLoading: StateFlow<Boolean> =
        _profileLoading.asStateFlow()

    // Erreur éventuelle
    private val _profileError = MutableStateFlow<String?>(null)
    val profileError: StateFlow<String?> =
        _profileError.asStateFlow()

    init {
        loadProfile()
    }

    fun selectCategory(categoryId: String?) {
        _selectedCategoryId.value = categoryId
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
