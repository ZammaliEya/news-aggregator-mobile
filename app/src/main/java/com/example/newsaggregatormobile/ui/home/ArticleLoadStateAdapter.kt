package com.example.newsaggregatormobile.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.paging.LoadState
import androidx.paging.LoadStateAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.newsaggregatormobile.databinding.ItemLoadStateBinding

class ArticleLoadStateAdapter(private val retry: () -> Unit) :
    LoadStateAdapter<ArticleLoadStateAdapter.ViewHolder>() {

    class ViewHolder(val b: ItemLoadStateBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, loadState: LoadState) =
        ViewHolder(ItemLoadStateBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, loadState: LoadState) {
        holder.b.progress.isVisible = loadState is LoadState.Loading
        holder.b.buttonRetry.isVisible = loadState is LoadState.Error
        holder.b.buttonRetry.setOnClickListener { retry() }
    }
}