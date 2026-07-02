package com.example.coffeeapp

import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeapp.databinding.ActivityNewsBinding
import com.example.coffeeapp.databinding.ItemNewsBinding
import com.example.coffeeapp.db.DatabaseHelper
import com.example.coffeeapp.model.NewsItem

/** Экран "News": приветствие, новости из SQLite, переход в настройки и вызов камеры. */
class NewsActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_USERNAME = "username"
        private const val PREFS_NAME = "settings"
        private const val KEY_SHOW_NEWS = "show_news"
    }

    private lateinit var binding: ActivityNewsBinding
    private lateinit var dbHelper: DatabaseHelper

    // Открывает системное приложение "Камера" и получает результат съёмки.
    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        Toast.makeText(this, "Снимок сделан", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        val username = intent.getStringExtra(EXTRA_USERNAME) ?: "Гость"
        binding.tvUsername.text = "$username!"

        binding.ivSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        binding.btnExit.setOnClickListener { finish() }
        binding.btnOnline.setOnClickListener {
            Toast.makeText(this, "Вы в сети", Toast.LENGTH_SHORT).show()
        }
        binding.btnSnapshot.setOnClickListener { openCamera() }
    }

    override fun onResume() {
        super.onResume()
        refreshNews()
    }

    private fun refreshNews() {
        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val showNews = prefs.getBoolean(KEY_SHOW_NEWS, true)

        binding.newsContainer.removeAllViews()
        if (showNews) {
            dbHelper.getAllNews().forEach { addNewsCard(it) }
        }
    }

    private fun addNewsCard(item: NewsItem) {
        val itemBinding = ItemNewsBinding.inflate(LayoutInflater.from(this), binding.newsContainer, false)
        itemBinding.tvTitle.text = item.description
        itemBinding.tvCategory.text = item.category

        if (item.category.contains("напитки")) {
            itemBinding.ivImage.setBackgroundResource(R.drawable.bg_news_coffee)
            itemBinding.ivImage.setImageResource(R.drawable.ic_coffee)
        } else {
            itemBinding.ivImage.setBackgroundResource(R.drawable.bg_news_pastry)
            itemBinding.ivImage.setImageResource(R.drawable.ic_pastry)
        }
        binding.newsContainer.addView(itemBinding.root)
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        if (intent.resolveActivity(packageManager) != null) {
            cameraLauncher.launch(intent)
        } else {
            Toast.makeText(this, "Камера не найдена на устройстве", Toast.LENGTH_SHORT).show()
        }
    }
}
