package com.example.newsaggregatormobile.ui.account

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.data.repository.AccountRepository
import com.example.newsaggregatormobile.databinding.FragmentChangePasswordBinding
import com.example.newsaggregatormobile.viewmodel.account.AccountViewModel
import com.example.newsaggregatormobile.viewmodel.account.AccountViewModelFactory

class ChangePasswordFragment : Fragment() {
    private var _binding: FragmentChangePasswordBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AccountViewModel by viewModels {
        AccountViewModelFactory(AccountRepository(RetrofitClient.accountApi))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentChangePasswordBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSave.setOnClickListener { submit() }
        binding.btnCancel.setOnClickListener { findNavController().popBackStack() }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.btnSave.isEnabled = !loading
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) showError(message)
        }

        viewModel.passwordChanged.observe(viewLifecycleOwner) { done ->
            if (done == true) {
                Toast.makeText(requireContext(), "Mot de passe modifié", Toast.LENGTH_LONG).show()
                viewModel.clearPasswordChanged()
                findNavController().popBackStack()
            }
        }
    }

    private fun submit() {
        val oldPassword = binding.etOldPassword.text?.toString().orEmpty()
        val newPassword = binding.etNewPassword.text?.toString().orEmpty()
        val confirm = binding.etConfirmPassword.text?.toString().orEmpty()

        when {
            oldPassword.isBlank() || newPassword.isBlank() || confirm.isBlank() ->
                showError("Veuillez remplir tous les champs.")
            newPassword != confirm ->
                showError("La confirmation ne correspond pas au nouveau mot de passe.")
            newPassword.length < 8 || !newPassword.any { it.isLetter() } || !newPassword.any { it.isDigit() } ->
                showError("Mot de passe trop faible : 8 caractères minimum, avec au moins une lettre et un chiffre.")
            else -> {
                binding.tvError.visibility = View.GONE
                viewModel.changePassword(oldPassword, newPassword)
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