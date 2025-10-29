package com.example.myapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp.adapter.NewsAdapter
import com.example.myapp.databinding.ActivityNewsSourceBinding
import com.example.myapp.model.NewsItem
import kotlinx.coroutines.*
import org.jsoup.Jsoup
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

class NewsSourceActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityNewsSourceBinding
    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewsSourceBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        val sourceName = intent.getStringExtra(SOURCE_NAME_EXTRA) ?: "Unknown Source"
        binding.tvNewsSource.text = getString(R.string.news_source_format, sourceName)
        
        binding.btnBack.setOnClickListener {
            finish()
        }
        
        updateDebugInfo("Начинаем загрузку новостей для: $sourceName")
        loadNewsFromSource(sourceName)
    }
    
    private fun loadNewsFromSource(sourceName: String) {
        coroutineScope.launch {
            try {
                updateDebugInfo("Запускаем корутину для загрузки...")
                
                val newsList = withContext(Dispatchers.IO) {
                    updateDebugInfo("Переходим в IO dispatcher")
                    when (sourceName) {
                        getString(R.string.google_news) -> loadGoogleNews()
                        getString(R.string.lenta_news) -> loadLentaNews()
                        getString(R.string.bbc_news) -> loadBBCNews()
                        getString(R.string.tech_crunch) -> loadTechCrunch()
                        getString(R.string.associated_press) -> loadAssociatedPress()
                        getString(R.string.ria_news) -> loadRIANews()
                        getString(R.string.tass_news) -> loadTASSNews()
                        else -> generateSampleNews(sourceName)
                    }
                }
                
                updateDebugInfo("Успешно загружено ${newsList.size} новостей")
                
                val adapter = NewsAdapter(newsList) { newsItem ->
                    // Открываем экран с деталями новости
                    val intent = Intent(this@NewsSourceActivity, NewsDetailActivity::class.java).apply {
                        putExtra(NewsDetailActivity.NEWS_TITLE_EXTRA, newsItem.title)
                        putExtra(NewsDetailActivity.NEWS_CONTENT_EXTRA, newsItem.content)
                        putExtra(NewsDetailActivity.NEWS_SOURCE_EXTRA, newsItem.source)
                        putExtra(NewsDetailActivity.NEWS_LINK_EXTRA, newsItem.link)
                    }
                    startActivity(intent)
                }
                binding.recyclerViewNews.apply {
                    layoutManager = LinearLayoutManager(this@NewsSourceActivity)
                    this.adapter = adapter
                }
            } catch (e: Exception) {
                val errorMsg = "Ошибка загрузки: ${e.message}\n${getStackTrace(e)}"
                updateDebugInfo(errorMsg)
                Log.e("NewsSourceActivity", "Error loading news", e)
                
                val adapter = NewsAdapter(generateSampleNews(sourceName)) { newsItem ->
                    val intent = Intent(this@NewsSourceActivity, NewsDetailActivity::class.java).apply {
                        putExtra(NewsDetailActivity.NEWS_TITLE_EXTRA, newsItem.title)
                        putExtra(NewsDetailActivity.NEWS_CONTENT_EXTRA, newsItem.content)
                        putExtra(NewsDetailActivity.NEWS_SOURCE_EXTRA, newsItem.source)
                    }
                    startActivity(intent)
                }
                binding.recyclerViewNews.apply {
                    layoutManager = LinearLayoutManager(this@NewsSourceActivity)
                    this.adapter = adapter
                }
            }
        }
    }
    
    private fun loadGoogleNews(): List<NewsItem> {
        val newsList = mutableListOf<NewsItem>()
        val debugMessages = mutableListOf<String>()
        
        try {
            debugMessages.add("Начало загрузки Google News RSS")
            val url = URL("https://news.google.com/rss?hl=ru&gl=RU&ceid=RU:ru")
            
            val connection = url.openConnection()
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            
            val inputStream = connection.getInputStream()
            val document = Jsoup.parse(inputStream, "UTF-8", "")
            
            val items = document.select("item")
            debugMessages.add("Найдено элементов: ${items.size}")
            
            var id = 1
            for (item in items.take(10)) {
                try {
                    val title = item.select("title").text().trim()
                    val link = item.select("link").text().trim()
                    val pubDate = item.select("pubDate").text().trim()
                    
                    var content = item.select("description").text().trim()
                    if (content.contains("<")) {
                        content = Jsoup.parse(content).text()
                    }
                    
                    if (title.isNotBlank()) {
                        newsList.add(NewsItem(
                            id = id,
                            title = title,
                            source = "Google News",
                            content = if (content.isNotBlank()) content else "Описание недоступно",
                            link = link,
                            pubDate = pubDate
                        ))
                        id++
                    }
                } catch (e: Exception) {
                    debugMessages.add("Ошибка при обработке элемента $id: ${e.message}")
                }
            }
            
            inputStream.close()
            
        } catch (e: Exception) {
            debugMessages.add("ОШИБКА: ${e.javaClass.simpleName}: ${e.message}")
            Log.e("GoogleNews", "Error loading Google News", e)
        }
        
        updateDebugInfo(debugMessages.joinToString("\n"))
        return if (newsList.isNotEmpty()) newsList else generateSampleNews("Google News")
    }

    private fun loadLentaNews(): List<NewsItem> {
        val newsList = mutableListOf<NewsItem>()
        val debugMessages = mutableListOf<String>()

        try {
            debugMessages.add("Начало загрузки Lenta.ru")
            val url = URL("https://lenta.ru/rss/")
            
            val connection = url.openConnection()
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            
            val inputStream = connection.getInputStream()
            val document = Jsoup.parse(inputStream, "UTF-8", "")
            
            val items = document.select("item")
            debugMessages.add("Найдено элементов: ${items.size}")
            
            var id = 1
            for (item in items.take(10)) {
                try {
                    val title = item.select("title").text().replace("<![CDATA[", "").replace("]]>", "").trim()
                    val link = item.select("link").text().trim()
                    val pubDate = item.select("pubDate").text().trim()
                    
                    // Lenta.ru использует description с HTML-разметкой
                    var content = item.select("description").text().trim()
                    content = content.replace("<![CDATA[", "").replace("]]>", "").trim()
                    
                    // Очищаем HTML-теги и получаем чистый текст
                    if (content.isNotBlank()) {
                        content = Jsoup.parse(content).text()
                    }
                    
                    // Если описание пустое, пробуем альтернативные варианты
                    if (content.isBlank()) {
                        content = item.select("content|encoded, content, summary").text().trim()
                    }
                    
                    if (title.isNotBlank()) {
                        newsList.add(NewsItem(
                            id = id,
                            title = title,
                            source = "Lenta.ru",
                            content = if (content.isNotBlank()) content else "К сожалению, описание новости недоступно. Вы можете прочитать полный текст на сайте Lenta.ru.",
                            link = link,
                            pubDate = pubDate
                        ))
                        debugMessages.add("Добавлена новость $id: ${title.take(50)}...")
                        id++
                    }
                } catch (e: Exception) {
                    debugMessages.add("Ошибка при обработке элемента $id: ${e.message}")
                }
            }
            
            inputStream.close()
            
        } catch (e: Exception) {
            debugMessages.add("ОШИБКА Lenta.ru: ${e.message}")
            Log.e("LentaNews", "Error loading Lenta.ru News", e)
        }

        updateDebugInfo(debugMessages.joinToString("\n"))
        return if (newsList.isNotEmpty()) newsList else generateSampleNews("Lenta.ru")
    }

    private fun loadBBCNews(): List<NewsItem> {
        val newsList = mutableListOf<NewsItem>()
        val debugMessages = mutableListOf<String>()

        try {
            debugMessages.add("Начало загрузки BBC News")
            val url = URL("https://feeds.bbci.co.uk/news/rss.xml")
            
            val connection = url.openConnection()
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            
            val inputStream = connection.getInputStream()
            val document = Jsoup.parse(inputStream, "UTF-8", "")
            
            val items = document.select("item")
            debugMessages.add("Найдено элементов: ${items.size}")
            
            var id = 1
            for (item in items.take(10)) {
                try {
                    var title = item.select("title").text().trim()
                    title = title.replace("<![CDATA[", "").replace("]]>", "").trim()
                    
                    val link = item.select("link").text().trim()
                    val pubDate = item.select("pubDate").text().trim()
                    
                    // BBC использует description
                    var content = item.select("description").text().trim()
                    content = content.replace("<![CDATA[", "").replace("]]>", "").trim()
                    
                    if (content.contains("<")) {
                        content = Jsoup.parse(content).text()
                    }
                    
                    if (title.isNotBlank()) {
                        newsList.add(NewsItem(
                            id = id,
                            title = title,
                            source = "BBC News",
                            content = if (content.isNotBlank()) content else "Новость от BBC News. Для полного текста перейдите на сайт.",
                            link = link,
                            pubDate = pubDate
                        ))
                        id++
                    }
                } catch (e: Exception) {
                    debugMessages.add("Ошибка при обработке элемента $id: ${e.message}")
                }
            }
            
            inputStream.close()
            
        } catch (e: Exception) {
            debugMessages.add("ОШИБКА BBC News: ${e.message}")
            Log.e("BBCNews", "Error loading BBC News", e)
        }

        updateDebugInfo(debugMessages.joinToString("\n"))
        return if (newsList.isNotEmpty()) newsList else generateSampleNews("BBC News")
    }

    private fun loadAssociatedPress(): List<NewsItem> {
        val newsList = mutableListOf<NewsItem>()
        val debugMessages = mutableListOf<String>()

        try {
            debugMessages.add("Начало загрузки Associated Press")
            val url = URL("https://feeds.nbcnews.com/nbcnews/public/news")
            
            val connection = url.openConnection()
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            
            val inputStream = connection.getInputStream()
            val document = Jsoup.parse(inputStream, "UTF-8", "")
            
            val items = document.select("item")
            debugMessages.add("Найдено элементов: ${items.size}")
            
            var id = 1
            for (item in items.take(10)) {
                try {
                    var title = item.select("title").text().trim()
                    title = title.replace("<![CDATA[", "").replace("]]>", "").trim()
                    
                    val link = item.select("link").text().trim()
                    val pubDate = item.select("pubDate").text().trim()
                    
                    var content = item.select("description").text().trim()
                    content = content.replace("<![CDATA[", "").replace("]]>", "").trim()
                    if (content.contains("<")) {
                        content = Jsoup.parse(content).text()
                    }
                    
                    if (title.isNotBlank()) {
                        newsList.add(NewsItem(
                            id = id,
                            title = title,
                            source = "Associated Press",
                            content = if (content.isNotBlank()) content else "Описание недоступно",
                            link = link,
                            pubDate = pubDate
                        ))
                        id++
                    }
                } catch (e: Exception) {
                    debugMessages.add("Ошибка при обработке элемента $id: ${e.message}")
                }
            }
            
            inputStream.close()
            
        } catch (e: Exception) {
            debugMessages.add("ОШИБКА Associated Press: ${e.message}")
            Log.e("AssociatedPress", "Error loading AP News", e)
        }

        updateDebugInfo(debugMessages.joinToString("\n"))
        return if (newsList.isNotEmpty()) newsList else generateSampleNews("Associated Press")
    }

    private fun loadRIANews(): List<NewsItem> {
        val newsList = mutableListOf<NewsItem>()
        val debugMessages = mutableListOf<String>()

        try {
            debugMessages.add("Начало загрузки РИА Новости")
            val url = URL("https://ria.ru/export/rss2/archive/index.xml")
            
            val connection = url.openConnection()
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            
            val inputStream = connection.getInputStream()
            val document = Jsoup.parse(inputStream, "UTF-8", "")
            
            val items = document.select("item")
            debugMessages.add("Найдено элементов: ${items.size}")
            
            var id = 1
            for (item in items.take(10)) {
                try {
                    var title = item.select("title").text().trim()
                    title = title.replace("<![CDATA[", "").replace("]]>", "").trim()
                    
                    val link = item.select("link").text().trim()
                    val pubDate = item.select("pubDate").text().trim()
                    
                    // РИА Новости использует description с HTML-разметкой
                    var content = item.select("description").text().trim()
                    content = content.replace("<![CDATA[", "").replace("]]>", "").trim()
                    
                    // Очищаем HTML-теги
                    if (content.isNotBlank() && content.contains("<")) {
                        content = Jsoup.parse(content).text()
                    }
                    
                    // Если description пустой, пробуем другие теги
                    if (content.isBlank()) {
                        content = item.select("content|encoded, yandex|full-text, summary").text().trim()
                    }
                    
                    // Убираем рекламные и технические фразы
                    if (content.contains("РИА Новости") && content.length < 100) {
                        content = ""
                    }
                    
                    // Если все еще пусто, создаем осмысленное описание
                    if (content.isBlank()) {
                        content = "Новостной материал от РИА Новости. Читайте подробности на сайте."
                    }
                    
                    if (title.isNotBlank()) {
                        newsList.add(NewsItem(
                            id = id,
                            title = title,
                            source = "РИА Новости",
                            content = content,
                            link = link,
                            pubDate = pubDate
                        ))
                        debugMessages.add("Добавлена новость $id: ${title.take(50)}...")
                        id++
                    }
                } catch (e: Exception) {
                    debugMessages.add("Ошибка при обработке элемента $id: ${e.message}")
                }
            }
            
            inputStream.close()
            
        } catch (e: Exception) {
            debugMessages.add("ОШИБКА РИА Новости: ${e.message}")
            Log.e("RIANews", "Error loading RIA News", e)
        }

        updateDebugInfo(debugMessages.joinToString("\n"))
        return if (newsList.isNotEmpty()) newsList else generateSampleNews("РИА Новости")
    }

    private fun loadTechCrunch(): List<NewsItem> {
        val newsList = mutableListOf<NewsItem>()
        val debugMessages = mutableListOf<String>()

        try {
            debugMessages.add("Начало загрузки TechCrunch")
            val url = URL("https://techcrunch.com/feed/")
            
            val connection = url.openConnection()
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            
            val inputStream = connection.getInputStream()
            val document = Jsoup.parse(inputStream, "UTF-8", "")
            
            val items = document.select("item")
            debugMessages.add("Найдено элементов: ${items.size}")
            
            var id = 1
            for (item in items.take(10)) {
                try {
                    var title = item.select("title").text().trim()
                    title = title.replace("<![CDATA[", "").replace("]]>", "").trim()
                    
                    val link = item.select("link").text().trim()
                    val pubDate = item.select("pubDate").text().trim()
                    
                    var content = item.select("description").text().trim()
                    content = content.replace("<![CDATA[", "").replace("]]>", "").trim()
                    if (content.contains("<")) {
                        content = Jsoup.parse(content).text()
                    }
                    
                    if (title.isNotBlank()) {
                        newsList.add(NewsItem(
                            id = id,
                            title = title,
                            source = "TechCrunch",
                            content = if (content.isNotBlank()) content else "Описание недоступно",
                            link = link,
                            pubDate = pubDate
                        ))
                        id++
                    }
                } catch (e: Exception) {
                    debugMessages.add("Ошибка при обработке элемента $id: ${e.message}")
                }
            }
            
            inputStream.close()
            
        } catch (e: Exception) {
            debugMessages.add("ОШИБКА TechCrunch: ${e.message}")
            Log.e("TechCrunch", "Error loading TechCrunch", e)
        }

        updateDebugInfo(debugMessages.joinToString("\n"))
        return if (newsList.isNotEmpty()) newsList else generateSampleNews("TechCrunch")
    }

    private fun loadTASSNews(): List<NewsItem> {
        val newsList = mutableListOf<NewsItem>()
        val debugMessages = mutableListOf<String>()

        try {
            debugMessages.add("Начало загрузки ТАСС")
            val url = URL("https://tass.ru/rss/v2.xml")
            
            val connection = url.openConnection()
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            
            val inputStream = connection.getInputStream()
            val document = Jsoup.parse(inputStream, "UTF-8", "")
            
            val items = document.select("item")
            debugMessages.add("Найдено элементов: ${items.size}")
            
            var id = 1
            for (item in items.take(10)) {
                try {
                    var title = item.select("title").text().trim()
                    title = title.replace("<![CDATA[", "").replace("]]>", "").trim()
                    
                    val link = item.select("link").text().trim()
                    val pubDate = item.select("pubDate").text().trim()
                    
                    // Пробуем разные варианты получения контента
                    var content = ""
                    
                    // 1. Пробуем description
                    content = item.select("description").text().trim()
                    content = content.replace("<![CDATA[", "").replace("]]>", "").trim()
                    
                    // 2. Если description пустой или слишком короткий, пробуем content:encoded
                    if (content.isBlank() || content.length < 50) {
                        content = item.select("content|encoded").text().trim()
                        content = content.replace("<![CDATA[", "").replace("]]>", "").trim()
                    }
                    
                    // 3. Очищаем HTML-теги
                    if (content.isNotBlank() && content.contains("<")) {
                        content = Jsoup.parse(content).text()
                    }
                    
                    // 4. Если контент все еще пустой, пробуем загрузить с страницы
                    if (content.isBlank() && link.isNotBlank()) {
                        content = try {
                            debugMessages.add("Загружаем контент со страницы: ${link.take(50)}...")
                            loadFullTextFromTASSPage(link)
                        } catch (e: Exception) {
                            debugMessages.add("Ошибка загрузки со страницы: ${e.message}")
                            ""
                        }
                    }
                    
                    // 5. Убираем стандартные фразы ТАСС
                    if (content.contains("Информационное агентство ТАСС") || 
                        content.contains("подробности на сайте")) {
                        content = content.replace("Информационное агентство ТАСС", "")
                            .replace("подробности на сайте", "")
                            .trim()
                    }
                    
                    if (title.isNotBlank()) {
                        newsList.add(NewsItem(
                            id = id,
                            title = title,
                            source = "ТАСС",
                            content = if (content.isNotBlank()) content else "Новость от информационного агентства ТАСС",
                            link = link,
                            pubDate = pubDate
                        ))
                        debugMessages.add("Добавлена новость $id: ${title.take(50)}...")
                        id++
                    }
                } catch (e: Exception) {
                    debugMessages.add("Ошибка при обработке элемента $id: ${e.message}")
                }
            }
            
            inputStream.close()
            
        } catch (e: Exception) {
            debugMessages.add("ОШИБКА ТАСС: ${e.message}")
            Log.e("TASSNews", "Error loading TASS News", e)
        }

        updateDebugInfo(debugMessages.joinToString("\n"))
        return if (newsList.isNotEmpty()) newsList else generateSampleNews("ТАСС")
    }

    private fun loadFullTextFromTASSPage(url: String): String {
        return try {
            val doc = Jsoup.connect(url)
                .timeout(10000)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                .get()
            
            // Основные селекторы для контента ТАСС
            val contentSelectors = listOf(
                ".text-block", 
                ".news-text",
                ".article-content",
                ".content",
                "[class*=\"text\"]",
                "[class*=\"content\"]",
                ".news-block",
                ".article-body"
            )
            
            for (selector in contentSelectors) {
                val elements = doc.select(selector)
                if (elements.isNotEmpty()) {
                    val text = elements.text().trim()
                    if (text.length > 100) {
                        return text
                    }
                }
            }
            
            // Альтернативный подход: ищем параграфы с текстом
            val paragraphs = doc.select("p")
            val meaningfulText = StringBuilder()
            
            for (paragraph in paragraphs) {
                val text = paragraph.text().trim()
                if (text.length > 50 && 
                    !text.contains("©") && 
                    !text.contains("ТАСС") &&
                    !text.contains("tass.ru")) {
                    meaningfulText.append(text).append("\n\n")
                }
            }
            
            if (meaningfulText.isNotEmpty()) {
                return meaningfulText.toString().trim()
            }
            
            ""
        } catch (e: Exception) {
            Log.e("TASSFullText", "Error loading full text from $url", e)
            ""
        }
    }
    
    private fun updateDebugInfo(message: String) {
        runOnUiThread {
            val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
            val currentText = binding.tvDebugInfo.text.toString()
            val newText = "[$timestamp] $message\n${currentText.take(2000)}"
            binding.tvDebugInfo.text = newText
        }
    }
    
    private fun getStackTrace(e: Exception): String {
        return e.stackTrace.take(5).joinToString("\n") { it.toString() }
    }
    
    private fun generateSampleNews(source: String): List<NewsItem> {
        return listOf(
            NewsItem(1, "Новости временно недоступны", source, "Пожалуйста, проверьте подключение к интернету и попробуйте позже"),
            NewsItem(2, "Попробуйте позже", source, "Сервер может быть временно недоступен"),
            NewsItem(3, "Проверьте подключение к интернету", source, "Убедитесь, что у вас есть стабильное интернет-соединение")
        )
    }
    
    override fun onDestroy() {
        super.onDestroy()
        coroutineScope.cancel()
    }
    
    companion object {
        const val SOURCE_NAME_EXTRA = "source_name"
    }
}