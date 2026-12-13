package com.example.newsaggregatormobile.viewmodel.account

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsaggregatormobile.data.model.Category
import com.example.newsaggregatormobile.data.model.ChangePasswordRequest
import com.example.newsaggregatormobile.data.model.ReaderProfile
import com.example.newsaggregatormobile.data.repository.AccountRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException

class AccountViewModel(private val repository: AccountRepository) : ViewModel() {

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _passwordChanged = MutableLiveData<Boolean?>()
    val passwordChanged: LiveData<Boolean?> = _passwordChanged

    // --- Profil ---
    private val _profile = MutableLiveData<ReaderProfile?>()
    val profile: LiveData<ReaderProfile?> = _profile

    private val _allCategories = MutableLiveData<List<Category>>(emptyList())
    val allCategories: LiveData<List<Category>> = _allCategories

    private val _categoriesSaved = MutableLiveData<Boolean?>()
    val categoriesSaved: LiveData<Boolean?> = _categoriesSaved

    fun changePassword(oldPassword: String, newPassword: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                repository.changePassword(ChangePasswordRequest(oldPassword, newPassword))
                _passwordChanged.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = parseError(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearPasswordChanged() {
        _passwordChanged.value = null
    }

    fun loadProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _profile.value = repository.getProfile()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = parseError(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadAllCategories() {
        if (!_allCategories.value.isNullOrEmpty()) return
        viewModelScope.launch {
            try {
                _allCategories.value = repository.getAllCategories()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = "Impossible de charger les catégories."
            }
        }
    }

    fun saveCategories(categoryIds: List<String>) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _profile.value = repository.updateCategories(categoryIds)
                _categoriesSaved.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorMessage.value = parseError(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearCategoriesSaved() {
        _categoriesSaved.value = null
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun parseError(e: Exception): String {
        if (e is HttpException) {
            val body = e.response()?.errorBody()?.string()
            if (!body.isNullOrBlank()) {
                return try {
                    JSONObject(body).optString("message", "Une erreur est survenue.")
                } catch (ex: Exception) {
                    "Une erreur est survenue."
                }
            }
        }
        return "Impossible de contacter le serveur. Vérifiez votre connexion."
    }
}