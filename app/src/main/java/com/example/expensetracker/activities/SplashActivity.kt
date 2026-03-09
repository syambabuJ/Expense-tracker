package com.example.expensetracker.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.example.expensetracker.MainActivity
import com.example.expensetracker.R
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.utils.SharedPrefManager

class SplashActivity : AppCompatActivity() {

    private lateinit var authManager: AuthManager
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        authManager = AuthManager.getInstance()
        sharedPrefManager = SharedPrefManager.getInstance(this)

        Handler(Looper.getMainLooper()).postDelayed({
            navigateToNextScreen()
        }, 2000) // 2 second delay
    }

    private fun navigateToNextScreen() {
        val intent = if (authManager.isUserLoggedIn()) {
            // User is logged in, go to Dashboard
            Intent(this, MainActivity::class.java)
        } else {
            // User is not logged in, go to Login
            Intent(this, LoginActivity::class.java)
        }
        startActivity(intent)
        finish()
    }
}