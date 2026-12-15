package com.example.newsaggregatormobile.ui.auth.forgotpassword

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.ForgotPasswordRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.databinding.FragmentForgotPasswordBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Étape 1 : saisie de l'adresse e-mail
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
        binding.btnBackToLogin.setOnClickListener {
            findNavController().popBackStack()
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
                RetrofitClient.authApi.forgotPassword(ForgotPasswordRequest(email))

                // Le fragment peut avoir été quitté pendant l'attente
                if (_binding == null) return@launch

                // Étape 2 : page de vérification du code
                findNavController().navigate(
                    R.id.action_forgotPasswordFragment_to_verifyResetCodeFragment,
                    bundleOf(VerifyResetCodeFragment.ARG_EMAIL to email)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError(
                    "Impossible d'envoyer le code. Vérifiez votre adresse e-mail et votre connexion Internet, puis réessayez."
                )
            } finally {
                _binding?.progressBar?.visibility = View.GONE
                _binding?.btnSendCode?.isEnabled = true
            }
        }
    }

    private fun showError(message: String) {
        _binding?.tvError?.text = message
        _binding?.tvError?.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}