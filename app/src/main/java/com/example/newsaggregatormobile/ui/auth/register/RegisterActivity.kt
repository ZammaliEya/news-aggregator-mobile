package com.example.newsaggregatormobile.ui.auth.register

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.newsaggregatormobile.data.model.SendRegistrationCodeRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.databinding.FragmentRegisterNewslyBinding
import com.example.newsaggregatormobile.ui.auth.login.LoginActivity
import com.example.newsaggregatormobile.ui.auth.verify.VerifyEmailActivity
import kotlinx.coroutines.launch
class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: FragmentRegisterNewslyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = FragmentRegisterNewslyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener {
            validateForm()
        }
        binding.btnGoToLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun validateForm() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()
        binding.tvError.visibility = android.view.View.GONE
        when {
            name.isEmpty() -> showError("Veuillez saisir votre nom")
            email.isEmpty() -> showError("Veuillez saisir votre email")
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> showError("Veuillez saisir un email valide")
            !password.matches(Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{8,}$")) -> showError("Le mot de passe doit contenir au moins 8 caractères, une majuscule, une minuscule, un chiffre et un caractère spécial.")
            password != confirmPassword -> showError("Les mots de passe ne correspondent pas")
            else -> sendRegistrationCode(name, email, password)
        }
    }

    private fun sendRegistrationCode(name: String, email: String, password: String) {
        lifecycleScope.launch {
            binding.btnRegister.isEnabled = false
            try {
                val request = SendRegistrationCodeRequest(
                    name = name,
                    email = email,
                    password = password
                )
                RetrofitClient.authApi.sendRegistrationCode(request)
                val intent = Intent(this@RegisterActivity, VerifyEmailActivity::class.java).apply {
                    putExtra("name", name)
                    putExtra("email", email)
                    putExtra("password", password)
                }
                startActivity(intent)
            } catch (e: Exception) {
                showError("Impossible d'envoyer le code. Vérifiez votre connexion ou votre adresse e-mail.")
            } finally {
                binding.btnRegister.isEnabled = true
            }
        }
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = android.view.View.VISIBLE
    }
}
