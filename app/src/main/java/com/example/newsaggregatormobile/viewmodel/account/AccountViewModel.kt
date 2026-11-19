package com.example.newsaggregatormobile.viewmodel.account

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsaggregatormobile.data.model.ChangePasswordRequest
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