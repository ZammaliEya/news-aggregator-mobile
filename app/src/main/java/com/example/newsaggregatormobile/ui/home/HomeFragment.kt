package com.example.newsaggregatormobile.ui.home

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import androidx.annotation.StringRes
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager

import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.data.model.ReaderProfile
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.data.repository.ArticleRepository
import com.example.newsaggregatormobile.data.repository.FavoriteRepository
import com.example.newsaggregatormobile.databinding.FragmentHomeBinding
import com.example.newsaggregatormobile.ui.common.observe
import com.example.newsaggregatormobile.ui.common.observeMessages
import com.example.newsaggregatormobile.ui.common.showReportDialog
import com.example.newsaggregatormobile.ui.common.toDetailsBundle
import com.example.newsaggregatormobile.util.NetworkUtils
import com.example.newsaggregatormobile.viewmodel.favorite.ArticleActionsViewModel
import com.example.newsaggregatormobile.viewmodel.home.HomeViewModel
import com.example.newsaggregatormobile.viewmodel.home.HomeViewModelFactory

import com.google.android.material.chip.Chip
import com.google.android.material.snackbar.Snackbar

import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class HomeFragment : Fragment() {

    // --------------------------------------------------
    // 1. Variables et ViewModel
    // --------------------------------------------------

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory(
            ArticleRepository(RetrofitClient.articlesApi),
            RetrofitClient.accountApi
        )
    }

    private val actionsViewModel: ArticleActionsViewModel by viewModels()

    // Identifiants des catégories du lecteur, transmis au chatbot
    private var categoryIds: List<String> = emptyList()

    private val adapter = ArticleAdapter(
        onArticleClick = { article -> openArticleDetails(article) },
        onOriginalClick = { article -> openArticle(article) },
        onFavoriteClick = { id -> actionsViewModel.toggle(id) },
        onReportClick = { id ->
            showReportDialog { reason -> actionsViewModel.report(id, reason) }
        }
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupHeader()
        setupListeners()
        observeArticles()
        observeLoadState()
        observeProfile()
        observe(actionsViewModel.ids) { adapter.favoriteIds = it }
        observeMessages(actionsViewModel)
    }

    // Recharger au retour sur l'écran : état des favoris et articles masqués
    override fun onResume() {
        super.onResume()
        actionsViewModel.refresh()
        adapter.refresh()
    }

    override fun onDestroyView() {
        binding.recyclerArticles.adapter = null
        super.onDestroyView()
        _binding = null
    }

    // Afficher la date
    private fun setupHeader() {
        val formatter = DateTimeFormatter.ofPattern(
            "EEEE d MMMM",
            Locale.FRENCH
        )
        binding.textDate.text =
            LocalDate.now().format(formatter).uppercase(Locale.FRENCH)
    }

    // Configurer la liste des articles
    private fun setupRecyclerView() {
        binding.recyclerArticles.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerArticles.adapter =
            adapter.withLoadStateFooter(
                ArticleLoadStateAdapter {
                    adapter.retry()
                }
            )
    }

    // Configurer les boutons
    private fun setupListeners() {
        binding.btnLogout.setOnClickListener {
            logout()
        }
        binding.fabChat.setOnClickListener {
            openChat()
        }
        binding.buttonRetry.setOnClickListener {
            adapter.retry()
        }
        binding.btnSearch.setOnClickListener {
            if (binding.editSearch.visibility == View.GONE) {
                binding.editSearch.visibility = View.VISIBLE
                binding.editSearch.requestFocus()
            } else {
                binding.editSearch.visibility = View.GONE
                binding.editSearch.text.clear()
            }
        }
    }

    // Observer les articles avec Paging
    private fun observeArticles() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.articles.collectLatest { pagingData ->
                    adapter.submitData(pagingData)
                }
            }
        }
    }

    // Observer les états de chargement
    private fun observeLoadState() {
        adapter.addLoadStateListener { states ->
            val b = _binding ?: return@addLoadStateListener
            val refresh = states.refresh

            if (refresh is LoadState.Error) {
                Log.e(
                    "FeedVM",
                    "Erreur fil: ${refresh.error::class.java.simpleName} - ${refresh.error.message}",
                    refresh.error
                )
            }
            val isEmpty = refresh is LoadState.NotLoading && adapter.itemCount == 0
            b.progressInitial.isVisible = refresh is LoadState.Loading && adapter.itemCount == 0
            b.layoutError.isVisible = refresh is LoadState.Error && adapter.itemCount == 0
            b.textEmpty.isVisible = isEmpty
            b.recyclerArticles.isVisible = !isEmpty
        }
    }

    // Récupérer le profil du lecteur
    private fun observeProfile() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.profile.collectLatest { profile ->
                    if (profile != null) {
                        displayCategories(profile)
                    }
                }
            }
        }
    }

    // Afficher les catégories dynamiques
    private fun displayCategories(profile: ReaderProfile) {
        categoryIds = profile.categoryIds.toList()

        val chipGroup = binding.chipGroupCategories
        chipGroup.removeAllViews()
        chipGroup.isSingleSelection = true
        val primaryColor = resources.getColor(R.color.newsly_text, requireContext().theme)
        val whiteColor = resources.getColor(R.color.newsly_white, requireContext().theme)

        // Fonction pour créer une chip
        fun createChip(label: String, categoryId: String?) {
            val chip = Chip(requireContext()).apply {
                id = View.generateViewId()
                text = label
                isCheckable = true
                isClickable = true

                shapeAppearanceModel = shapeAppearanceModel
                    .toBuilder()
                    .setAllCornerSizes(50f)
                    .build()

                // Couleur selon la sélection
                chipBackgroundColor = ColorStateList(
                    arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                    intArrayOf(primaryColor, whiteColor)
                )
                setTextColor(
                    ColorStateList(
                        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                        intArrayOf(whiteColor, primaryColor)
                    )
                )
                // Filtrer les articles au clic
                setOnClickListener {
                    viewModel.selectCategory(categoryId)
                }
            }
            chipGroup.addView(chip)
        }

        // Première chip : toutes les catégories
        createChip("Toutes", null)
        // Chips des catégories préférées du lecteur
        profile.categories.forEachIndexed { index, categoryName ->
            val categoryId = profile.categoryIds.getOrNull(index)
                ?: return@forEachIndexed

            createChip(categoryName, categoryId)
        }
        // Sélectionner "Toutes" au démarrage
        val firstChip = chipGroup.getChildAt(0) as? Chip

        firstChip?.let {
            chipGroup.check(it.id)
        }
        viewModel.selectCategory(null)
    }

    // Navigation vers les détails d'un article
    private fun openArticleDetails(article: Article) {
        findNavController().navigate(
            R.id.action_homeFragment_to_articleDetailsFragment,
            article.toDetailsBundle()
        )
    }

    // Navigation vers le chatbot
    private fun openChat() {
        findNavController().navigate(
            R.id.action_homeFragment_to_chatFragment,
            bundleOf("categoryIds" to categoryIds.toTypedArray())
        )
    }

    // Ouverture de l'article original
    private fun openArticle(article: Article) {
        val uri = article.link
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { Uri.parse(it) }

        // On accepte uniquement les liens HTTP et HTTPS
        if (uri == null || (uri.scheme != "http" && uri.scheme != "https")) {
            showMessage(R.string.newsly_link_unavailable)
            return
        }

        if (!NetworkUtils.isOnline(requireContext())) {
            showMessage(R.string.newsly_no_internet)
            return
        }

        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: ActivityNotFoundException) {
            showMessage(R.string.newsly_no_browser)
        }
    }

    //  Déconnexion
    private fun logout() {
        FavoriteRepository.clear()
        val prefs = requireActivity().getSharedPreferences(
            "newsly_session",
            Context.MODE_PRIVATE
        )
        prefs.edit().clear().apply()
        val navController = findNavController()
        if (!navController.popBackStack(R.id.loginFragment, false)) {
            navController.navigate(R.id.loginFragment)
        }
    }

    //  Affichage des messages
    private fun showMessage(@StringRes message: Int) {
        _binding?.root?.let { root ->
            Snackbar.make(root, message, Snackbar.LENGTH_LONG).show()
        }
    }
}