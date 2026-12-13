package com.example.newsaggregatormobile.ui.common

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.viewmodel.favorite.ArticleActionsViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

fun View.bindActions(isFavorite: Boolean, onFavorite: () -> Unit, onReport: () -> Unit) {
    val btnFavorite = findViewById<ImageButton>(R.id.btnFavorite)
    val btnReport = findViewById<ImageButton>(R.id.btnReport)
    btnFavorite.setImageResource(if (isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border)
    btnFavorite.contentDescription = if (isFavorite) "Retirer des favoris" else "Ajouter aux favoris"
    btnFavorite.setOnClickListener { onFavorite() }
    btnReport.setOnClickListener { onReport() }
}

fun <T> Fragment.observe(flow: Flow<T>, block: suspend (T) -> Unit) {
    viewLifecycleOwner.lifecycleScope.launch {
        viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) { flow.collectLatest(block) }
    }
}

fun Fragment.observeMessages(viewModel: ArticleActionsViewModel) {
    observe(viewModel.message) { message ->
        if (message != null) {
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            viewModel.clearMessage()
        }
    }
}

private val REPORT_REASONS = listOf("Fausse information", "Contenu choquant", "Spam", "Autre")

fun Fragment.showReportDialog(onSend: (String) -> Unit) {
    val context = requireContext()
    val padding = (20 * resources.displayMetrics.density).toInt()

    val group = RadioGroup(context)
    REPORT_REASONS.forEach { reason ->
        group.addView(RadioButton(context).apply {
            id = View.generateViewId()
            text = reason
        })
    }
    // Champ de précision, visible seulement pour « Autre »
    val input = EditText(context).apply {
        hint = "Précisez le motif"
        filters = arrayOf(android.text.InputFilter.LengthFilter(490))
        visibility = View.GONE
    }
    group.setOnCheckedChangeListener { g, checkedId ->
        val isOther = g.indexOfChild(g.findViewById(checkedId)) == REPORT_REASONS.lastIndex
        input.visibility = if (isOther) View.VISIBLE else View.GONE
    }
    val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(padding, padding / 2, padding, 0)
        addView(group)
        addView(input)
    }

    val dialog = MaterialAlertDialogBuilder(context)
        .setTitle("Signaler cet article")
        .setView(content)
        .setNegativeButton("Annuler", null)
        .setPositiveButton("Signaler", null)
        .show()

    // Le dialogue reste ouvert tant que le motif est incomplet
    dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
        val index = group.indexOfChild(group.findViewById(group.checkedRadioButtonId))
        val details = input.text.toString().trim()
        when {
            index < 0 -> Toast.makeText(context, "Choisissez un motif.", Toast.LENGTH_SHORT).show()
            index == REPORT_REASONS.lastIndex && details.isEmpty() ->
                input.error = "Veuillez préciser le motif."
            else -> {
                onSend(
                    if (index == REPORT_REASONS.lastIndex) "Autre : $details"
                    else REPORT_REASONS[index]
                )
                dialog.dismiss()
            }
        }
    }
}

fun Article.toDetailsBundle(): Bundle = bundleOf(
    "articleId" to id,
    "articleTitle" to title,
    "articleDescription" to description,
    "articleContent" to content,
    "articleImage" to imageUrl,
    "articleDate" to publishedAt,
    "articleSource" to sourceName,
    "articleCategory" to categoryName,
    "articleLink" to link
)