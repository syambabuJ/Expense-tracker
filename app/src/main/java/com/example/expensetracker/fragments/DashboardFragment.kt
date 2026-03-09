package com.example.expensetracker.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expensetracker.R
import com.example.expensetracker.activities.AddExpenseActivity
import com.example.expensetracker.activities.BudgetActivity
import com.example.expensetracker.activities.MainActivity
import com.example.expensetracker.adapters.ExpenseAdapter
import com.example.expensetracker.databinding.FragmentDashboardBinding
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.repository.BudgetRepository
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.utils.BudgetCalculator
import com.example.expensetracker.utils.SharedPrefManager
import com.example.expensetracker.viewmodel.DashboardViewModel
import com.example.expensetracker.viewmodel.DashboardViewModelFactory

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!

    private lateinit var dashboardViewModel: DashboardViewModel
    private lateinit var expenseAdapter: ExpenseAdapter
    private lateinit var authManager: AuthManager
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeManagers()
        setupViewModel()
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        dashboardViewModel.loadDashboardData()
    }

    private fun initializeManagers() {
        authManager = AuthManager.getInstance()
        sharedPrefManager = SharedPrefManager.getInstance(requireContext())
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

    private fun setupRecyclerView() {
        expenseAdapter = ExpenseAdapter(
            onItemClick = { expense ->
                // Navigate to edit expense
                val intent = Intent(requireContext(), AddExpenseActivity::class.java)
                intent.putExtra("expense_id", expense.id)
                startActivity(intent)
            },
            onItemDelete = { expense ->
                showDeleteConfirmation(expense)
            }
        )

        binding.rvRecentExpenses.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = expenseAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            (activity as? MainActivity)?.navigateToAddExpense()
        }

        binding.tvViewAll.setOnClickListener {
            // Switch to expenses fragment
            activity?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)
                ?.selectedItemId = R.id.nav_expenses
        }

        binding.cardBudget.setOnClickListener {
            activity?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)
                ?.selectedItemId = R.id.nav_budget
        }

        binding.cardAnalytics.setOnClickListener {
            activity?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)
                ?.selectedItemId = R.id.nav_analytics
        }

        binding.cardAI.setOnClickListener {
            activity?.findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(R.id.bottomNavigation)
                ?.selectedItemId = R.id.nav_profile
        }
    }

    private fun observeViewModel() {
        dashboardViewModel.recentExpenses.observe(viewLifecycleOwner) { expenses ->
            expenseAdapter.submitList(expenses)
        }

        dashboardViewModel.totalSpent.observe(viewLifecycleOwner) { total ->
            binding.tvTotalAmount.text = String.format("$%.2f", total)
        }

        dashboardViewModel.totalBudget.observe(viewLifecycleOwner) { budget ->
            binding.tvBudgetAmount.text = String.format("$%.2f", budget)
        }

        dashboardViewModel.budgetProgress.observe(viewLifecycleOwner) { progressList ->
            updateBudgetProgress(progressList)
        }

        dashboardViewModel.categoryTotals.observe(viewLifecycleOwner) { totals ->
            binding.pieChartView.setData(totals)
        }

        dashboardViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        dashboardViewModel.greeting.observe(viewLifecycleOwner) { greeting ->
            binding.tvGreeting.text = greeting
        }
    }

    private fun updateBudgetProgress(progressList: List<BudgetProgress>) {
        if (progressList.isNotEmpty()) {
            val totalBudget = progressList.sumOf { it.budget.monthlyLimit }
            val totalSpent = progressList.sumOf { it.spent }
            val percentage = if (totalBudget > 0) (totalSpent / totalBudget * 100).toInt() else 0

            binding.progressBudget.progress = percentage.coerceIn(0, 100)
            binding.tvBudgetStatus.text = dashboardViewModel.getBudgetStatus()
            binding.tvRemaining.text = String.format("$%.2f left", dashboardViewModel.getRemainingBudget())
        } else {
            binding.progressBudget.progress = 0
            binding.tvBudgetStatus.text = "No Budget Set"
            binding.tvRemaining.text = "Set a budget to track"
        }
    }

    private fun showDeleteConfirmation(expense: ExpenseModel) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Expense")
            .setMessage("Are you sure you want to delete this expense?")
            .setPositiveButton("Delete") { _, _ ->
                dashboardViewModel.deleteExpense(expense.id)
                Toast.makeText(requireContext(), "Expense deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}