package com.example.newsaggregatormobile.ui.offline

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.newsaggregatormobile.data.model.Article
import com.example.newsaggregatormobile.databinding.ItemArticleBinding

class OfflineArticleAdapter(
    private val onArticleClick: (Article) -> Unit,
    private val onDeleteClick: (Article) -> Unit
) : ListAdapter<Article, OfflineArticleAdapter.ArticleViewHolder>(DIFF) {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ArticleViewHolder {
        val binding = ItemArticleBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ArticleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ArticleViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ArticleViewHolder(
        private val binding: ItemArticleBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(article: Article) {
            binding.textTitle.text = article.title.orEmpty()
            binding.textSummary.text = article.description.orEmpty()
            binding.textSummary.isVisible = !article.description.isNullOrBlank()

            binding.textCategory.text = article.categoryName.orEmpty()
            binding.textCategory.isVisible = !article.categoryName.isNullOrBlank()

            binding.textMeta.text = article.sourceName.orEmpty()

            val imageUrl = article.imageUrl?.trim()

            if (imageUrl.isNullOrEmpty()) {
                Glide.with(binding.imageArticle).clear(binding.imageArticle)
                binding.imageArticle.setImageDrawable(null)
                binding.imageArticle.isVisible = false
            } else {
                binding.imageArticle.isVisible = true
                Glide.with(binding.imageArticle)
                    .load(imageUrl)
                    .centerCrop()
                    .into(binding.imageArticle)
            }

            binding.root.setOnClickListener {
                onArticleClick(article)
            }

            binding.btnSummary.text = "Supprimer"
            binding.btnSummary.setOnClickListener {
                onDeleteClick(article)
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Article>() {
            override fun areItemsTheSame(old: Article, new: Article): Boolean {
                return old.id == new.id
            }

            override fun areContentsTheSame(old: Article, new: Article): Boolean {
                return old == new
            }
        }
    }
}
