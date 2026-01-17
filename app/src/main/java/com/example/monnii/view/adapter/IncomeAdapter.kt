package com.example.monnii.view.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.monnii.databinding.ItemIncomeBinding
import com.example.monnii.modeldata.Frequency
import com.example.monnii.modeldata.Income
import com.example.monnii.view.util.CurrencyUtils

class IncomeAdapter(
    private val onDeleteClick: (Income) -> Unit
) : ListAdapter<Income, IncomeAdapter.IncomeViewHolder>(IncomeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IncomeViewHolder {
        val binding = ItemIncomeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return IncomeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: IncomeViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class IncomeViewHolder(
        private val binding: ItemIncomeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(income: Income) {
            binding.apply {
                tvIncomeName.text = income.name
                tvIncomeFrequency.text = income.getFrequencyDisplayText()
                tvIncomeAmount.text = CurrencyUtils.formatRupiahSimple(income.amount)
                
                // Set color based on frequency
                val frequency = Frequency.valueOf(income.frequency)
                tvIncomeAmount.setTextColor(frequency.color)
                
                // Set frequency badge background color
                val frequencyBackground = GradientDrawable().apply {
                    setColor(frequency.color)
                    cornerRadius = 16f
                    alpha = 40 // Make it semi-transparent
                }
                tvIncomeFrequency.background = frequencyBackground
                tvIncomeFrequency.setTextColor(frequency.color)
                tvIncomeFrequency.setPadding(16, 4, 16, 4)
                
                val monthlyAmount = income.getMonthlyAmount()
                if (monthlyAmount != income.amount) {
                    tvMonthlyAmount.text = "≈ ${CurrencyUtils.formatRupiahSimple(monthlyAmount)}/bulan"
                } else {
                    tvMonthlyAmount.text = ""
                }
                
                btnDelete.setOnClickListener { onDeleteClick(income) }
            }
        }
    }

    class IncomeDiffCallback : DiffUtil.ItemCallback<Income>() {
        override fun areItemsTheSame(oldItem: Income, newItem: Income) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Income, newItem: Income) = oldItem == newItem
    }
}
