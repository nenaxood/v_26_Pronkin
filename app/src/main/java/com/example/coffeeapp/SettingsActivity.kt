package com.example.coffeeapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeapp.databinding.ActivitySettingsBinding
import com.google.android.material.snackbar.Snackbar

/** Экран "Настройки": переключатели сохраняются в SharedPreferences. */
class SettingsActivity : AppCompatActivity() {

    companion object {
        private const val PREFS_NAME = "settings"
    }

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        binding.switchLocation.isChecked = prefs.getBoolean("show_location", false)
        binding.switchNotify.isChecked = prefs.getBoolean("notify_launch", true)
        binding.switchNews.isChecked = prefs.getBoolean("show_news", true)

        binding.switchLocation.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("show_location", isChecked).apply()
            val message = if (isChecked) "Включено отображение моего местоположения"
                else "Отключено отображение моего местоположения"
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
        }

        binding.switchNotify.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("notify_launch", isChecked).apply()
            val message = if (isChecked) "Уведомления о новом запуске включены"
                else "Уведомления о новом запуске отключены"
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
        }

        binding.switchNews.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("show_news", isChecked).apply()
            val message = if (isChecked) "Показ последних новостей включен"
                else "Показ последних новостей отключен"
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
        }

        binding.btnReset.setOnClickListener {
            prefs.edit().clear().apply()
            binding.switchLocation.isChecked = false
            binding.switchNotify.isChecked = true
            binding.switchNews.isChecked = true
            Snackbar.make(binding.root, "Настройки сброшены", Snackbar.LENGTH_SHORT).show()
        }

        binding.ivBack.setOnClickListener { finish() }
        binding.ivExit.setOnClickListener { finishAffinity() }
    }
}
