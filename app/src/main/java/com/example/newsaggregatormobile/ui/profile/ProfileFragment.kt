package com.example.newsaggregatormobile.ui.profile

import android.content.Context
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.Category
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.data.repository.AccountRepository
import com.example.newsaggregatormobile.databinding.FragmentProfileBinding
import com.example.newsaggregatormobile.viewmodel.account.AccountViewModel
import com.example.newsaggregatormobile.viewmodel.account.AccountViewModelFactory
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AccountViewModel by viewModels {
        AccountViewModelFactory(AccountRepository(RetrofitClient.accountApi))
    }

    private var isEditing = false
    private val selectedIds = mutableSetOf<String>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentProfileBinding.bind(view)

        applyInsets()
        setupListeners()
        observeViewModel()
        viewModel.loadProfile()
    }

    // L'en-tête descend sous la barre d'état
    private fun applyInsets() {
        val basePadding = binding.headerProfile.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val top = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            binding.headerProfile.updatePadding(top = basePadding + top)
            insets
        }
    }

    private fun setupListeners() {
        binding.btnEditCategories.setOnClickListener { startEditing() }
        binding.btnCancelEdit.setOnClickListener { stopEditing() }
        binding.btnSaveCategories.setOnClickListener { save() }

        binding.itemChangePassword.setOnClickListener {
            findNavController().navigate(R.id.action_profileFragment_to_changePasswordFragment)
        }

        binding.btnLogout.setOnClickListener { confirmLogout() }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnSaveCategories.isEnabled = !loading
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (message.isNullOrBlank()) {
                binding.tvError.visibility = View.GONE
            } else {
                binding.tvError.text = message
                binding.tvError.visibility = View.VISIBLE
            }
        }

        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            if (profile == null) return@observe

            val languageLabel = when (profile.language) {
                "fr" -> "Français"
                "ar" -> "Arabe"
                "en" -> "English"
                else -> profile.language
            }

            // En-tête
            binding.tvAvatar.text = initialsOf(profile.name)
            binding.tvHeaderName.text = profile.name
            binding.tvHeaderEmail.text = profile.email
            binding.tvLanguageBadge.text = languageLabel
            binding.tvLanguageBadge.visibility = View.VISIBLE

            val count = profile.categories.size
            binding.tvCountBadge.text = if (count > 1) "$count catégories" else "$count catégorie"
            binding.tvCountBadge.visibility = View.VISIBLE

            // Informations
            binding.tvName.text = profile.name
            binding.tvEmail.text = profile.email
            binding.tvLanguage.text = languageLabel

            if (!isEditing) renderReadOnlyCategories()
        }

        viewModel.allCategories.observe(viewLifecycleOwner) {
            if (isEditing) renderEditableCategories()
        }

        viewModel.categoriesSaved.observe(viewLifecycleOwner) { saved ->
            if (saved == true) {
                Toast.makeText(requireContext(), "Catégories mises à jour", Toast.LENGTH_SHORT).show()
                viewModel.clearCategoriesSaved()
                stopEditing()
            }
        }
    }

    // ---------- Mode lecture ----------

    private fun renderReadOnlyCategories() {
        binding.chipGroupCategories.removeAllViews()
        val names = viewModel.profile.value?.categories.orEmpty()

        binding.tvCategoriesSubtitle.text = when (names.size) {
            0 -> "Aucune catégorie sélectionnée"
            1 -> "1 catégorie sélectionnée"
            else -> "${names.size} catégories sélectionnées"
        }

        val ctx = requireContext()
        names.forEach { name ->
            binding.chipGroupCategories.addView(
                Chip(ctx).apply {
                    text = name
                    isCheckable = false
                    isClickable = false
                    chipBackgroundColor = ColorStateList.valueOf(
                        ContextCompat.getColor(ctx, R.color.newsly_pill_bg)
                    )
                    setTextColor(ContextCompat.getColor(ctx, R.color.newsly_primary))
                    chipStrokeWidth = 0f
                    chipCornerRadius = 20f * resources.displayMetrics.density
                    textSize = 13f
                }
            )
        }
    }

    // ---------- Mode édition ----------

    private fun startEditing() {
        isEditing = true
        selectedIds.clear()
        selectedIds.addAll(viewModel.profile.value?.categoryIds.orEmpty())

        binding.btnEditCategories.visibility = View.GONE
        binding.layoutEditActions.visibility = View.VISIBLE
        binding.tvCategoriesSubtitle.text = "Choisissez au moins 3 catégories"
        viewModel.clearError()

        viewModel.loadAllCategories()
        renderEditableCategories()
    }

    private fun stopEditing() {
        isEditing = false
        binding.btnEditCategories.visibility = View.VISIBLE
        binding.layoutEditActions.visibility = View.GONE
        viewModel.clearError()
        renderReadOnlyCategories()
    }

    private fun renderEditableCategories() {
        binding.chipGroupCategories.removeAllViews()
        viewModel.allCategories.value.orEmpty().forEach { category ->
            binding.chipGroupCategories.addView(createEditableChip(category))
        }
    }

    private fun createEditableChip(category: Category): Chip {
        val ctx = requireContext()
        val checkedState = intArrayOf(android.R.attr.state_checked)
        val states = arrayOf(checkedState, intArrayOf())

        return Chip(ctx).apply {
            text = category.name
            isCheckable = true
            isChecked = selectedIds.contains(category.id)

            chipBackgroundColor = ColorStateList(
                states,
                intArrayOf(
                    ContextCompat.getColor(ctx, R.color.newsly_primary),
                    ContextCompat.getColor(ctx, R.color.newsly_white)
                )
            )
            setTextColor(
                ColorStateList(
                    states,
                    intArrayOf(
                        ContextCompat.getColor(ctx, R.color.newsly_white),
                        ContextCompat.getColor(ctx, R.color.newsly_text)
                    )
                )
            )
            chipStrokeColor = ColorStateList.valueOf(
                ContextCompat.getColor(ctx, R.color.newsly_input_stroke)
            )
            chipStrokeWidth = resources.displayMetrics.density
            chipMinHeight = 44f * resources.displayMetrics.density
            chipCornerRadius = 22f * resources.displayMetrics.density

            setOnCheckedChangeListener { _, checked ->
                if (checked) selectedIds.add(category.id) else selectedIds.remove(category.id)
            }
        }
    }

    private fun save() {
        if (selectedIds.size < 3) {
            binding.tvError.text = "Veuillez sélectionner au moins 3 catégories."
            binding.tvError.visibility = View.VISIBLE
            return
        }
        binding.tvError.visibility = View.GONE
        viewModel.saveCategories(selectedIds.toList())
    }

    // ---------- Déconnexion ----------

    private fun confirmLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Se déconnecter")
            .setMessage("Voulez-vous vraiment vous déconnecter ?")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Se déconnecter") { _, _ -> logout() }
            .show()
    }

    private fun logout() {
        requireActivity()
            .getSharedPreferences("newsly_session", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()

        val navController = findNavController()
        navController.navigate(
            R.id.loginFragment,
            null,
            navOptions {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        )
    }

    // ---------- Utilitaires ----------

    // "Sarra Ben Ali" -> "SB", "Karim" -> "K"
    private fun initialsOf(name: String): String {
        return name.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { "?" }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}