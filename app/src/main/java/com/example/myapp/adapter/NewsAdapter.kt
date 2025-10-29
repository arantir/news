package com.example.myapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp.R
import com.example.myapp.model.NewsItem

class NewsAdapter(
    private val newsList: List<NewsItem>,
    private val onItemClick: ((NewsItem) -> Unit)? = null
) : RecyclerView.Adapter<NewsAdapter.NewsViewHolder>() {

    class NewsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTextView: TextView = itemView.findViewById(R.id.tv_news_title)
        val sourceTextView: TextView = itemView.findViewById(R.id.tv_news_source)
        val contentTextView: TextView = itemView.findViewById(R.id.tv_news_content)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NewsViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_news, parent, false)
        return NewsViewHolder(view)
    }

    override fun onBindViewHolder(holder: NewsViewHolder, position: Int) {
        val newsItem = newsList[position]
        
        holder.titleTextView.text = newsItem.title
        holder.sourceTextView.text = newsItem.source
        
        if (newsItem.content.isNotBlank()) {
            val shortContent = if (newsItem.content.length > 60) {
                newsItem.content.take(60) + "..."
            } else {
                newsItem.content
            }
            holder.contentTextView.text = shortContent
            holder.contentTextView.visibility = View.VISIBLE
        } else {
            holder.contentTextView.text = "Описание недоступно"
            holder.contentTextView.visibility = View.VISIBLE
        }

        holder.itemView.setOnClickListener {
            onItemClick?.invoke(newsItem)
        }
    }

    override fun getItemCount(): Int = newsList.size
}