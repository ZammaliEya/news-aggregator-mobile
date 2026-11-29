package com.example.newsaggregatormobile.ui.offline

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.local.AppDatabase
import com.example.newsaggregatormobile.data.repository.OfflineArticleRepository
import com.example.newsaggregatormobile.databinding.FragmentOfflineBinding
import com.example.newsaggregatormobile.viewmodel.offline.OfflineArticleViewModel
import com.example.newsaggregatormobile.viewmodel.offline.OfflineArticleViewModelFactory
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class OfflineFragment : Fragment() {

    private var _binding: FragmentOfflineBinding? = null
    private val binding get() = _binding!!

    private val offlineViewModel: OfflineArticleViewModel by viewModels {
        val dao = AppDatabase.getDatabase(requireContext()).articleDao()
        val repository = OfflineArticleRepository(dao)
        OfflineArticleViewModelFactory(repository)
    }

    private val offlineAdapter = OfflineArticleAdapter(
        onArticleClick = { article ->
            openArticleDetails(article)
        },
        onDeleteClick = { article ->
            offlineViewModel.deleteArticle(article)
            Snackbar.make(
                binding.root,
                "Article supprimé.",
                Snackbar.LENGTH_SHORT
            ).show()
        }
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOfflineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeOfflineArticles()
    }

    private fun setupRecyclerView() {
        binding.recyclerOfflineArticles.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = offlineAdapter
        }
    }

    private fun observeOfflineArticles() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                offlineViewModel.offlineArticles.collectLatest { articles ->

                    offlineAdapter.submitList(articles)

                    binding.textOfflineEmpty.visibility =
                        if (articles.isEmpty()) View.VISIBLE else View.GONE

                    binding.recyclerOfflineArticles.visibility =
                        if (articles.isEmpty()) View.GONE else View.VISIBLE
                }
            }
        }
    }

    private fun openArticleDetails(
        article: com.example.newsaggregatormobile.data.model.Article
    ) {
        val bundle = bundleOf(
            "articleId" to article.id,
            "articleTitle" to article.title,
            "articleDescription" to article.description,
            "articleContent" to article.content,
            "articleImage" to article.imageUrl,
            "articleDate" to article.publishedAt,
            "articleSource" to article.sourceName,
            "articleCategory" to article.categoryName,
            "articleLink" to article.link
        )

        findNavController().navigate(
            R.id.articleDetailsFragment,
            bundle
        )
    }

    override fun onDestroyView() {
        binding.recyclerOfflineArticles.adapter = null
        super.onDestroyView()
        _binding = null
    }
}
