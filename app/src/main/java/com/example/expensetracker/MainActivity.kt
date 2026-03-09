package com.example.expensetracker.activities

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.expensetracker.R
import com.example.expensetracker.databinding.ActivityMainBinding
import com.example.expensetracker.fragments.*
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.repository.BudgetRepository
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.utils.NotificationHelper
import com.example.expensetracker.utils.SharedPrefManager
import com.example.expensetracker.viewmodel.DashboardViewModel
import com.example.expensetracker.viewmodel.DashboardViewModelFactory
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity(), BottomNavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityMainBinding
    private lateinit var authManager: AuthManager
    private lateinit var sharedPrefManager: SharedPrefManager
    private lateinit var notificationHelper: NotificationHelper

    // Shared ViewModel for data across fragments
    private lateinit var dashboardViewModel: DashboardViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeManagers()
        setupToolbar()
        setupViewModel()
        setupBottomNavigation()
        setupClickListeners()

        // Load default fragment
        if (savedInstanceState == null) {
            loadFragment(DashboardFragment(), "Dashboard")
            binding.bottomNavigation.selectedItemId = R.id.nav_home
        }
    }

    private fun initializeManagers() {
        authManager = AuthManager.getInstance()
        sharedPrefManager = SharedPrefManager.getInstance(this)
        notificationHelper = NotificationHelper(this)
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Smart Expense Tracker"
    }

    private fun setupViewModel() {
        val databaseManager = DatabaseManager.getInstance()
        val expenseRepository = ExpenseRepository.getInstance(authManager, databaseManager)
        val budgetRepository = BudgetRepository.getInstance(authManager, databaseManager)

        dashboardViewModel = ViewModelProvider(
            this,
            DashboardViewModelFactory(expenseRepository, budgetRepository)
        ).get(DashboardViewModel::class.java)
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnNavigationItemSelectedListener(this)
    }

    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            // Handle FAB click based on current fragment
            val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
            when (currentFragment) {
                is DashboardFragment -> currentFragment.onFabClick()
                is ExpensesFragment -> currentFragment.onFabClick()
                is BudgetFragment -> currentFragment.onFabClick()
                else -> {
                    // Default: open add expense
                    AddExpenseBottomSheet.newInstance().show(supportFragmentManager, "AddExpense")
                }
            }
        }

        binding.ivProfile.setOnClickListener {
            // Navigate to profile fragment
            loadFragment(ProfileFragment(), "Profile")
            binding.bottomNavigation.selectedItemId = R.id.nav_profile
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        var fragment: Fragment? = null
        var title = ""

        when (item.itemId) {
            R.id.nav_home -> {
                fragment = DashboardFragment()
                title = "Dashboard"
            }
            R.id.nav_expenses -> {
                fragment = ExpensesFragment()
                title = "Expenses"
            }
            R.id.nav_budget -> {
                fragment = BudgetFragment()
                title = "Budget"
            }
            R.id.nav_analytics -> {
                fragment = AnalyticsFragment()
                title = "Analytics"
            }
            R.id.nav_profile -> {
                fragment = ProfileFragment()
                title = "Profile"
            }
        }

        return loadFragment(fragment, title)
    }

    private fun loadFragment(fragment: Fragment?, title: String): Boolean {
        if (fragment != null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit()
            supportActionBar?.title = title

            // Update FAB visibility based on fragment
            updateFabVisibility(fragment)
            return true
        }
        return false
    }

    private fun updateFabVisibility(fragment: Fragment) {
        when (fragment) {
            is DashboardFragment, is ExpensesFragment, is BudgetFragment -> {
                binding.fabAdd.show()
            }
            else -> {
                binding.fabAdd.hide()
            }
        }
    }

    // ========== PUBLIC METHODS FOR FRAGMENTS ==========

    /**
     * Method to get shared ViewModel from fragments
     */
    fun getSharedViewModel(): DashboardViewModel = dashboardViewModel

    /**
     * Method to show add expense bottom sheet from fragments
     */
    fun showAddExpenseBottomSheet() {
        AddExpenseBottomSheet.newInstance().show(supportFragmentManager, "AddExpense")
    }

    /**
     * Method to navigate to AddExpenseActivity
     * FIXED: Removed incorrect 'intent=' parameter name
     */
    fun navigateToAddExpense() {
        startActivity(Intent(this, AddExpenseActivity::class.java))
    }

    /**
     * Method to navigate to SettingsActivity
     * FIXED: Removed incorrect 'intent=' parameter name
     */
    fun navigateToSettings() {
        startActivity(Intent(this, SettingsActivity::class.java))
    }

    /**
     * Method to update toolbar title from fragments
     */
    fun updateToolbarTitle(title: String) {
        supportActionBar?.title = title
    }

    // Handle back button to close app on home fragment
    override fun onBackPressed() {
        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (currentFragment !is DashboardFragment) {
            // Navigate to home fragment
            loadFragment(DashboardFragment(), "Dashboard")
            binding.bottomNavigation.selectedItemId = R.id.nav_home
        } else {
            super.onBackPressed()
        }
    }
}