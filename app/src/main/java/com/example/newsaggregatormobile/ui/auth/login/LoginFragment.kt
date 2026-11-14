package com.example.newsaggregatormobile.ui.auth.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.LoginRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.data.repository.AuthRepository
import com.example.newsaggregatormobile.databinding.FragmentLoginNewslyBinding
import com.example.newsaggregatormobile.viewmodel.auth.AuthViewModel
import com.example.newsaggregatormobile.viewmodel.auth.AuthViewModelFactory

class LoginFragment : Fragment() {

    private var _binding: FragmentLoginNewslyBinding? = null
    private val binding get() = _binding!!

    // Utiliser le ViewModel partagé entre les fragments d'authentification
    private val viewModel: AuthViewModel by activityViewModels {
        AuthViewModelFactory(
            AuthRepository(RetrofitClient.authApi)
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginNewslyBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            loginReader()
        }
        binding.btnGoToRegister.setOnClickListener {
            findNavController().navigate(
                R.id.action_loginFragment_to_registerFragment
            )
        }
        binding.btnForgotPassword.setOnClickListener {
            findNavController().navigate(
                R.id.action_loginFragment_to_forgotPasswordFragment
            )
        }
    }

    private fun loginReader() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        if (email.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs.")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Veuillez saisir une adresse e-mail valide.")
            return
        }

        binding.tvError.visibility = View.GONE
        val request = LoginRequest(email = email, password = password)
        viewModel.login(request)
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility =
                if (loading) View.VISIBLE else View.GONE

            binding.btnLogin.isEnabled = !loading
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                showError("Email ou mot de passe incorrect.")
            }
        }

        viewModel.loginResult.observe(viewLifecycleOwner) { response ->
            if (response != null) {
                val prefs = requireActivity().getSharedPreferences(
                    "newsly_session",
                    Context.MODE_PRIVATE
                )
                prefs.edit()
                    .putString("token", response.token)
                    .putString("name", response.name)
                    .putString("email", response.email)
                    .putString("role", response.role)
                    .apply()

                viewModel.clearLoginResult()
                findNavController().navigate(
                    R.id.homeFragment,
                    null,
                    androidx.navigation.navOptions {
                        popUpTo(R.id.loginFragment) {
                            inclusive = true
                        }
                    }
                )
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
