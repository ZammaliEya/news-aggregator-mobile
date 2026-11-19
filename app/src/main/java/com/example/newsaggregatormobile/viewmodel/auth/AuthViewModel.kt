package com.example.newsaggregatormobile.viewmodel.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsaggregatormobile.data.model.LoginRequest
import com.example.newsaggregatormobile.data.model.LoginResponse
import com.example.newsaggregatormobile.data.model.RegisterRequest
import com.example.newsaggregatormobile.data.model.SendRegistrationCodeRequest
import com.example.newsaggregatormobile.data.model.VerifyRegistrationCodeRequest
import com.example.newsaggregatormobile.data.repository.AuthRepository
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.HttpException
import android.util.Log

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _loginResult = MutableLiveData<LoginResponse?>()
    val loginResult: LiveData<LoginResponse?> = _loginResult

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _registrationCodeSent = MutableLiveData<Boolean?>()
    val registrationCodeSent: LiveData<Boolean?> = _registrationCodeSent

    private val _emailVerified = MutableLiveData<Boolean?>()
    val emailVerified: LiveData<Boolean?> = _emailVerified

    private val _registrationResult = MutableLiveData<LoginResponse?>()
    val registrationResult: LiveData<LoginResponse?> = _registrationResult

    var registrationName: String? = null
    var registrationEmail: String? = null
    var registrationPassword: String? = null

    // Récupérer le message d'erreur envoyé par Spring Boot
    // Récupérer le message d'erreur envoyé par Spring Boot
    private fun getErrorMessage(exception: Exception): String {
        Log.e("AuthVM", "Erreur: ${exception::class.java.simpleName} - ${exception.message}", exception)

        if (exception is HttpException) {
            val errorBody = exception.response()
                ?.errorBody()
                ?.string()

            if (!errorBody.isNullOrBlank()) {
                return try {
                    JSONObject(errorBody).optString(
                        "message",
                        "Une erreur est survenue."
                    )
                } catch (e: Exception) {
                    "Une erreur est survenue."
                }
            }
        }
        return "Impossible de contacter le serveur. Vérifiez votre connexion."
    }

    // Gérer la connexion du lecteur
    fun login(request: LoginRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val response = repository.readerLogin(request)
                _loginResult.value = response
            } catch (e: Exception) {
                _errorMessage.value = getErrorMessage(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Réinitialiser le résultat de connexion
    fun clearLoginResult() {
        _loginResult.value = null
    }

    // Envoyer le code de vérification par e-mail
    fun sendRegistrationCode(request: SendRegistrationCodeRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _registrationCodeSent.value = null
            try {
                repository.sendRegistrationCode(request)
                _registrationCodeSent.value = true
            } catch (e: Exception) {
                _errorMessage.value = getErrorMessage(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Réinitialiser le résultat de l'envoi du code
    fun clearRegistrationCodeSent() {
        _registrationCodeSent.value = null
    }

    // Vérifier le code reçu par e-mail
    fun verifyRegistrationCode(request: VerifyRegistrationCodeRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _emailVerified.value = null
            try {
                repository.verifyRegistrationCode(request)
                _emailVerified.value = true
            } catch (e: Exception) {
                _errorMessage.value = getErrorMessage(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Réinitialiser le résultat de vérification
    fun clearEmailVerificationResult() {
        _emailVerified.value = null
    }

    // Finaliser l'inscription du lecteur
    fun register(request: RegisterRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _registrationResult.value = null
            try {
                val response = repository.register(request)
                _registrationResult.value = response

            } catch (e: Exception) {
                _errorMessage.value = getErrorMessage(e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Réinitialiser le résultat de l'inscription finale
    fun clearRegistrationResult() {
        _registrationResult.value = null
    }
}
