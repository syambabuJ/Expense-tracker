package com.example.expensetracker.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.expensetracker.R
import com.example.expensetracker.databinding.ItemBudgetBinding
import com.example.expensetracker.models.BudgetProgress
import com.example.expensetracker.utils.BudgetCalculator
import com.example.expensetracker.utils.Constants
import com.example.expensetracker.utils.DateHelper
import java.text.NumberFormat
import java.util.*

class BudgetAdapter(
    private var budgetProgressList: List<BudgetProgress>,
    private val onItemClick: (BudgetProgress) -> Unit,
    private val onEditClick: (BudgetProgress) -> Unit
) : RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder>() {

    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale.US)

    fun updateList(newList: List<BudgetProgress>) {
        budgetProgressList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BudgetViewHolder {
        val binding = ItemBudgetBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BudgetViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BudgetViewHolder, position: Int) {
        holder.bind(budgetProgressList[position])
    }

    override fun getItemCount() = budgetProgressList.size

    inner class BudgetViewHolder(
        private val binding: ItemBudgetBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(progress: BudgetProgress) {
            val budget = progress.budget

            binding.apply {
                tvCategory.text = budget.category
                tvSpent.text = currencyFormat.format(progress.spent)
                tvLimit.text = "of ${currencyFormat.format(budget.monthlyLimit)}"

                val percentage = progress.percentageUsed.toInt()
                tvPercentage.text = "$percentage%"
                progressBar.progress = percentage.coerceIn(0, 100)

                val remainingText = if (progress.remaining >= 0) {
                    "${currencyFormat.format(progress.remaining)} left"
                } else {
                    "${currencyFormat.format(-progress.remaining)} over"
                }
                tvRemaining.text = remainingText

                // Set color based on status
                val statusColor = BudgetCalculator.getBudgetStatusColor(progress.status)
                progressBar.progressTintList = android.content.res.ColorStateList.valueOf(
                    root.context.getColor(statusColor)
                )

                tvStatus.text = BudgetCalculator.getBudgetStatusText(progress.status)
                tvStatus.setTextColor(root.context.getColor(statusColor))

                root.setOnClickListener {
                    onItemClick(progress)
                }

                btnEdit.setOnClickListener {
                    onEditClick(progress)
                }
            }
        }
    }
}