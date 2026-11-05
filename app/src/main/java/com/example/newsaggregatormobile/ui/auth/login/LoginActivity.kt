
package com.example.newsaggregatormobile.ui.auth.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.newsaggregatormobile.data.model.LoginRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.databinding.FragmentLoginNewslyBinding
import com.example.newsaggregatormobile.ui.auth.forgotpassword.ForgotPasswordActivity
import com.example.newsaggregatormobile.ui.auth.register.RegisterActivity
import com.example.newsaggregatormobile.ui.home.HomeActivity
import kotlinx.coroutines.launch
import retrofit2.http.GET

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: FragmentLoginNewslyBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentLoginNewslyBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnLogin.setOnClickListener {
            loginReader()
        }
        binding.btnGoToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
        binding.btnForgotPassword.setOnClickListener {
            val intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }
    }

    private fun loginReader() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        if (email.isEmpty() || password.isEmpty()) {
            binding.tvError.text = "Veuillez remplir tous les champs."
            binding.tvError.visibility = View.VISIBLE
            return
        }
        binding.tvError.visibility = View.GONE
        val request = LoginRequest(
            email = email,
            password = password
        )
        lifecycleScope.launch {

            binding.btnLogin.isEnabled = false
            binding.progressBar.visibility = View.VISIBLE
            try {
                val response = RetrofitClient.authApi.readerLogin(request)
                // Sauvegarder la session
                val prefs = getSharedPreferences("newsly_session", MODE_PRIVATE)
                prefs.edit()
                    .putString("token", response.token)
                    .putString("name", response.name)
                    .putString("email", response.email)
                    .putString("role", response.role)
                    .apply()
                // Ouvrir Home
                val homeIntent = Intent(
                    this@LoginActivity,
                    HomeActivity::class.java
                ).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                }

                startActivity(homeIntent)
            } catch (e: Exception) {
                binding.tvError.text =
                    "Email ou mot de passe incorrect."
                binding.tvError.visibility = View.VISIBLE
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnLogin.isEnabled = true
            }
        }
    }
}