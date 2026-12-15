package com.example.newsaggregatormobile.ui.details

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast

import androidx.core.text.HtmlCompat
import androidx.core.widget.NestedScrollView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController

import com.bumptech.glide.Glide
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.local.AppDatabase
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.data.repository.OfflineArticleRepository
import com.example.newsaggregatormobile.databinding.FragmentArticleDetailsBinding
import com.example.newsaggregatormobile.ui.common.bindActions
import com.example.newsaggregatormobile.ui.common.observe
import com.example.newsaggregatormobile.ui.common.observeMessages
import com.example.newsaggregatormobile.ui.common.showReportDialog
import com.example.newsaggregatormobile.viewmodel.favorite.ArticleActionsViewModel
import com.example.newsaggregatormobile.viewmodel.offline.OfflineArticleViewModel
import com.example.newsaggregatormobile.viewmodel.offline.OfflineArticleViewModelFactory

import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import kotlin.math.ceil
import kotlin.math.max

class ArticleDetailsFragment : Fragment() {

    private var _binding: FragmentArticleDetailsBinding? = null
    private val binding get() = _binding!!

    // Initialisation du ViewModel avec Room
    private val offlineViewModel: OfflineArticleViewModel by viewModels {
        val database = AppDatabase.getDatabase(requireContext())
        val repository = OfflineArticleRepository(database.articleDao())
        OfflineArticleViewModelFactory(repository)
    }

    private var summarySheet: BottomSheetDialog? = null

