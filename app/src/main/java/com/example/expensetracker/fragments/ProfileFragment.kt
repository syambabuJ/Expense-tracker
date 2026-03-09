package com.example.expensetracker.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.expensetracker.R
import com.example.expensetracker.activities.LoginActivity
import com.example.expensetracker.activities.MainActivity
import com.example.expensetracker.activities.SettingsActivity
import com.example.expensetracker.databinding.FragmentProfileBinding
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.repository.UserRepository
import com.example.expensetracker.utils.Constants
import com.example.expensetracker.utils.SharedPrefManager
import com.google.firebase.auth.FirebaseUser

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var authManager: AuthManager
    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var userRepository: UserRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeManagers()
        setupClickListeners()
        loadUserData()
    }

    private fun initializeManagers() {
        authManager = AuthManager.getInstance()
        sharedPrefManager = SharedPrefManager.getInstance(requireContext())

        val databaseManager = DatabaseManager.getInstance()
        userRepository = UserRepository.getInstance(authManager, databaseManager, sharedPrefManager)
    }

    private fun setupClickListeners() {
        binding.btnSettings.setOnClickListener {
            (activity as? MainActivity)?.navigateToSettings()
        }

        binding.btnCurrency.setOnClickListener {
            showCurrencyDialog()
        }

        binding.btnNotifications.setOnClickListener {
            toggleNotifications()
        }

        binding.btnDarkMode.setOnClickListener {
            toggleDarkMode()
        }

        binding.btnAbout.setOnClickListener {
            showAboutDialog()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutConfirmation()
        }
    }

    private fun loadUserData() {
        val user = authManager.currentUser
        if (user != null) {
            binding.tvName.text = user.displayName ?: "User"
            binding.tvEmail.text = user.email ?: ""

            // Load user statistics
            loadUserStats()
        }
    }

    private fun loadUserStats() {
        // TODO: Load actual stats from repository
        binding.tvMemberSince.text = "Member since: Mar 2026"
        binding.tvTotalExpenses.text = "Total expenses: $0"
        binding.tvTotalSaved.text = "Total saved: $0"
    }

    private fun showCurrencyDialog() {
        val currencies = Constants.CATEGORIES // Replace with actual currency list
        val currentCurrency = sharedPrefManager.getCurrency()

        AlertDialog.Builder(requireContext())
            .setTitle("Select Currency")
            .setItems(currencies.toTypedArray()) { _, which ->
                val selectedCurrency = currencies[which]
                sharedPrefManager.saveCurrency(selectedCurrency)
                Toast.makeText(requireContext(), "Currency set to $selectedCurrency", Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun toggleNotifications() {
        val enabled = !sharedPrefManager.areNotificationsEnabled()
        sharedPrefManager.setNotificationsEnabled(enabled)

        val status = if (enabled) "enabled" else "disabled"
        Toast.makeText(requireContext(), "Notifications $status", Toast.LENGTH_SHORT).show()
        updateUI()
    }

    private fun toggleDarkMode() {
        val enabled = !sharedPrefManager.isDarkModeEnabled()
        sharedPrefManager.setDarkModeEnabled(enabled)

        Toast.makeText(requireContext(), "Restart app to apply theme", Toast.LENGTH_LONG).show()
        updateUI()
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("About Smart Expense Tracker")
            .setMessage("Version 1.0\n\nYour personal financial assistant to track expenses, manage budgets, and save money with AI-powered insights.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showLogoutConfirmation() {
        AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout") { _, _ ->
                performLogout()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun performLogout() {
        userRepository.signOut()

        val intent = Intent(requireContext(), LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }

    private fun updateUI() {
        // Update switch/button states based on preferences
        // This would be implemented with actual switches in the layout
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}