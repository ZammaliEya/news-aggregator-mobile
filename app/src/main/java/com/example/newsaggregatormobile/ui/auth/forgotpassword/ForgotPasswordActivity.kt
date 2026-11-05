package com.example.newsaggregatormobile.ui.auth.forgotpassword

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.ForgotPasswordRequest
import com.example.newsaggregatormobile.data.model.ResetPasswordRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.databinding.FragmentForgotPasswordBinding
import kotlinx.coroutines.launch

class ForgotPasswordActivity : AppCompatActivity() {
    private lateinit var binding: FragmentForgotPasswordBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSendCode.setOnClickListener {
            sendCode()
        }
        binding.btnResetPassword.setOnClickListener {
            resetPassword()
        }
    }

    private fun sendCode() {
        val email = binding.etEmail.text.toString().trim()
        if (email.isEmpty()) {
            binding.tvError.text = getString(R.string.forgot_email_required)
            binding.tvError.visibility = View.VISIBLE
            return
        }
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            binding.btnSendCode.isEnabled = false
            binding.tvError.visibility = View.GONE
            try {
                RetrofitClient.authApi.forgotPassword(
                    ForgotPasswordRequest(email)
                )
                binding.tilCode.visibility = View.VISIBLE
                binding.tilNewPassword.visibility = View.VISIBLE
                binding.btnResetPassword.visibility = View.VISIBLE

                Toast.makeText(this@ForgotPasswordActivity, getString(R.string.forgot_request_sent), Toast.LENGTH_LONG).show()

            } catch (e: Exception) {
                binding.tvError.text = e.message ?: "Erreur inconnue"
                binding.tvError.visibility = View.VISIBLE
                e.printStackTrace()
            }finally {
                binding.progressBar.visibility = View.GONE
                binding.btnSendCode.isEnabled = true
            }
        }
    }
    private fun resetPassword() {
        val email = binding.etEmail.text.toString().trim()
        val code = binding.etCode.text.toString().trim()
        val newPassword = binding.etNewPassword.text.toString()
        if (code.isEmpty()) {
            binding.tvError.text = getString(R.string.forgot_code_required)
            binding.tvError.visibility = View.VISIBLE
            return
        }
        if (newPassword.isEmpty()) {
            binding.tvError.text = getString(R.string.forgot_password_required)
            binding.tvError.visibility = View.VISIBLE
            return
        }
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            binding.btnResetPassword.isEnabled = false
            binding.tvError.visibility = View.GONE
            try {
                RetrofitClient.authApi.resetPassword(ResetPasswordRequest(email, code, newPassword)
                )
                Toast.makeText(this@ForgotPasswordActivity, getString(R.string.forgot_reset_success), Toast.LENGTH_LONG).show()
                finish()
            } catch (e: Exception) {
                binding.tvError.text =
                    getString(R.string.forgot_request_error)
                binding.tvError.visibility = View.VISIBLE
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.btnResetPassword.isEnabled = true
            }
        }
    }
}