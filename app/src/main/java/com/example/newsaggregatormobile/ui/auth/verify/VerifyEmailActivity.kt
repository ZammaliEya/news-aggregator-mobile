package com.example.newsaggregatormobile.ui.auth.verify

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.newsaggregatormobile.data.model.VerifyRegistrationCodeRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.databinding.FragmentVerifyEmailNewslyBinding
import com.example.newsaggregatormobile.ui.auth.interests.InterestsPreviewActivity
import kotlinx.coroutines.launch

class VerifyEmailActivity : AppCompatActivity() {
    private lateinit var binding: FragmentVerifyEmailNewslyBinding
    private lateinit var name: String
    private lateinit var email: String
    private lateinit var password: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentVerifyEmailNewslyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        name = intent.getStringExtra("name") ?: ""
        email = intent.getStringExtra("email") ?: ""
        password = intent.getStringExtra("password") ?: ""
        binding.tvVerificationMessage.text = "Nous avons envoyé un code de vérification à $email"
        binding.btnVerifyCode.setOnClickListener {
            verifyCode()
        }
    }

    private fun verifyCode() {
        val code = binding.etVerificationCode.text.toString().trim()
        binding.tvError.visibility = View.GONE
        if (!code.matches(Regex("^[0-9]{6}$"))) {
            showError("Veuillez saisir un code valide de 6 chiffres.")
            return
        }
        lifecycleScope.launch {
            binding.btnVerifyCode.isEnabled = false
            try {
                val request = VerifyRegistrationCodeRequest(email = email, code = code)
                RetrofitClient.authApi.verifyRegistrationCode(request)
                Toast.makeText(this@VerifyEmailActivity, "Adresse e-mail vérifiée !", Toast.LENGTH_SHORT).show()
                val intent = Intent(this@VerifyEmailActivity, InterestsPreviewActivity::class.java).apply {
                    putExtra("name", name)
                    putExtra("email", email)
                    putExtra("password", password)
                }
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                showError("Code incorrect ou expiré. Veuillez réessayer.")
            } finally {
                binding.btnVerifyCode.isEnabled = true
            }
        }
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
    }
}