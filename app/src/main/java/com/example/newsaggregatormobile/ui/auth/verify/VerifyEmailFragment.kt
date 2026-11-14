package com.example.newsaggregatormobile.ui.auth.verify

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.SendRegistrationCodeRequest
import com.example.newsaggregatormobile.data.model.VerifyRegistrationCodeRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.data.repository.AuthRepository
import com.example.newsaggregatormobile.databinding.FragmentVerifyEmailNewslyBinding
import com.example.newsaggregatormobile.viewmodel.auth.AuthViewModel
import com.example.newsaggregatormobile.viewmodel.auth.AuthViewModelFactory

class VerifyEmailFragment : Fragment() {
    private var _binding: FragmentVerifyEmailNewslyBinding? = null
    private val binding get() = _binding!!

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
        _binding = FragmentVerifyEmailNewslyBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        displayEmail()
        setupListeners()
        observeViewModel()
    }

    private fun displayEmail() {
        val email = viewModel.registrationEmail

        if (email.isNullOrBlank()) {
            showError(
                "Informations d'inscription introuvables. Veuillez recommencer."
            )
            binding.btnVerifyCode.isEnabled = false
            return
        }

        binding.tvVerificationMessage.text =
            "Nous avons envoyé un code de vérification à $email"
    }

    private fun setupListeners() {

        binding.btnVerifyCode.setOnClickListener {
            verifyCode()
        }

        binding.btnResendCode.setOnClickListener {
            resendCode()
        }
    }

    private fun verifyCode() {
        val code = binding.etVerificationCode.text.toString().trim()
        val email = viewModel.registrationEmail
        binding.tvError.visibility = View.GONE

        if (email.isNullOrBlank()) {
            showError("Adresse e-mail introuvable. Veuillez recommencer l'inscription.")
            return
        }

        if (!code.matches(Regex("^[0-9]{6}$"))) {
            showError("Veuillez saisir un code valide de 6 chiffres.")
            return
        }

        val request = VerifyRegistrationCodeRequest(email = email, code = code)
        viewModel.verifyRegistrationCode(request)
    }

    private fun resendCode() {
        val name = viewModel.registrationName
        val email = viewModel.registrationEmail
        val password = viewModel.registrationPassword

        if (name.isNullOrBlank() ||
            email.isNullOrBlank() ||
            password.isNullOrBlank()
        ) {
            showError("Informations d'inscription introuvables. Veuillez recommencer.")
            return
        }

        val request = SendRegistrationCodeRequest(name = name, email = email, password = password)
        viewModel.sendRegistrationCode(request)
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.btnVerifyCode.isEnabled = !loading
            binding.btnResendCode.isEnabled = !loading
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                showError(message)
            }
        }

        viewModel.registrationCodeSent.observe(viewLifecycleOwner) { success ->
            if (success == true) {
                viewModel.clearRegistrationCodeSent()
                binding.etVerificationCode.text?.clear()
                binding.tvError.visibility = View.GONE
                Toast.makeText(requireContext(), "Un nouveau code a été envoyé.", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.emailVerified.observe(viewLifecycleOwner) { success ->
            if (success == true) {
                viewModel.clearEmailVerificationResult()
                Toast.makeText(requireContext(), "Adresse e-mail vérifiée !", Toast.LENGTH_SHORT).show()
                findNavController().navigate(
                    R.id.action_verifyEmailFragment_to_interestsPreviewFragment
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
