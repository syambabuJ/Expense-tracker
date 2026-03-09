package com.example.expensetracker.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.lifecycle.ViewModelProvider
import com.example.expensetracker.databinding.ActivitySettingsBinding
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.repository.UserRepository
import com.example.expensetracker.utils.Constants
import com.example.expensetracker.utils.SharedPrefManager
import com.example.expensetracker.viewmodel.SettingsViewModel

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var settingsViewModel: SettingsViewModel
    private lateinit var authManager: AuthManager
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeManagers()
        setupViewModel()
        setupToolbar()
        setupClickListeners()
        loadCurrentSettings()
        observeViewModel()
    }

    private fun initializeManagers() {
        authManager = AuthManager.getInstance()
        sharedPrefManager = SharedPrefManager.getInstance(this)
    }

    private fun setupViewModel() {
        val databaseManager = DatabaseManager.getInstance()
        val userRepository = UserRepository.getInstance(authManager, databaseManager, sharedPrefManager)

        settingsViewModel = ViewModelProvider(
            this,
            SettingsViewModelFactory(userRepository, sharedPrefManager)
        ).get(SettingsViewModel::class.java)
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Settings"
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupClickListeners() {
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            settingsViewModel.updateNotificationPreference(isChecked)
        }

        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            settingsViewModel.updateDarkModePreference(isChecked)
        }

        binding.btnCurrency.setOnClickListener {
            showCurrencyDialog()
        }

        binding.btnLanguage.setOnClickListener {
            showLanguageDialog()
        }

        binding.btnAbout.setOnClickListener {
            showAboutDialog()
        }

        binding.btnPrivacyPolicy.setOnClickListener {
            showPrivacyPolicyDialog()
        }

        binding.btnTermsConditions.setOnClickListener {
            showTermsDialog()
        }

        binding.btnFeedback.setOnClickListener {
            sendFeedback()
        }

        binding.btnRateApp.setOnClickListener {
            rateApp()
        }

        binding.btnShareApp.setOnClickListener {
            shareApp()
        }

        binding.btnExportData.setOnClickListener {
            exportData()
        }

        binding.btnBackupRestore.setOnClickListener {
            showBackupDialog()
        }

        binding.btnClearData.setOnClickListener {
            showClearDataConfirmation()
        }
    }

    private fun loadCurrentSettings() {
        // Load notifications preference
        val notificationsEnabled = sharedPrefManager.areNotificationsEnabled()
        binding.switchNotifications.isChecked = notificationsEnabled

        // Load dark mode preference
        val darkModeEnabled = sharedPrefManager.isDarkModeEnabled()
        binding.switchDarkMode.isChecked = darkModeEnabled

        // Load currency preference
        val currency = sharedPrefManager.getCurrency()
        binding.tvCurrencyValue.text = currency

        // Load user email
        val userEmail = authManager.currentUser?.email ?: "Not logged in"
        binding.tvUserEmail.text = userEmail
    }

    private fun observeViewModel() {
        settingsViewModel.notificationsEnabled.observe(this) { enabled ->
            binding.switchNotifications.isChecked = enabled
        }

        settingsViewModel.darkModeEnabled.observe(this) { enabled ->
            binding.switchDarkMode.isChecked = enabled
            applyDarkMode(enabled)
        }

        settingsViewModel.currency.observe(this) { currency ->
            binding.tvCurrencyValue.text = currency
        }

        settingsViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        }

        settingsViewModel.message.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                settingsViewModel.clearMessage()
            }
        }
    }

    private fun applyDarkMode(enabled: Boolean) {
        if (enabled) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }

    private fun showCurrencyDialog() {
        val currencies = arrayOf("USD", "EUR", "GBP", "JPY", "INR", "CAD", "AUD", "CNY")
        val currentCurrency = sharedPrefManager.getCurrency()

        android.app.AlertDialog.Builder(this)
            .setTitle("Select Currency")
            .setSingleChoiceItems(currencies, currencies.indexOf(currentCurrency)) { dialog, which ->
                val selectedCurrency = currencies[which]
                settingsViewModel.updateCurrency(selectedCurrency)
                dialog.dismiss()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showLanguageDialog() {
        val languages = arrayOf("English", "Spanish", "French", "German", "Hindi", "Chinese")

        android.app.AlertDialog.Builder(this)
            .setTitle("Select Language")
            .setItems(languages) { _, which ->
                Toast.makeText(this, "Language changed to ${languages[which]}", Toast.LENGTH_SHORT).show()
                // Implement language change logic here
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAboutDialog() {
        val appVersion = "1.0.0"
        val message = """
            Smart Expense Tracker
            Version $appVersion
            
            Your personal financial assistant to track expenses, 
            manage budgets, and save money with AI-powered insights.
            
            Developed with ❤️
            © 2026 All Rights Reserved
        """.trimIndent()

        android.app.AlertDialog.Builder(this)
            .setTitle("About")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showPrivacyPolicyDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Privacy Policy")
            .setMessage("Your privacy is important to us. We only collect data necessary to provide expense tracking services. Read our full privacy policy on our website.")
            .setPositiveButton("OK", null)
            .setNeutralButton("View Online") { _, _ ->
                // Open privacy policy URL
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
                intent.data = android.net.Uri.parse("https://yourapp.com/privacy")
                startActivity(intent)
            }
            .show()
    }

    private fun showTermsDialog() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Terms & Conditions")
            .setMessage("By using this app, you agree to our terms and conditions. Read full terms on our website.")
            .setPositiveButton("OK", null)
            .setNeutralButton("View Online") { _, _ ->
                // Open terms URL
                val intent = android.content.Intent(android.content.Intent.ACTION_VIEW)
                intent.data = android.net.Uri.parse("https://yourapp.com/terms")
                startActivity(intent)
            }
            .show()
    }

    private fun sendFeedback() {
        val intent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
            data = android.net.Uri.parse("mailto:")
            putExtra(android.content.Intent.EXTRA_EMAIL, arrayOf("support@expensetracker.com"))
            putExtra(android.content.Intent.EXTRA_SUBJECT, "Feedback on Smart Expense Tracker")
            putExtra(android.content.Intent.EXTRA_TEXT, "I'd like to share some feedback...")
        }

        if (intent.resolveActivity(packageManager) != null) {
            startActivity(intent)
        } else {
            Toast.makeText(this, "No email app found", Toast.LENGTH_SHORT).show()
        }
    }

    private fun rateApp() {
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            data = android.net.Uri.parse("market://details?id=$packageName")
            setPackage("com.android.vending")
        }

        try {
            startActivity(intent)
        } catch (e: Exception) {
            // If Play Store app not installed, open in browser
            startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW)
                .setData(android.net.Uri.parse("https://play.google.com/store/apps/details?id=$packageName")))
        }
    }

    private fun shareApp() {
        val shareIntent = android.content.Intent().apply {
            action = android.content.Intent.ACTION_SEND
            putExtra(android.content.Intent.EXTRA_TEXT,
                "Check out Smart Expense Tracker app! It helps track expenses and save money. Download it here: https://play.google.com/store/apps/details?id=$packageName")
            type = "text/plain"
        }
        startActivity(android.content.Intent.createChooser(shareIntent, "Share via"))
    }

    private fun exportData() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Export Data")
            .setMessage("Choose export format")
            .setPositiveButton("CSV") { _, _ ->
                settingsViewModel.exportData("csv")
            }
            .setNeutralButton("PDF") { _, _ ->
                settingsViewModel.exportData("pdf")
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showBackupDialog() {
        val options = arrayOf("Backup to Google Drive", "Restore from Google Drive", "Local Backup", "Local Restore")

        android.app.AlertDialog.Builder(this)
            .setTitle("Backup & Restore")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> settingsViewModel.backupToCloud()
                    1 -> settingsViewModel.restoreFromCloud()
                    2 -> settingsViewModel.localBackup()
                    3 -> settingsViewModel.localRestore()
                }
            }
            .show()
    }

    private fun showClearDataConfirmation() {
        android.app.AlertDialog.Builder(this)
            .setTitle("Clear All Data")
            .setMessage("Are you sure? This will delete all your expenses and budgets. This action cannot be undone!")
            .setPositiveButton("Clear") { _, _ ->
                settingsViewModel.clearAllData()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}