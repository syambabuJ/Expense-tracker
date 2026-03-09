package com.example.expensetracker.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.expensetracker.R
import com.example.expensetracker.databinding.ItemExpenseBinding
import com.example.expensetracker.models.ExpenseModel
import com.example.expensetracker.utils.Constants
import com.example.expensetracker.utils.DateHelper
import java.text.NumberFormat
import java.util.*

class ExpenseAdapter(
    private val onItemClick: (ExpenseModel) -> Unit,
    private val onItemDelete: (ExpenseModel) -> Unit
) : ListAdapter<ExpenseModel, ExpenseAdapter.ExpenseViewHolder>(ExpenseDiffCallback()) {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemExpenseBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ExpenseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        val expense = getItem(position)
        holder.bind(expense)
    }

    inner class ExpenseViewHolder(
        private val binding: ItemExpenseBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(expense: ExpenseModel) {
            binding.apply {
                tvCategory.text = expense.category
                tvAmount.text = currencyFormat.format(expense.amount)
                tvDate.text = DateHelper.formatDisplayDate(expense.date)

                if (expense.note.isNotBlank()) {
                    tvNote.text = expense.note
                    tvNote.visibility = android.view.View.VISIBLE
                } else {
                    tvNote.visibility = android.view.View.GONE
                }

                // Set category color
                val colorRes = Constants.CATEGORY_COLORS[expense.category] ?: R.color.other
                viewCategoryIndicator.setBackgroundResource(colorRes)

                root.setOnClickListener {
                    onItemClick(expense)
                }

                btnDelete.setOnClickListener {
                    onItemDelete(expense)
                }
            }
        }
    }

    class ExpenseDiffCallback : DiffUtil.ItemCallback<ExpenseModel>() {
        override fun areItemsTheSame(oldItem: ExpenseModel, newItem: ExpenseModel): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ExpenseModel, newItem: ExpenseModel): Boolean {
            return oldItem == newItem
        }
    }
}