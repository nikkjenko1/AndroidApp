package com.ratemedia.app.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.ratemedia.app.MainActivity
import com.ratemedia.app.data.repository.RateMediaRepository
import com.ratemedia.app.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var repository: RateMediaRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        repository = RateMediaRepository(this)

        if (repository.isLoggedIn()) {
            navigateToMain()
            return
        }

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Prosim izpolnite vsa polja", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            login(email, password)
        }

        binding.tvRegister.setOnClickListener {
        }
    }

    private fun login(email: String, password: String) {
        showLoading(true)

        lifecycleScope.launch {
            val result = repository.login(email, password)

            showLoading(false)

            result.onSuccess { user ->
                Toast.makeText(
                    this@LoginActivity,
                    "Dobrodošli, ${user.userName}!",
                    Toast.LENGTH_SHORT
                ).show()
                navigateToMain()
            }.onFailure { error ->
                Toast.makeText(
                    this@LoginActivity,
                    "Napaka pri prijavi: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun showLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled = !loading
        binding.etEmail.isEnabled = !loading
        binding.etPassword.isEnabled = !loading
    }
}