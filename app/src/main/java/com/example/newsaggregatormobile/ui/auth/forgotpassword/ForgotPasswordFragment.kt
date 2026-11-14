package com.example.newsaggregatormobile.ui.auth.forgotpassword

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.ForgotPasswordRequest
import com.example.newsaggregatormobile.data.model.ResetPasswordRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.databinding.FragmentForgotPasswordBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class ForgotPasswordFragment : Fragment() {
    private var _binding: FragmentForgotPasswordBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentForgotPasswordBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
    }

    private fun setupListeners() {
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
            showError(getString(R.string.forgot_email_required))
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Veuillez saisir une adresse e-mail valide.")
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            binding.btnSendCode.isEnabled = false
            binding.tvError.visibility = View.GONE
            try {
                RetrofitClient.authApi.forgotPassword(
                    ForgotPasswordRequest(email)
                )

                binding.tilCode.visibility = View.VISIBLE
                binding.tilNewPassword.visibility = View.VISIBLE
                binding.tilConfirmPassword.visibility = View.VISIBLE
                binding.btnResetPassword.visibility = View.VISIBLE

                Toast.makeText(requireContext(), getString(R.string.forgot_request_sent), Toast.LENGTH_LONG).show()

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                showError("Impossible d'envoyer le code de vérification. Vérifiez votre adresse e-mail et votre connexion Internet, puis réessayez.")

            } finally {
                _binding?.progressBar?.visibility = View.GONE
                _binding?.btnSendCode?.isEnabled = true
            }
        }
    }

    private fun resetPassword() {
        val email = binding.etEmail.text.toString().trim()
        val code = binding.etCode.text.toString().trim()
        val newPassword = binding.etNewPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

        if (email.isEmpty() ||
            !Patterns.EMAIL_ADDRESS.matcher(email).matches()
        ) {
            showError("Veuillez saisir une adresse e-mail valide.")
            return
        }

        if (!code.matches(Regex("^[0-9]{6}$"))) {
            showError("Veuillez saisir un code valide de 6 chiffres.")
            return
        }

        if (newPassword.isEmpty()) {
            showError(getString(R.string.forgot_password_required))
            return
        }

        val passwordRegex =
            Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{8,}$")

        if (!passwordRegex.matches(newPassword)) {
            showError("Le mot de passe doit contenir au moins 8 caractères, une majuscule, une minuscule, un chiffre et un caractère spécial.")
            return
        }

        if (confirmPassword.isEmpty()) {
            showError("Veuillez confirmer votre nouveau mot de passe.")
            return
        }

        if (newPassword != confirmPassword) {
            showError("Les deux mots de passe ne correspondent pas.")
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            binding.btnResetPassword.isEnabled = false
            binding.tvError.visibility = View.GONE
            try {
                // Envoyer la demande au backend
                RetrofitClient.authApi.resetPassword(
                    ResetPasswordRequest(
                        email,
                        code,
                        newPassword
                    )
                )
                Toast.makeText(requireContext(), getString(R.string.forgot_reset_success), Toast.LENGTH_LONG).show()
                findNavController().popBackStack()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError(getString(R.string.forgot_request_error))
            } finally {
                _binding?.progressBar?.visibility = View.GONE
                _binding?.btnResetPassword?.isEnabled = true
            }
        }
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
