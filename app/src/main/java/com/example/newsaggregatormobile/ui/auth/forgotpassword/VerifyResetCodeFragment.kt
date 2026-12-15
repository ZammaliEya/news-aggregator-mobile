package com.example.newsaggregatormobile.ui.auth.forgotpassword

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.ForgotPasswordRequest
import com.example.newsaggregatormobile.data.model.VerifyResetCodeRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.databinding.FragmentVerifyResetCodeBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Étape 2 : vérification du code reçu par e-mail
class VerifyResetCodeFragment : Fragment() {

    private var _binding: FragmentVerifyResetCodeBinding? = null
    private val binding get() = _binding!!

    private val email: String by lazy {
        arguments?.getString(ARG_EMAIL).orEmpty()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentVerifyResetCodeBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Sans adresse e-mail, on revient à l'étape 1
        if (email.isBlank()) {
            findNavController().popBackStack()
            return
        }

        binding.tvResetMessage.text =
            "Nous avons envoyé un code de vérification à $email"

        binding.btnVerifyCode.setOnClickListener { verifyCode() }
        binding.btnResendCode.setOnClickListener { resendCode() }
    }

    private fun verifyCode() {
        val code = binding.etCode.text.toString().trim()

        if (!code.matches(Regex("^[0-9]{6}$"))) {
            showError("Veuillez saisir un code valide de 6 chiffres.")
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            setLoading(true)
            try {
                RetrofitClient.authApi.verifyResetCode(VerifyResetCodeRequest(email, code))

                if (_binding == null) return@launch

                // Étape 3 : choix du nouveau mot de passe
                findNavController().navigate(
                    R.id.action_verifyResetCodeFragment_to_resetPasswordFragment,
                    bundleOf(
                        ResetPasswordFragment.ARG_EMAIL to email,
                        ResetPasswordFragment.ARG_CODE to code
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError("Code incorrect ou expiré. Vérifiez le code ou demandez-en un nouveau.")
            } finally {
                setLoading(false)
            }
        }
    }

    private fun resendCode() {
        viewLifecycleOwner.lifecycleScope.launch {
            setLoading(true)
            try {
                RetrofitClient.authApi.forgotPassword(ForgotPasswordRequest(email))
                _binding?.etCode?.text?.clear()
                Toast.makeText(
                    requireContext(),
                    getString(R.string.forgot_request_sent),
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError("Impossible de renvoyer le code. Vérifiez votre connexion Internet, puis réessayez.")
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        _binding?.apply {
            progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            btnVerifyCode.isEnabled = !loading
            btnResendCode.isEnabled = !loading
            if (loading) tvError.visibility = View.GONE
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

    companion object {
        const val ARG_EMAIL = "email"
    }
}