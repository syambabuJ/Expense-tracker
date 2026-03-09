package com.example.expensetracker.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.expensetracker.databinding.ActivityForgotPasswordBinding
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.repository.UserRepository
import com.example.expensetracker.utils.SharedPrefManager
import com.example.expensetracker.utils.ValidationUtils
import kotlinx.coroutines.launch

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private lateinit var authManager: AuthManager
    private lateinit var userRepository: UserRepository
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeManagers()
        setupClickListeners()
    }

    private fun initializeManagers() {
        authManager = AuthManager.getInstance()
        sharedPrefManager = SharedPrefManager.getInstance(this)
        userRepository = UserRepository.getInstance(authManager, sharedPrefManager)
    }

    private fun setupClickListeners() {
        binding.btnReset.setOnClickListener {
            attemptReset()
        }

        binding.tvBackToLogin.setOnClickListener {
            finish()
        }
    }

    private fun attemptReset() {
        val email = binding.etEmail.text.toString().trim()

        // Validate email
        val emailError = ValidationUtils.getEmailError(email)
        if (emailError != null) {
            binding.etEmail.error = emailError
            return
        }

        // Show loading
        binding.btnReset.isEnabled = false
        binding.progressBar.visibility = android.view.View.VISIBLE

        // Attempt password reset
        lifecycleScope.launch {
            val result = userRepository.resetPassword(email)

            binding.btnReset.isEnabled = true
            binding.progressBar.visibility = android.view.View.GONE

            result.onSuccess {
                Toast.makeText(
                    this@ForgotPasswordActivity,
                    "Password reset email sent. Check your inbox.",
                    Toast.LENGTH_LONG
                ).show()
                finish()
            }.onFailure {
                Toast.makeText(
                    this@ForgotPasswordActivity,
                    "Failed: ${it.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}