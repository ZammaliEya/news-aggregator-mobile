package com.example.newsaggregatormobile.ui.saved

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.paging.PagingData
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.databinding.FragmentSavedBinding
import com.example.newsaggregatormobile.ui.common.*
import com.example.newsaggregatormobile.ui.home.ArticleAdapter
import com.example.newsaggregatormobile.viewmodel.favorite.ArticleActionsViewModel
import kotlinx.coroutines.flow.combine

class SavedFragment : Fragment(R.layout.fragment_saved) {

    private val viewModel: ArticleActionsViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentSavedBinding.bind(view)

        val adapter = ArticleAdapter(
            onArticleClick = {
                findNavController().navigate(
                    R.id.action_savedFragment_to_articleDetailsFragment, it.toDetailsBundle()
                )
            },
            onOriginalClick = {},
            onFavoriteClick = { viewModel.toggle(it) },
            onReportClick = { id -> showReportDialog { viewModel.report(id, it) } },
            showHero = false
        )
        binding.recyclerFavorites.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerFavorites.adapter = adapter
        binding.textState.setOnClickListener { viewModel.loadFavorites() }

        // Un article retiré des favoris disparaît aussitôt de la liste
        val state = combine(viewModel.favorites, viewModel.ids, viewModel.loadError) { list, ids, error ->
            Triple(list?.filter { it.id in ids }, ids, error)
        }
        observe(state) { (list, ids, error) ->
            binding.progress.isVisible = list == null && !error
            binding.textState.isVisible = error || list?.isEmpty() == true
            binding.textState.text =
                if (error) "Chargement impossible. Touchez pour réessayer."
                else "Vous n'avez pas encore de favoris."
            binding.recyclerFavorites.isVisible = !error
            adapter.favoriteIds = ids
            if (list != null) adapter.submitData(PagingData.from(list))
        }
        observeMessages(viewModel)
    }

    // Recharger à chaque retour sur l'écran
    override fun onResume() {
        super.onResume()
        viewModel.loadFavorites()
    }
}