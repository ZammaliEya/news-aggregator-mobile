package com.example.newsaggregatormobile.ui.chat

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.ChatSource
import com.example.newsaggregatormobile.util.NetworkUtils
import com.example.newsaggregatormobile.viewmodel.chat.ChatViewModel
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class ChatFragment : Fragment() {

    private val viewModel: ChatViewModel by viewModels()

    private val adapter = ChatAdapter { source -> openSource(source) }

    // Vues (remplacent le ViewBinding)
    private var btnBack: ImageButton? = null
    private var recyclerMessages: RecyclerView? = null
    private var textHint: TextView? = null
    private var chipGroupQuestions: ChipGroup? = null

    // Questions prédéfinies : identifiant envoyé au backend + libellé affiché
    private val questions = listOf(
        "world" to "Que s'est-il passé aujourd'hui dans le monde ?",
        "economy" to "Les nouvelles économiques du jour",
        "tech" to "Quoi de neuf en technologie ?",
        "mine" to "Résume-moi l'actualité de mes catégories"
    )

    private val categoryIds: List<String> by lazy {
        arguments?.getStringArray(ARG_CATEGORY_IDS)?.toList().orEmpty()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        btnBack = view.findViewById(R.id.btnBack)
        recyclerMessages = view.findViewById(R.id.recyclerMessages)
        textHint = view.findViewById(R.id.textHint)
        chipGroupQuestions = view.findViewById(R.id.chipGroupQuestions)

        btnBack?.setOnClickListener { findNavController().popBackStack() }
        recyclerMessages?.layoutManager = LinearLayoutManager(requireContext())
        recyclerMessages?.adapter = adapter

        setupQuestionChips()
        observeViewModel()
    }

    override fun onDestroyView() {
        recyclerMessages?.adapter = null
        btnBack = null
        recyclerMessages = null
        textHint = null
        chipGroupQuestions = null
        super.onDestroyView()
    }

    private fun setupQuestionChips() {
        val group = chipGroupQuestions ?: return
        val textColor = ContextCompat.getColor(requireContext(), R.color.newsly_text)
        val whiteColor = ContextCompat.getColor(requireContext(), R.color.newsly_white)
        group.removeAllViews()
        questions.forEach { (id, label) ->
            val chip = Chip(requireContext()).apply {
                text = label
                isCheckable = false
                isClickable = true
                chipBackgroundColor = ColorStateList.valueOf(whiteColor)
                setTextColor(textColor)
                shapeAppearanceModel = shapeAppearanceModel.toBuilder()
                    .setAllCornerSizes(50f)
                    .build()
                setOnClickListener { viewModel.ask(id, label, categoryIds) }
            }
            group.addView(chip)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.messages.collect { list ->
                        adapter.submitList(list) {
                            if (list.isNotEmpty()) {
                                recyclerMessages?.scrollToPosition(list.size - 1)
                            }
                        }
                        textHint?.isVisible = list.isEmpty()
                    }
                }
                launch {
                    viewModel.busy.collect { busy ->
                        val group = chipGroupQuestions ?: return@collect
                        for (i in 0 until group.childCount) {
                            group.getChildAt(i).isEnabled = !busy
                        }
                    }
                }
            }
        }
    }

    // Ouvre l'article original dans le navigateur
    private fun openSource(source: ChatSource) {
        val uri = source.link
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { Uri.parse(it) }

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

    private fun showMessage(@StringRes message: Int) {
        view?.let { Snackbar.make(it, message, Snackbar.LENGTH_LONG).show() }
    }

    companion object {
        const val ARG_CATEGORY_IDS = "categoryIds"
    }
}