package com.example.coffeeapp

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeapp.databinding.ActivityLoginBinding
import com.example.coffeeapp.db.DatabaseHelper

/** Экран "Access manager": регистрация и вход по логину/паролю из SQLite. */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var dbHelper: DatabaseHelper
    private var passwordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        binding.ivTogglePassword.setOnClickListener { togglePasswordVisibility() }

        binding.tvRegister.setOnClickListener { onRegisterClicked() }

        binding.btnLogin.setOnClickListener { onLoginClicked() }
    }

    private fun togglePasswordVisibility() {
        passwordVisible = !passwordVisible
        binding.etPassword.transformationMethod = if (passwordVisible) {
            binding.ivTogglePassword.setImageResource(R.drawable.ic_eye_off)
            HideReturnsTransformationMethod.getInstance()
        } else {
            binding.ivTogglePassword.setImageResource(R.drawable.ic_eye)
            PasswordTransformationMethod.getInstance()
        }
        binding.etPassword.setSelection(binding.etPassword.text?.length ?: 0)
    }

    private fun onRegisterClicked() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Введите имя пользователя и пароль", Toast.LENGTH_SHORT).show()
            return
        }
        val ok = dbHelper.registerUser(username, password)
        if (ok) {
            Toast.makeText(this, "Регистрация выполнена, теперь войдите", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Такой пользователь уже существует", Toast.LENGTH_SHORT).show()
        }
    }

    private fun onLoginClicked() {
        val username = binding.etUsername.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        if (dbHelper.checkUser(username, password)) {
            val intent = Intent(this, NewsActivity::class.java)
            intent.putExtra(NewsActivity.EXTRA_USERNAME, username)
            startActivity(intent)
        } else {
            Toast.makeText(this, "Неверный логин или пароль", Toast.LENGTH_SHORT).show()
        }
    }
}
