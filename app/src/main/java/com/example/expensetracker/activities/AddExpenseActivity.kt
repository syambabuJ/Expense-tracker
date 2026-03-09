package com.example.expensetracker.activities

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.example.expensetracker.databinding.ActivityAddExpenseBinding
import com.example.expensetracker.firebase.AuthManager
import com.example.expensetracker.firebase.DatabaseManager
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.repository.ExpenseRepository
import com.example.expensetracker.utils.Constants
import com.example.expensetracker.utils.DateHelper
import com.example.expensetracker.utils.SharedPrefManager
import com.example.expensetracker.utils.ValidationUtils
import com.example.expensetracker.viewmodel.ExpenseViewModel
import com.example.expensetracker.viewmodel.ExpenseViewModelFactory
import java.util.Calendar

class AddExpenseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddExpenseBinding
    private lateinit var expenseViewModel: ExpenseViewModel
    private lateinit var authManager: AuthManager
    private lateinit var sharedPrefManager: SharedPrefManager

    private var selectedDate: String = DateHelper.getCurrentDate()
    private var expenseId: String? = null
    private var isEditing: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddExpenseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initializeManagers()
        setupViewModel()
        setupToolbar()
        setupCategorySpinner()
        setupDatePicker()
        setupClickListeners()
        checkForEditMode()
    }

    private fun initializeManagers() {
        authManager = AuthManager.getInstance()
        sharedPrefManager = SharedPrefManager.getInstance(this)
    }

    private fun setupViewModel() {
        val databaseManager = DatabaseManager.getInstance()
        val expenseRepository = ExpenseRepository.getInstance(authManager, databaseManager)

        expenseViewModel = ViewModelProvider(
            this,
            ExpenseViewModelFactory(expenseRepository)
        ).get(ExpenseViewModel::class.java)

        expenseViewModel.error.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                expenseViewModel.clearError()
            }
        }

        expenseViewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
            binding.btnSave.isEnabled = !isLoading
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupCategorySpinner() {
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            Constants.CATEGORIES
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCategory.adapter = adapter
    }

    private fun setupDatePicker() {
        binding.etDate.setText(DateHelper.formatDisplayDate(selectedDate))

        binding.etDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    val monthFormatted = String.format("%02d", month + 1)
                    val dayFormatted = String.format("%02d", dayOfMonth)
                    selectedDate = "$dayFormatted-$monthFormatted-$year"
                    binding.etDate.setText(DateHelper.formatDisplayDate(selectedDate))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
    }

    private fun setupClickListeners() {
        binding.btnSave.setOnClickListener {
            if (isEditing) {
                updateExpense()
            } else {
                saveExpense()
            }
        }

        binding.btnCancel.setOnClickListener {
            onBackPressed()
        }
    }

    private fun checkForEditMode() {
        expenseId = intent.getStringExtra("expense_id")
        isEditing = intent.getBooleanExtra("is_editing", false)

        if (isEditing && expenseId != null) {
            supportActionBar?.title = "Edit Expense"
            loadExpenseForEdit()
        } else {
            supportActionBar?.title = "Add Expense"
        }
    }

    private fun loadExpenseForEdit() {
        expenseId?.let { id ->
            expenseViewModel.getExpenseById(id)
            // Observe the expense from ViewModel
            expenseViewModel.selectedExpense.observe(this) { expense ->
                expense?.let {
                    populateData(it)
                }
            }
        }
    }

    private fun populateData(expense: ExpenseModel) {
        val categoryIndex = Constants.CATEGORIES.indexOf(expense.category)
        if (categoryIndex >= 0) {
            binding.spinnerCategory.setSelection(categoryIndex)
        }
        binding.etAmount.setText(expense.amount.toString())
        binding.etNote.setText(expense.note)
        selectedDate = expense.date
        binding.etDate.setText(DateHelper.formatDisplayDate(expense.date))
    }

    private fun saveExpense() {
        if (!validateInputs()) return

        val amount = binding.etAmount.text.toString().toDouble()
        val category = binding.spinnerCategory.selectedItem.toString()
        val note = binding.etNote.text.toString()

        val expense = ExpenseModel(
            amount = amount,
            category = category,
            date = selectedDate,
            note = note,
            currency = sharedPrefManager.getCurrency()
        )

        expenseViewModel.addExpense(expense)
        Toast.makeText(this, "Expense added successfully", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun updateExpense() {
        if (!validateInputs()) return

        val amount = binding.etAmount.text.toString().toDouble()
        val category = binding.spinnerCategory.selectedItem.toString()
        val note = binding.etNote.text.toString()

        val expense = ExpenseModel(
            id = expenseId!!,
            amount = amount,
            category = category,
            date = selectedDate,
            note = note,
            currency = sharedPrefManager.getCurrency()
        )

        expenseViewModel.updateExpense(expense)
        Toast.makeText(this, "Expense updated successfully", Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun validateInputs(): Boolean {
        val amountStr = binding.etAmount.text.toString()

        val amountError = ValidationUtils.getAmountError(amountStr)
        if (amountError != null) {
            binding.etAmount.error = amountError
            binding.etAmount.requestFocus()
            return false
        }

        return true
    }
}