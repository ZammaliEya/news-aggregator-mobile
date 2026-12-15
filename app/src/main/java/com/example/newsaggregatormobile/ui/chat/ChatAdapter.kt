package com.example.newsaggregatormobile.ui.chat

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.newsaggregatormobile.R
import com.example.newsaggregatormobile.data.model.ChatSource
import com.example.newsaggregatormobile.viewmodel.chat.ChatMessage

class ChatAdapter(
    private val onSourceClick: (ChatSource) -> Unit
) : ListAdapter<ChatMessage, RecyclerView.ViewHolder>(Diff) {

    private class UserHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text: TextView = view.findViewById(R.id.textMessage)
    }

    private class BotHolder(view: View) : RecyclerView.ViewHolder(view) {
        val progress: ProgressBar = view.findViewById(R.id.progress)
        val text: TextView = view.findViewById(R.id.textMessage)
        val sourcesLabel: TextView = view.findViewById(R.id.textSourcesLabel)
        val sources: LinearLayout = view.findViewById(R.id.layoutSources)
    }

    override fun getItemViewType(position: Int): Int =
        if (getItem(position).fromUser) TYPE_USER else TYPE_BOT

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_USER) {
            UserHolder(inflater.inflate(R.layout.item_chat_user, parent, false))
        } else {
            BotHolder(inflater.inflate(R.layout.item_chat_bot, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = getItem(position)
        when (holder) {
            is UserHolder -> holder.text.text = message.text
            is BotHolder -> bindBot(holder, message)
        }
    }

    private fun bindBot(h: BotHolder, message: ChatMessage) {
        h.progress.visibility = if (message.loading) View.VISIBLE else View.GONE
        h.text.text =
            if (message.loading) "Recherche dans les articles récents…" else message.text

        h.sources.removeAllViews()
        val hasSources = message.sources.isNotEmpty()
        h.sourcesLabel.visibility = if (hasSources) View.VISIBLE else View.GONE
        h.sources.visibility = if (hasSources) View.VISIBLE else View.GONE

        val context = h.itemView.context
        val padding = (6 * context.resources.displayMetrics.density).toInt()
        message.sources.forEach { source ->
            val line = TextView(context).apply {
                text = buildString {
                    append("• ").append(source.title)
                    if (!source.sourceName.isNullOrBlank()) {
                        append(" (").append(source.sourceName).append(")")
                    }
                }
                textSize = 13f
                setTextColor(ContextCompat.getColor(context, R.color.newsly_primary))
                paintFlags = paintFlags or Paint.UNDERLINE_TEXT_FLAG
                setPadding(0, padding, 0, padding)
                setOnClickListener { onSourceClick(source) }
            }
            h.sources.addView(line)
        }
    }

    private object Diff : DiffUtil.ItemCallback<ChatMessage>() {
        override fun areItemsTheSame(old: ChatMessage, new: ChatMessage) = old.id == new.id
        override fun areContentsTheSame(old: ChatMessage, new: ChatMessage) = old == new
    }

    private companion object {
        const val TYPE_USER = 0
        const val TYPE_BOT = 1
    }
}