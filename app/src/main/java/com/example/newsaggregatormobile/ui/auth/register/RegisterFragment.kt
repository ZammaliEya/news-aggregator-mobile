package com.example.newsaggregatormobile.ui.auth.register

import android.os.Bundle
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.SendRegistrationCodeRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.data.repository.AuthRepository
import com.example.newsaggregatormobile.databinding.FragmentRegisterNewslyBinding
import com.example.newsaggregatormobile.viewmodel.auth.AuthViewModel
import com.example.newsaggregatormobile.viewmodel.auth.AuthViewModelFactory

class RegisterFragment : Fragment() {

    private var _binding: FragmentRegisterNewslyBinding? = null
    private val binding get() = _binding!!

    // Partager le même ViewModel entre les fragments du parcours d'authentification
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
        _binding = FragmentRegisterNewslyBinding.inflate(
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
        binding.btnRegister.setOnClickListener {
            validateForm()
        }
        binding.btnGoToLogin.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun validateForm() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()
        val confirmPassword = binding.etConfirmPassword.text.toString()
        binding.tvError.visibility = View.GONE
        when {
            name.isEmpty() -> {
                showError("Veuillez saisir votre nom")
            }

            email.isEmpty() -> {
                showError("Veuillez saisir votre email")
            }

            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                showError("Veuillez saisir un email valide")
            }

            !password.matches(
                Regex("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9\\s])\\S{8,}$")
            ) -> {
                showError(
                    "Le mot de passe doit contenir au moins 8 caractères, une majuscule, une minuscule, un chiffre et un caractère spécial."
                )
            }

            password != confirmPassword -> {
                showError("Les mots de passe ne correspondent pas")
            }

            else -> {
                sendRegistrationCode(name, email, password)
            }
        }
    }

    // Envoyer les informations au ViewModel pour demander le code de vérification
    private fun sendRegistrationCode(name: String, email: String, password: String) {
        val request = SendRegistrationCodeRequest(name = name, email = email, password = password)
        // Conserver temporairement les informations pour les étapes suivantes
        viewModel.registrationName = name
        viewModel.registrationEmail = email
        viewModel.registrationPassword = password
        viewModel.sendRegistrationCode(request)
    }

    // Observer les changements d'état du ViewModel
    private fun observeViewModel() {
        // Gérer l'état de chargement
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.btnRegister.isEnabled = !loading
        }
        // Afficher les messages d'erreur
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrEmpty()) {
                showError(message)
            }
        }

        // Naviguer après l'envoi réussi du code
        viewModel.registrationCodeSent.observe(viewLifecycleOwner) { success ->
            if (success == true) {
                viewModel.clearRegistrationCodeSent()
                findNavController().navigate(
                    R.id.action_registerFragment_to_verifyEmailFragment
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
