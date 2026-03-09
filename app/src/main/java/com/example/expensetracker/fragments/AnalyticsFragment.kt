package com.example.expensetracker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.expensetracker.databinding.FragmentAnalyticsBinding
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.repository.BudgetRepository
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.utils.Constants
import com.example.expensetracker.utils.DateHelper
import com.example.expensetracker.utils.SharedPrefManager
import com.example.expensetracker.viewmodel.DashboardViewModel
import com.example.expensetracker.viewmodel.DashboardViewModelFactory

class AnalyticsFragment : Fragment() {

    private var _binding: FragmentAnalyticsBinding? = null
    private val binding get() = _binding!!

    private lateinit var dashboardViewModel: DashboardViewModel
    private lateinit var authManager: AuthManager
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAnalyticsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeManagers()
        setupViewModel()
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

    private fun setupClickListeners() {
        binding.btnWeek.setOnClickListener {
            updatePeriod("week")
        }

        binding.btnMonth.setOnClickListener {
            updatePeriod("month")
        }

        binding.btnYear.setOnClickListener {
            updatePeriod("year")
        }
    }

    private fun observeViewModel() {
        dashboardViewModel.categoryTotals.observe(viewLifecycleOwner) { totals ->
            updateCategoryBreakdown(totals)
            binding.pieChartView.setData(totals)
        }

        dashboardViewModel.totalSpent.observe(viewLifecycleOwner) { total ->
            binding.tvTotalSpent.text = String.format("$%.2f", total)
        }

        dashboardViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }
    }

    private fun updateCategoryBreakdown(totals: Map<String, Double>) {
        val sortedTotals = totals.toList().sortedByDescending { (_, value) -> value }

        // Clear previous views
        binding.llCategoryBreakdown.removeAllViews()

        if (sortedTotals.isEmpty()) {
            val emptyView = LayoutInflater.from(requireContext()).inflate(
                R.layout.item_category_empty,
                binding.llCategoryBreakdown,
                false
            )
            binding.llCategoryBreakdown.addView(emptyView)
            return
        }

        // Add category items
        for ((category, amount) in sortedTotals) {
            val itemView = LayoutInflater.from(requireContext()).inflate(
                R.layout.item_category_breakdown,
                binding.llCategoryBreakdown,
                false
            )

            val colorView = itemView.findViewById<View>(R.id.viewColor)
            val tvCategory = itemView.findViewById<android.widget.TextView>(R.id.tvCategory)
            val tvAmount = itemView.findViewById<android.widget.TextView>(R.id.tvAmount)
            val tvPercentage = itemView.findViewById<android.widget.TextView>(R.id.tvPercentage)

            val colorRes = Constants.CATEGORY_COLORS[category] ?: R.color.other
            colorView.setBackgroundResource(colorRes)

            tvCategory.text = category
            tvAmount.text = String.format("$%.2f", amount)

            val total = totals.values.sum()
            val percentage = if (total > 0) (amount / total * 100).toInt() else 0
            tvPercentage.text = "$percentage%"

            binding.llCategoryBreakdown.addView(itemView)
        }
    }

    private fun updatePeriod(period: String) {
        // Update button states
        binding.btnWeek.isEnabled = period != "week"
        binding.btnMonth.isEnabled = period != "month"
        binding.btnYear.isEnabled = period != "year"

        Toast.makeText(requireContext(), "Showing $period data", Toast.LENGTH_SHORT).show()
        // TODO: Implement period-based filtering
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}