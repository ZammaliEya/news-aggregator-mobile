package com.example.newsaggregatormobile.ui.details

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast

import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController

import com.bumptech.glide.Glide
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.local.AppDatabase
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.data.repository.OfflineArticleRepository
import com.example.newsaggregatormobile.databinding.FragmentArticleDetailsBinding
import com.example.newsaggregatormobile.viewmodel.offline.OfflineArticleViewModel
import com.example.newsaggregatormobile.viewmodel.offline.OfflineArticleViewModelFactory

import kotlinx.coroutines.launch

class ArticleDetailsFragment : Fragment() {

    private var _binding: FragmentArticleDetailsBinding? = null
    private val binding get() = _binding!!

    // Initialisation du ViewModel avec Room
    private val offlineViewModel: OfflineArticleViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = OfflineArticleRepository(database.articleDao())
        OfflineArticleViewModelFactory(repository)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArticleDetailsBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        displayArticle()
        setupListeners()
        observeSaveMessage()
    }

    private fun observeSaveMessage() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                offlineViewModel.saveMessage.collect { message ->
                    if (message != null) {
                        showMessage(message)
                        offlineViewModel.clearSaveMessage()
                    }
                }
            }
        }
    }

    // Afficher les informations de l'article
    private fun displayArticle() {
        val args = arguments

        val title = args?.getString("articleTitle")
        val description = args?.getString("articleDescription")
        val content = args?.getString("articleContent")
        val image = args?.getString("articleImage")
        val date = args?.getString("articleDate")
        val source = args?.getString("articleSource")
        val category = args?.getString("articleCategory")

        binding.textTitle.text = title ?: "Sans titre"

        binding.textDescription.text =
            description?.takeIf { it.isNotBlank() }
                ?: "Aucun résumé disponible."

        binding.textContent.text =
            content?.takeIf { it.isNotBlank() }
                ?: "Le contenu complet n'est pas disponible pour cet article."

        binding.textMeta.text = listOfNotNull(
            source?.takeIf { it.isNotBlank() },
            date?.takeIf { it.isNotBlank() }
        ).joinToString(" • ")

        if (!category.isNullOrBlank()) {
            binding.textCategory.text = category
            binding.textCategory.visibility = View.VISIBLE
        } else {
            binding.textCategory.visibility = View.GONE
        }

        if (!image.isNullOrBlank()) {
            Glide.with(this)
                .load(image)
                .placeholder(R.color.newsly_background)
                .error(R.color.newsly_background)
                .centerCrop()
                .into(binding.imageHero)
        } else {
            binding.imageHero.setImageDrawable(null)
        }
    }

    // Gestion des clics
    private fun setupListeners() {

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        // Enregistrer l'article hors ligne
        binding.btnSaveOffline.setOnClickListener {
            val article = getCurrentArticle()
            offlineViewModel.saveArticle(article)
        }

        // Ouvrir l'article original
        binding.btnReadOriginal.setOnClickListener {
            openOriginalArticle()
        }
    }

    // Ouvrir le lien original dans le navigateur
    private fun openOriginalArticle() {
        val link = arguments?.getString("articleLink")

        if (link.isNullOrBlank()) {
            showMessage("Lien de l'article indisponible.")
            return
        }

        val uri = Uri.parse(link)

        if (uri.scheme != "http" && uri.scheme != "https") {
            showMessage("Lien de l'article invalide.")
            return
        }

        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (e: ActivityNotFoundException) {
            showMessage("Aucun navigateur disponible.")
        }
    }

    // Reconstruire l'objet Article depuis les arguments
    private fun getCurrentArticle(): Article {
        val args = requireArguments()
        val link = args.getString("articleLink")

        return Article(
            id = args.getString("articleId") ?: link,
            title = args.getString("articleTitle"),
            link = link,
            description = args.getString("articleDescription"),
            content = args.getString("articleContent"),
            publishedAt = args.getString("articleDate"),
            sourceName = args.getString("articleSource"),
            imageUrl = args.getString("articleImage"),
            categoryName = args.getString("articleCategory")
        )
    }

    // Afficher un message
    private fun showMessage(message: String) {
        Toast.makeText(
            requireContext(),
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
