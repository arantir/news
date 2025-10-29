package com.example.myapp

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Включаем ActionBar с кнопкой назад
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)
        
        setupClickListeners()
    }

    // Добавляем обработчик кнопки назад в ActionBar
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
    
    private fun setupClickListeners() {
        binding.btnGoogleNews.setOnClickListener {
            openNewsSource(getString(R.string.google_news))
        }
        
        binding.btnLentaNews.setOnClickListener {
            openNewsSource(getString(R.string.lenta_news))
        }
        
        binding.btnBbcNews.setOnClickListener {
            openNewsSource(getString(R.string.bbc_news))
        }
        
        binding.btnTechCrunch.setOnClickListener {
            openNewsSource(getString(R.string.tech_crunch))
        }
        
        binding.btnAssociatedPress.setOnClickListener {
            openNewsSource(getString(R.string.associated_press))
        }
        
        binding.btnRiaNews.setOnClickListener {
            openNewsSource(getString(R.string.ria_news))
        }
        
        binding.btnTassNews.setOnClickListener {
            openNewsSource(getString(R.string.tass_news))
        }
        
        binding.btnExit.setOnClickListener {
            finish()
        }
    }
    
    private fun openNewsSource(sourceName: String) {
        val intent = Intent(this, NewsSourceActivity::class.java).apply {
            putExtra(NewsSourceActivity.SOURCE_NAME_EXTRA, sourceName)
        }
        startActivity(intent)
    }
}