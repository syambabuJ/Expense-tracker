package com.example.expensetracker.fragments

import android.app.AlertDialog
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
import com.example.expensetracker.adapters.BudgetAdapter
import com.example.expensetracker.databinding.FragmentBudgetBinding
import com.example.expensetracker.databinding.DialogAddBudgetBinding
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.models.BudgetModel
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.repository.BudgetRepository
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.utils.Constants
import com.example.expensetracker.utils.DateHelper
import com.example.expensetracker.utils.SharedPrefManager
import com.example.expensetracker.utils.ValidationUtils
import com.example.expensetracker.viewmodel.BudgetViewModel
import com.example.expensetracker.viewmodel.BudgetViewModelFactory

class BudgetFragment : Fragment() {

    private var _binding: FragmentBudgetBinding? = null
    private val binding get() = _binding!!

    private lateinit var budgetViewModel: BudgetViewModel
    private lateinit var budgetAdapter: BudgetAdapter
    private lateinit var authManager: AuthManager
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBudgetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeManagers()
        setupViewModel()
        setupRecyclerView()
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
        val budgetRepository = BudgetRepository.getInstance(authManager, databaseManager)

        budgetViewModel = ViewModelProvider(
            this,
            BudgetViewModelFactory(budgetRepository, expenseRepository)
        ).get(BudgetViewModel::class.java)
    }

    private fun setupRecyclerView() {
        budgetAdapter = BudgetAdapter(
            onItemClick = { progress ->
                showBudgetDetails(progress)
            },
            onEditClick = { progress ->
                showEditBudgetDialog(progress.budget)
            }
        )

        binding.rvBudgets.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = budgetAdapter
        }
    }

    private fun setupClickListeners() {
        binding.fabAddBudget.setOnClickListener {
            showAddBudgetDialog()
        }

        binding.tvPreviousMonth.setOnClickListener {
            // Navigate to previous month
            Toast.makeText(requireContext(), "Previous month", Toast.LENGTH_SHORT).show()
        }

        binding.tvNextMonth.setOnClickListener {
            // Navigate to next month
            Toast.makeText(requireContext(), "Next month", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        budgetViewModel.budgetProgress.observe(viewLifecycleOwner) { progressList ->
            budgetAdapter.updateList(progressList)
            updateSummary(progressList)
        }

        budgetViewModel.totalBudget.observe(viewLifecycleOwner) { total ->
            binding.tvTotalBudget.text = String.format("$%.2f", total)
        }

        budgetViewModel.totalSpent.observe(viewLifecycleOwner) { spent ->
            binding.tvTotalSpent.text = String.format("$%.2f", spent)
        }

        budgetViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        budgetViewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                budgetViewModel.clearError()
            }
        }

        budgetViewModel.alerts.observe(viewLifecycleOwner) { alerts ->
            if (alerts.isNotEmpty()) {
                binding.tvAlertBadge.visibility = View.VISIBLE
                binding.tvAlertBadge.text = alerts.size.toString()
            } else {
                binding.tvAlertBadge.visibility = View.GONE
            }
        }
    }

    private fun updateSummary(progressList: List<BudgetProgress>) {
        if (progressList.isNotEmpty()) {
            val totalBudget = progressList.sumOf { it.budget.monthlyLimit }
            val totalSpent = progressList.sumOf { it.spent }
            val percentage = if (totalBudget > 0) (totalSpent / totalBudget * 100).toInt() else 0

            binding.progressOverall.progress = percentage.coerceIn(0, 100)
        }
    }

    private fun showAddBudgetDialog() {
        val dialogBinding = DialogAddBudgetBinding.inflate(LayoutInflater.from(requireContext()))

        // Setup category spinner
        ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            Constants.CATEGORIES
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            dialogBinding.spinnerCategory.adapter = adapter
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Add Budget")
            .setView(dialogBinding.root)
            .setPositiveButton("Save") { _, _ ->
                val category = dialogBinding.spinnerCategory.selectedItem.toString()
                val limitStr = dialogBinding.etLimit.text.toString()

                if (ValidationUtils.isValidBudgetLimit(limitStr)) {
                    val budget = BudgetModel(
                        category = category,
                        monthlyLimit = limitStr.toDouble(),
                        month = DateHelper.getCurrentMonth(),
                        warningThreshold = 80
                    )
                    budgetViewModel.addBudget(budget)
                } else {
                    Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEditBudgetDialog(budget: BudgetModel) {
        val dialogBinding = DialogAddBudgetBinding.inflate(LayoutInflater.from(requireContext()))

        // Setup category spinner
        ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            Constants.CATEGORIES
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            dialogBinding.spinnerCategory.adapter = adapter
        }

        // Set current values
        dialogBinding.spinnerCategory.setSelection(Constants.CATEGORIES.indexOf(budget.category))
        dialogBinding.etLimit.setText(budget.monthlyLimit.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Edit Budget")
            .setView(dialogBinding.root)
            .setPositiveButton("Update") { _, _ ->
                val category = dialogBinding.spinnerCategory.selectedItem.toString()
                val limitStr = dialogBinding.etLimit.text.toString()

                if (ValidationUtils.isValidBudgetLimit(limitStr)) {
                    budget.category = category
                    budget.monthlyLimit = limitStr.toDouble()
                    budgetViewModel.updateBudget(budget)
                } else {
                    Toast.makeText(requireContext(), "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showBudgetDetails(progress: BudgetProgress) {
        val budget = progress.budget
        val message = """
            Category: ${budget.category}
            Budget: $${budget.monthlyLimit}
            Spent: $${progress.spent}
            Remaining: $${progress.remaining}
            Used: ${progress.percentageUsed.toInt()}%
            Status: ${progress.status}
            
            Want to adjust this budget?
        """.trimIndent()

        AlertDialog.Builder(requireContext())
            .setTitle("Budget Details")
            .setMessage(message)
            .setPositiveButton("Edit") { _, _ ->
                showEditBudgetDialog(budget)
            }
            .setNegativeButton("Close", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}