package com.example.newsaggregatormobile.ui.auth.forgotpassword

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.ResetPasswordRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.databinding.FragmentResetPasswordBinding
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Étape 3 : choix du nouveau mot de passe (le code a déjà été vérifié à l'étape 2)
class ResetPasswordFragment : Fragment() {

    private var _binding: FragmentResetPasswordBinding? = null
    private val binding get() = _binding!!

    private val email: String by lazy {
        arguments?.getString(ARG_EMAIL).orEmpty()
    }
    private val code: String by lazy {
        arguments?.getString(ARG_CODE).orEmpty()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResetPasswordBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Sans e-mail ni code, on revient en arrière
        if (email.isBlank() || code.isBlank()) {
            findNavController().popBackStack()
            return
        }

        binding.btnResetPassword.setOnClickListener { resetPassword() }
    }

    private fun resetPassword() {
        val newPassword = binding.etNewPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()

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
            setLoading(true)
            try {
                RetrofitClient.authApi.resetPassword(
                    ResetPasswordRequest(email, code, newPassword)
                )

                if (_binding == null) return@launch

                Toast.makeText(
                    requireContext(),
                    getString(R.string.forgot_reset_success),
                    Toast.LENGTH_LONG
                ).show()

                // Retour à l'écran de connexion (on quitte les trois étapes)
                val navController = findNavController()
                if (!navController.popBackStack(R.id.loginFragment, false)) {
                    navController.navigate(R.id.loginFragment)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError("Le code a expiré ou n'est plus valide. Revenez en arrière pour demander un nouveau code.")
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        _binding?.apply {
            progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            btnResetPassword.isEnabled = !loading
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
        const val ARG_CODE = "code"
    }
}