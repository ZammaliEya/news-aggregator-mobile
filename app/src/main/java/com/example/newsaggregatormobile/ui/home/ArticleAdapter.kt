package com.example.newsaggregatormobile.ui.home

import android.content.Context
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.databinding.ItemArticleBinding
import com.example.newsaggregatormobile.databinding.ItemArticleHeroBinding
import com.example.newsaggregatormobile.ui.common.bindActions
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

class ArticleAdapter(
    private val onArticleClick: (Article) -> Unit,
    private val onOriginalClick: (Article) -> Unit,
    private val onFavoriteClick: (String) -> Unit,
    private val onReportClick: (String) -> Unit,
    private val showHero: Boolean = true
) : PagingDataAdapter<Article, RecyclerView.ViewHolder>(DIFF) {

    var favoriteIds: Set<String> = emptySet()
        set(value) {
            field = value
            notifyItemRangeChanged(0, itemCount)
        }

    override fun getItemViewType(position: Int) =
        if (showHero && position == 0) TYPE_HERO else TYPE_ITEM

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HERO) {
            HeroHolder(ItemArticleHeroBinding.inflate(inflater, parent, false))
        } else {
            ItemHolder(ItemArticleBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val article = getItem(position) ?: return
        when (holder) {
            is HeroHolder -> holder.bind(article)
            is ItemHolder -> holder.bind(article)
        }
    }

    private fun showActions(root: View, article: Article) {
        val actions = root.findViewById<View>(com.example.newsaggregatormobile.R.id.actions)
        val id = article.id
        actions.isVisible = id != null
        if (id != null) {
            actions.bindActions(id in favoriteIds, { onFavoriteClick(id) }, { onReportClick(id) })
        }
    }

    inner class HeroHolder(private val b: ItemArticleHeroBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(article: Article) {
            b.textTitle.text = article.title.orEmpty()
            b.textMeta.text = metaText(b.root.context, article)
            b.textCategory.text = article.categoryName.orEmpty()
            b.textCategory.isVisible = !article.categoryName.isNullOrBlank()
            loadImage(b.imageHero, article.imageUrl)
            showActions(b.root, article)
            b.root.setOnClickListener { onArticleClick(article) }
            b.btnReadOriginal.setOnClickListener { onOriginalClick(article) }
        }
    }

    inner class ItemHolder(private val b: ItemArticleBinding) :
        RecyclerView.ViewHolder(b.root) {

        fun bind(article: Article) {
            b.textTitle.text = article.title.orEmpty()
            b.textMeta.text = metaText(b.root.context, article)
            b.textSummary.text = article.description.orEmpty()
            b.textSummary.isVisible = !article.description.isNullOrBlank()
            b.textCategory.text = article.categoryName.orEmpty()
            b.textCategory.isVisible = !article.categoryName.isNullOrBlank()
            loadImage(b.imageArticle, article.imageUrl)
            showActions(b.root, article)
            b.btnSummary.setOnClickListener { onArticleClick(article) }
            b.root.setOnClickListener { onArticleClick(article) }
        }
    }

    companion object {
        private const val TYPE_HERO = 0
        private const val TYPE_ITEM = 1

        private val DIFF = object : DiffUtil.ItemCallback<Article>() {
            override fun areItemsTheSame(a: Article, b: Article) = a.id == b.id
            override fun areContentsTheSame(a: Article, b: Article) = a == b
        }

        private fun loadImage(view: android.widget.ImageView, url: String?) {
            val clean = url?.trim().orEmpty()
            if (clean.isEmpty()) {
                // Les cartes sont recyclées : on vide l'image précédente
                Glide.with(view).clear(view)
                view.setImageDrawable(null)
                view.isVisible = view.id != com.example.newsaggregatormobile.R.id.imageHero
            } else {
                view.isVisible = true
                Glide.with(view).load(clean).centerCrop().into(view)
            }
        }

        private fun metaText(context: Context, article: Article): String {
            val relative = toMillis(article.publishedAt)?.let {
                DateUtils.getRelativeTimeSpanString(
                    it, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS,
                    DateUtils.FORMAT_ABBREV_RELATIVE
                ).toString()
            }
            return listOfNotNull(article.sourceName, relative).joinToString(" · ")
        }

        private fun toMillis(iso: String?): Long? {
            if (iso.isNullOrBlank()) return null
            return runCatching { OffsetDateTime.parse(iso).toInstant().toEpochMilli() }
                .recoverCatching {
                    LocalDateTime.parse(iso).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
                }
                .getOrNull()
        }
    }
}