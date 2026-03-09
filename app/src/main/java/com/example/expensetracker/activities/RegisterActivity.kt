package com.example.expensetracker.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.expensetracker.databinding.ActivityRegisterBinding
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.repository.UserRepository
import com.example.expensetracker.utils.SharedPrefManager
import com.example.expensetracker.utils.ValidationUtils
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var authManager: AuthManager
    private lateinit var userRepository: UserRepository
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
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
        binding.btnSignup.setOnClickListener {
            attemptSignup()
        }

        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun attemptSignup() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        // Validate inputs
        var isValid = true

        if (name.isBlank()) {
            binding.etName.error = "Name is required"
            isValid = false
        }

        val emailError = ValidationUtils.getEmailError(email)
        if (emailError != null) {
            binding.etEmail.error = emailError
            isValid = false
        }

        val passwordError = ValidationUtils.getPasswordError(password)
        if (passwordError != null) {
            binding.etPassword.error = passwordError
            isValid = false
        }

        val confirmError = ValidationUtils.getConfirmPasswordError(password, confirmPassword)
        if (confirmError != null) {
            binding.etConfirmPassword.error = confirmError
            isValid = false
        }

        if (!isValid) return

        // Show loading
        binding.btnSignup.isEnabled = false
        binding.progressBar.visibility = android.view.View.VISIBLE

        // Attempt signup
        lifecycleScope.launch {
            val result = userRepository.signUp(email, password, name)

            binding.btnSignup.isEnabled = true
            binding.progressBar.visibility = android.view.View.GONE

            result.onSuccess {
                Toast.makeText(this@RegisterActivity, "Account created successfully!", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                finish()
            }.onFailure {
                Toast.makeText(this@RegisterActivity, "Signup failed: ${it.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
}