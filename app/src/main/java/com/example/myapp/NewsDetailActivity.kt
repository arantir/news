package com.example.myapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp.databinding.ActivityNewsDetailBinding

class NewsDetailActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityNewsDetailBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewsDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        val newsTitle = intent.getStringExtra(NEWS_TITLE_EXTRA) ?: "Новость"
        val newsContent = intent.getStringExtra(NEWS_CONTENT_EXTRA) ?: "Содержание недоступно"
        val newsSource = intent.getStringExtra(NEWS_SOURCE_EXTRA) ?: "Источник"
        
        // Устанавливаем заголовок экрана
        binding.tvNewsDetail.text = "Детали новости"
        
        // Устанавливаем данные новости
        binding.tvNewsTitle.text = newsTitle
        binding.tvNewsSource.text = "Источник: $newsSource"
        binding.tvNewsContent.text = newsContent
        
        binding.btnBack.setOnClickListener {
            finish()
        }
    }
    
    companion object {
        const val NEWS_TITLE_EXTRA = "news_title"
        const val NEWS_CONTENT_EXTRA = "news_content"
        const val NEWS_SOURCE_EXTRA = "news_source"
        const val NEWS_LINK_EXTRA = "news_link"
    }
}