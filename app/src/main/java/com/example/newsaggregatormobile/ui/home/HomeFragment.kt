package com.example.newsaggregatormobile.ui.home

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.example.newsaggregatormobile.data.remote.RetrofitClient
import com.example.newsaggregatormobile.data.repository.ArticleRepository
import com.example.newsaggregatormobile.databinding.FragmentHomeBinding
import com.example.newsaggregatormobile.viewmodel.home.HomeViewModel
import com.example.newsaggregatormobile.viewmodel.home.HomeViewModelFactory
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import android.util.Log
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.util.NetworkUtils
import com.google.android.material.snackbar.Snackbar
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory(ArticleRepository(RetrofitClient.articlesApi), RetrofitClient.accountApi)
    }

    private val adapter = ArticleAdapter { article -> openArticle(article) }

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
        observeArticles()
        observeLoadState()
        setupListeners()
        setupHeader()
        observeProfile()
    }
    private fun setupHeader() {
        val formatter = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH)
        binding.textDate.text = LocalDate.now().format(formatter).uppercase(Locale.FRENCH)
    }
    private fun setupRecyclerView() {
        binding.recyclerArticles.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerArticles.adapter =
            adapter.withLoadStateFooter(ArticleLoadStateAdapter { adapter.retry() })
    }

    private fun observeArticles() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.articles.collectLatest { adapter.submitData(it) }
            }
        }
    }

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

    private fun setupListeners() {
        binding.btnLogout.setOnClickListener { logout() }
        binding.buttonRetry.setOnClickListener { adapter.retry() }
        binding.btnChangePassword.setOnClickListener {
            findNavController().navigate(R.id.changePasswordFragment)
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

    private fun logout() {
        val prefs = requireActivity().getSharedPreferences("newsly_session", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        val navController = findNavController()
        if (!navController.popBackStack(R.id.loginFragment, false)) {
            navController.navigate(R.id.loginFragment)
        }
    }

    override fun onDestroyView() {
        binding.recyclerArticles.adapter = null
        super.onDestroyView()
        _binding = null
    }
    private fun openArticle(article: Article) {
        val uri = article.link?.trim()?.takeIf { it.isNotEmpty() }?.let { Uri.parse(it) }

        // On n'ouvre que du http(s) : jamais un autre type de lien venu d'un flux RSS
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

    private fun observeProfile() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.profile.collectLatest { profile ->
                    if (profile != null) {
                        displayCategories(profile.categories)
                    }
                }
            }
        }
    }

    private fun displayCategories(categories: List<String>) {
        binding.chipGroupCategories.removeAllViews()
        categories.forEach { categoryName ->
            val chip = com.google.android.material.chip.Chip(requireContext()).apply {
                text = categoryName
                isClickable = false
                isCheckable = false
                setTextColor(
                    resources.getColor(R.color.newsly_primary, requireContext().theme)
                )
                chipBackgroundColor =
                    android.content.res.ColorStateList.valueOf(
                        resources.getColor(R.color.newsly_white, requireContext().theme)
                    )
            }
            binding.chipGroupCategories.addView(chip)
        }
    }

    private fun showMessage(@StringRes message: Int) {
        _binding?.root?.let { Snackbar.make(it, message, Snackbar.LENGTH_LONG).show() }
    }
}