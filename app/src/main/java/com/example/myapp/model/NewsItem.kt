package com.example.myapp.model

data class NewsItem(
    val id: Int,
    val title: String,
    val source: String,
    val content: String = "",
    val link: String = "",
    val pubDate: String = ""
)