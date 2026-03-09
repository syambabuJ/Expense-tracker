package com.example.expensetracker.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.expensetracker.R
import com.example.expensetracker.activities.AddExpenseActivity
import com.example.expensetracker.activities.MainActivity
import com.example.expensetracker.adapters.ExpenseAdapter
import com.example.expensetracker.databinding.FragmentExpensesBinding
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.utils.Constants
import com.example.expensetracker.utils.DateHelper
import com.example.expensetracker.utils.SharedPrefManager
import com.example.expensetracker.viewmodel.ExpenseViewModel
import com.example.expensetracker.viewmodel.ExpenseViewModelFactory

class ExpensesFragment : Fragment() {

    private var _binding: FragmentExpensesBinding? = null
    private val binding get() = _binding!!

    private lateinit var expenseViewModel: ExpenseViewModel
    private lateinit var expenseAdapter: ExpenseAdapter
    private lateinit var authManager: AuthManager
    private lateinit var sharedPrefManager: SharedPrefManager

    private var selectedCategory: String = "All"
    private var selectedMonth: String = DateHelper.getCurrentMonth()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExpensesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeManagers()
        setupViewModel()
        setupRecyclerView()
        setupSpinners()
        setupClickListeners()
        observeViewModel()
    }

    private fun initializeManagers() {
        authManager = AuthManager.getInstance()
        sharedPrefManager = SharedPrefManager.getInstance(requireContext())
    }

    private fun setupViewModel() {
        val databaseManager = DatabaseManager.getInstance()
        val expenseRepository = ExpenseRepository.getInstance(authManager, databaseManager)

        expenseViewModel = ViewModelProvider(
            this,
            ExpenseViewModelFactory(expenseRepository)
        ).get(ExpenseViewModel::class.java)
    }

    private fun setupRecyclerView() {
        expenseAdapter = ExpenseAdapter(
            onItemClick = { expense ->
                val intent = Intent(requireContext(), AddExpenseActivity::class.java)
                intent.putExtra("expense_id", expense.id)
                startActivity(intent)
            },
            onItemDelete = { expense ->
                showDeleteConfirmation(expense)
            }
        )

        binding.rvExpenses.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = expenseAdapter
        }
    }

    private fun setupSpinners() {
        // Category spinner
        val categories = mutableListOf("All")
        categories.addAll(Constants.CATEGORIES)

        ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerCategory.adapter = adapter
        }

        // Month spinner (last 6 months)
        val months = mutableListOf<String>()
        val currentMonth = DateHelper.getCurrentMonth()
        months.add("Current Month")
        months.add("Last Month")
        months.add("Last 3 Months")
        months.add("All Time")

        ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            months
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerMonth.adapter = adapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAdd.setOnClickListener {
            (activity as? MainActivity)?.navigateToAddExpense()
        }

        binding.btnApplyFilter.setOnClickListener {
            applyFilters()
        }

        binding.btnClearFilter.setOnClickListener {
            selectedCategory = "All"
            selectedMonth = DateHelper.getCurrentMonth()
            binding.spinnerCategory.setSelection(0)
            binding.spinnerMonth.setSelection(0)
            filterExpenses()
        }
    }

    private fun observeViewModel() {
        expenseViewModel.expenses.observe(viewLifecycleOwner) { expenses ->
            filterExpenses(expenses)
            updateTotal(expenses)
        }

        expenseViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        expenseViewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                expenseViewModel.clearError()
            }
        }
    }

    private fun applyFilters() {
        selectedCategory = binding.spinnerCategory.selectedItem.toString()
        val monthFilter = binding.spinnerMonth.selectedItem.toString()

        selectedMonth = when (monthFilter) {
            "Current Month" -> DateHelper.getCurrentMonth()
            "Last Month" -> DateHelper.getPreviousMonth()
            "Last 3 Months" -> "last3"
            "All Time" -> "all"
            else -> DateHelper.getCurrentMonth()
        }

        filterExpenses()
    }

    private fun filterExpenses(expenses: List<ExpenseModel> = expenseViewModel.expenses.value ?: emptyList()) {
        var filtered = expenses

        // Filter by category
        if (selectedCategory != "All") {
            filtered = filtered.filter { it.category == selectedCategory }
        }

        // Filter by month
        when (selectedMonth) {
            "all" -> { /* no filter */ }
            "last3" -> {
                val currentMonth = DateHelper.getCurrentMonth()
                val currentMonthParts = currentMonth.split("-")
                val currentMonthNum = currentMonthParts[0].toInt()
                val currentYear = currentMonthParts[1]

                filtered = filtered.filter { expense ->
                    val expenseParts = expense.date.substring(3).split("-") // MM-yyyy
                    val expenseMonth = expenseParts[0].toInt()
                    val expenseYear = expenseParts[1]

                    expenseYear == currentYear && expenseMonth >= currentMonthNum - 2
                }
            }
            else -> {
                filtered = filtered.filter { it.isCurrentMonth(selectedMonth) }
            }
        }

        // Sort by date (newest first)
        filtered = filtered.sortedByDescending { it.date }

        expenseAdapter.submitList(filtered)

        // Update empty state
        if (filtered.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.rvExpenses.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.rvExpenses.visibility = View.VISIBLE
        }
    }

    private fun updateTotal(expenses: List<ExpenseModel>) {
        val filtered = if (selectedCategory != "All") {
            expenses.filter { it.category == selectedCategory }
        } else {
            expenses
        }

        val total = filtered.sumOf { it.amount }
        binding.tvTotalAmount.text = String.format("Total: $%.2f", total)
    }

    private fun showDeleteConfirmation(expense: ExpenseModel) {
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Expense")
            .setMessage("Are you sure you want to delete this expense?")
            .setPositiveButton("Delete") { _, _ ->
                expenseViewModel.deleteExpense(expense.id)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}