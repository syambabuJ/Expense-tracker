package com.example.expensetracker.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import com.example.expensetracker.databinding.FragmentAIBinding
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.network.ApiService
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.utils.SharedPrefManager
import com.example.expensetracker.viewmodel.AIViewModel
import com.example.expensetracker.viewmodel.AIViewModelFactory

class AIFragment : Fragment() {

    private var _binding: FragmentAIBinding? = null
    private val binding get() = _binding!!

    private lateinit var aiViewModel: AIViewModel
    private lateinit var authManager: AuthManager
    private lateinit var sharedPrefManager: SharedPrefManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAIBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initializeManagers()
        setupViewModel()
        setupClickListeners()
        observeViewModel()

        aiViewModel.analyzeSpending()
    }

    private fun initializeManagers() {
        authManager = AuthManager.getInstance()
        sharedPrefManager = SharedPrefManager.getInstance(requireContext())
    }

    private fun setupViewModel() {
        val databaseManager = DatabaseManager.getInstance()
        val expenseRepository = ExpenseRepository.getInstance(authManager, databaseManager)
        val apiService = ApiService()

        aiViewModel = ViewModelProvider(
            this,
            AIViewModelFactory(expenseRepository, apiService)
        ).get(AIViewModel::class.java)
    }

    private fun setupClickListeners() {
        binding.btnRefresh.setOnClickListener {
            aiViewModel.analyzeSpending()
        }

        binding.btnFoodTip.setOnClickListener {
            showCategoryTip("Food")
        }

        binding.btnShoppingTip.setOnClickListener {
            showCategoryTip("Shopping")
        }

        binding.btnTransportTip.setOnClickListener {
            showCategoryTip("Transport")
        }
    }

    private fun observeViewModel() {
        aiViewModel.advice.observe(viewLifecycleOwner) { advice ->
            binding.tvAdvice.text = advice
        }

        aiViewModel.tips.observe(viewLifecycleOwner) { tips ->
            updateTipsList(tips)
        }

        aiViewModel.potentialSavings.observe(viewLifecycleOwner) { savings ->
            binding.tvPotentialSavings.text = String.format("$%.2f", savings)
        }

        aiViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnRefresh.isEnabled = !isLoading
        }

        aiViewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                aiViewModel.clearError()
            }
        }
    }

    private fun updateTipsList(tips: List<String>) {
        binding.llTips.removeAllViews()

        if (tips.isEmpty()) {
            val emptyView = LayoutInflater.from(requireContext()).inflate(
                R.layout.item_tip_empty,
                binding.llTips,
                false
            )
            binding.llTips.addView(emptyView)
            return
        }

        for (tip in tips) {
            val tipView = LayoutInflater.from(requireContext()).inflate(
                R.layout.item_tip,
                binding.llTips,
                false
            )

            val tvTip = tipView.findViewById<android.widget.TextView>(R.id.tvTip)
            tvTip.text = tip

            binding.llTips.addView(tipView)
        }
    }

    private fun showCategoryTip(category: String) {
        val tip = aiViewModel.getCategorySpecificAdvice(category, 0.0)
        Toast.makeText(requireContext(), tip, Toast.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}