    // Favoris et signalement
    private val actionsViewModel: ArticleActionsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentArticleDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        applyInsets()
        displayArticle()
        setupListeners()
        setupActions()
        observeSaveMessage()
    }

    private fun setupActions() {
        val id = arguments?.getString("articleId")
        val actions = binding.root.findViewById<View>(R.id.actions)
        actions.isVisible = id != null
        if (id == null) return

        observe(actionsViewModel.ids) { ids ->
            actions.bindActions(
                id in ids,
                { actionsViewModel.toggle(id) },
                { showReportDialog { reason -> actionsViewModel.report(id, reason) } }
            )
        }
        observeMessages(actionsViewModel)
        actionsViewModel.refresh()
        setupSummary(id)
    }

    // Résumé généré par l'IA, affiché dans un panneau en bas de l'écran
    private fun setupSummary(id: String) {
        val padding = (24 * resources.displayMetrics.density).toInt()
        val summaryText = TextView(requireContext()).apply {
            setPadding(padding, padding, padding, padding * 2)
            textSize = 17f
            setLineSpacing(0f, 1.3f)
            setTextColor(ContextCompat.getColor(requireContext(), R.color.newsly_text))
        }
        // Le panneau suit le thème sombre ou clair : on fixe un fond clair pour rester lisible
        summaryText.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.newsly_white))
        val sheet = BottomSheetDialog(requireContext()).apply {
            setContentView(NestedScrollView(requireContext()).apply { addView(summaryText) })
        }
        summarySheet = sheet

        binding.btnAiSummary.visibility = View.VISIBLE
        binding.btnAiSummary.setOnClickListener {
            if (actionsViewModel.summary.value == null) actionsViewModel.loadSummary(id)
            sheet.show()
        }

        val state = combine(actionsViewModel.summary, actionsViewModel.summaryLoading) { s, l -> s to l }
        observe(state) { (summary, loading) ->
            summaryText.text = when {
                summary != null -> "✨ Résumé IA\n\n$summary"
                loading -> "Génération du résumé en cours…"
                else -> "Résumé indisponible. Fermez puis réessayez."
            }
        }
    }

    // Place les boutons sous la barre d'état, quelle que soit sa hauteur
    private fun applyInsets() {
        val extra = (12 * resources.displayMetrics.density).toInt()
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val top = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            listOf(binding.btnBack, binding.btnShare).forEach { button ->
                (button.layoutParams as ViewGroup.MarginLayoutParams).topMargin = top + extra
                button.requestLayout()
            }
            insets
        }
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
        val description = plainText(args?.getString("articleDescription"))
        val content = plainText(args?.getString("articleContent"))
        val image = args?.getString("articleImage")
        val date = args?.getString("articleDate")
        val source = args?.getString("articleSource")
        val category = args?.getString("articleCategory")

        binding.textTitle.text = title?.takeIf { it.isNotBlank() } ?: "Sans titre"

        // Résumé : paragraphe d'introduction
        if (description.isNotBlank()) {
            binding.textDescription.text = description
            binding.layoutSummary.visibility = View.VISIBLE
        } else {
            binding.layoutSummary.visibility = View.GONE
        }

        // Contenu : masqué s'il répète le résumé
        val showContent = content.isNotBlank() && content != description
        when {
            showContent -> {
                binding.textContent.text = content
                binding.textContent.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.newsly_text)
                )
                binding.textContent.visibility = View.VISIBLE
            }
            description.isBlank() -> {
                binding.textContent.text =
                    "Le contenu n'est pas disponible pour cet article. " +
                            "Vous pouvez le lire sur le site original."
                binding.textContent.setTextColor(
                    ContextCompat.getColor(requireContext(), R.color.newsly_text_secondary)
                )
                binding.textContent.visibility = View.VISIBLE
            }
            else -> binding.textContent.visibility = View.GONE
        }

        // Source · date · temps de lecture
        val metaText = listOfNotNull(
            source?.takeIf { it.isNotBlank() },
            formatDate(date),
            readingTime(if (showContent) content else description)
        ).joinToString(" • ")

        binding.textMeta.text = metaText
        binding.textMeta.visibility = if (metaText.isBlank()) View.GONE else View.VISIBLE

        if (!category.isNullOrBlank()) {
            binding.textCategory.text = category
            binding.textCategory.visibility = View.VISIBLE
        } else {
            binding.textCategory.visibility = View.GONE
        }

        if (!image.isNullOrBlank()) {
            Glide.with(this)
                .load(image.trim())
                .placeholder(R.color.newsly_hero)
                .error(R.color.newsly_hero)
                .centerCrop()
                .into(binding.imageHero)
        } else {
            Glide.with(this).clear(binding.imageHero)
            binding.imageHero.setImageDrawable(null)
        }
    }

    // Gestion des clics
    private fun setupListeners() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
        binding.btnShare.setOnClickListener {
            shareArticle()
        }
        // Enregistrer l'article hors ligne
        binding.btnSaveOffline.setOnClickListener {
            offlineViewModel.saveArticle(getCurrentArticle())
        }
        // Ouvrir l'article original
        binding.btnReadOriginal.setOnClickListener {
            openOriginalArticle()
        }
    }

    // Partager le titre et le lien
    private fun shareArticle() {
        val title = arguments?.getString("articleTitle").orEmpty()
        val link = arguments?.getString("articleLink")

        if (link.isNullOrBlank()) {
            showMessage("Lien de l'article indisponible.")
            return
        }

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, if (title.isBlank()) link else "$title\n$link")
        }
        startActivity(Intent.createChooser(intent, "Partager l'article"))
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

    // ---------- Utilitaires ----------

    // Convertit un éventuel HTML (fréquent dans les flux RSS) en texte simple
    private fun plainText(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val text = if (raw.contains('<') || raw.contains('&')) {
            HtmlCompat.fromHtml(raw, HtmlCompat.FROM_HTML_MODE_LEGACY).toString()
        } else {
            raw
        }
        return text
            .replace("\uFFFC", "")
            .replace(Regex("[ \\t]+\\n"), "\n")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
    }

    private fun readingTime(text: String): String? {
        if (text.isBlank()) return null
        val words = text.trim().split(Regex("\\s+")).size
        val minutes = max(1, ceil(words / 200.0).toInt())
        return "$minutes min de lecture"
    }

    private fun formatDate(iso: String?): String? {
        if (iso.isNullOrBlank()) return null
        val millis = runCatching { OffsetDateTime.parse(iso).toInstant().toEpochMilli() }
            .recoverCatching {
                LocalDateTime.parse(iso).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }
            .getOrNull() ?: return iso // format inconnu : on affiche tel quel

        return DateUtils.formatDateTime(
            requireContext(),
            millis,
            DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_YEAR or DateUtils.FORMAT_ABBREV_MONTH
        )
    }

    // Afficher un message
    private fun showMessage(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        summarySheet?.dismiss()
        summarySheet = null
        super.onDestroyView()
        _binding = null
    }
}