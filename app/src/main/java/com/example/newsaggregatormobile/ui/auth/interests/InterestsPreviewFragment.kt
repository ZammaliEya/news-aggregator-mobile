package com.example.newsaggregatormobile.ui.auth.interests

import android.content.Context
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.RegisterRequest
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.data.repository.AuthRepository
import com.example.newsaggregatormobile.databinding.FragmentInterestsNewslyBinding
import com.example.newsaggregatormobile.viewmodel.auth.AuthViewModel
import com.example.newsaggregatormobile.viewmodel.auth.AuthViewModelFactory
import com.google.android.material.chip.Chip
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class InterestsPreviewFragment : Fragment() {

    private var _binding: FragmentInterestsNewslyBinding? = null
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
        _binding = FragmentInterestsNewslyBinding.inflate(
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
        loadCategories()
    }

    private fun setupListeners() {
        binding.btnContinue.setOnClickListener {
            continueRegistration()
        }
    }

    private fun loadCategories() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvError.visibility = View.GONE

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val response = RetrofitClient.categoryApi.getAllCategories()

                if (!response.isSuccessful) {
                    throw Exception("Erreur HTTP : ${response.code()}")
                }

                val categories = response.body()
                    ?: throw Exception("Aucune catégorie reçue.")

                binding.chipGroupTopics.removeAllViews()

                categories.forEach { category ->
                    val chip = Chip(requireContext()).apply {
                        text = category.name
                        tag = category.id
                        isCheckable = true
                        isChecked = false

                        chipBackgroundColor = ColorStateList(
                            arrayOf(
                                intArrayOf(android.R.attr.state_checked),
                                intArrayOf()
                            ),
                            intArrayOf(
                                ContextCompat.getColor(
                                    requireContext(),
                                    R.color.newsly_primary
                                ),
                                ContextCompat.getColor(
                                    requireContext(),
                                    R.color.newsly_white
                                )
                            )
                        )

                        setTextColor(
                            ColorStateList(
                                arrayOf(
                                    intArrayOf(android.R.attr.state_checked),
                                    intArrayOf()
                                ),
                                intArrayOf(
                                    ContextCompat.getColor(
                                        requireContext(),
                                        R.color.newsly_white
                                    ),
                                    ContextCompat.getColor(
                                        requireContext(),
                                        R.color.newsly_text
                                    )
                                )
                            )
                        )

                        chipStrokeColor = ColorStateList.valueOf(
                            ContextCompat.getColor(
                                requireContext(),
                                R.color.newsly_input_stroke
                            )
                        )

                        chipStrokeWidth =
                            resources.displayMetrics.density

                        chipCornerRadius =
                            22f * resources.displayMetrics.density

                        chipMinHeight =
                            44f * resources.displayMetrics.density

                        textSize = 14f
                    }

                    binding.chipGroupTopics.addView(chip)
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                showError(
                    "Impossible de charger les catégories. Vérifiez votre connexion."
                )
            } finally {
                _binding?.progressBar?.visibility = View.GONE
            }
        }
    }

    private fun continueRegistration() {

        val selectedCategoryIds =
            (0 until binding.chipGroupTopics.childCount)
                .map {
                    binding.chipGroupTopics.getChildAt(it) as Chip
                }
                .filter { it.isChecked }
                .mapNotNull { it.tag as? String }

        if (selectedCategoryIds.size < 3) {
            showError("Veuillez sélectionner au moins 3 catégories.")
            return
        }

        val selectedLanguage = when (
            binding.chipGroupLanguage.checkedChipId
        ) {
            R.id.chipLangFr -> "fr"
            R.id.chipLangAr -> "ar"
            R.id.chipLangEn -> "en"
            else -> null
        }

        if (selectedLanguage == null) {
            showError("Veuillez sélectionner une langue.")
            return
        }

        val name = viewModel.registrationName
        val email = viewModel.registrationEmail
        val password = viewModel.registrationPassword

        if (
            name.isNullOrBlank() ||
            email.isNullOrBlank() ||
            password.isNullOrBlank()
        ) {
            showError(
                "Informations d'inscription introuvables. Veuillez recommencer."
            )
            return
        }

        binding.tvError.visibility = View.GONE

        viewModel.register(
            RegisterRequest(
                name = name,
                email = email,
                password = password,
                categoryIds = selectedCategoryIds,
                language = selectedLanguage
            )
        )
    }

    private fun observeViewModel() {

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.btnContinue.isEnabled = !loading
            binding.progressBar.visibility =
                if (loading) View.VISIBLE else View.GONE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                showError(message)
            }
        }

        viewModel.registrationResult.observe(viewLifecycleOwner) { response ->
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

                Toast.makeText(
                    requireContext(),
                    "Inscription réussie ! Bienvenue ${response.name}",
                    Toast.LENGTH_LONG
                ).show()

                viewModel.clearRegistrationResult()

                findNavController().navigate(
                    R.id.action_interests_preview_fragment_to_home_fragment,
                    null,
                    navOptions {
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
