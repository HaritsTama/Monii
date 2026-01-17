package com.example.monnii.view.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.monnii.databinding.ItemRoomExpenseBinding
import com.example.monnii.modeldata.RoomExpense
import com.example.monnii.modeldata.RoomMember
import com.example.monnii.view.util.CurrencyUtils

class RoomExpenseAdapter(
    private val getMemberColor: (String) -> Int,
    private val getMemberName: (String) -> String,
    private val onDeleteClick: ((RoomExpense) -> Unit)? = null
) : ListAdapter<RoomExpense, RoomExpenseAdapter.ExpenseViewHolder>(ExpenseDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExpenseViewHolder {
        val binding = ItemRoomExpenseBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ExpenseViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExpenseViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ExpenseViewHolder(
        private val binding: ItemRoomExpenseBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(expense: RoomExpense) {
            binding.apply {
                tvExpenseName.text = expense.name
                
                // Get userName from expense or fallback to getMemberName
                val displayName = if (expense.userName.isNotEmpty()) {
                    expense.userName
                } else {
                    getMemberName(expense.userId)
                }
                tvExpenseUser.text = "oleh $displayName"
                
                tvExpenseAmount.text = CurrencyUtils.formatRupiahSimple(expense.amount)
                
                // Set user color
                val color = getMemberColor(expense.userId)
                val drawable = GradientDrawable().apply {
                    cornerRadius = 4f
                    setColor(color)
                }
                viewUserColor.background = drawable
                
                // Optional delete on long press
                onDeleteClick?.let { callback ->
                    root.setOnLongClickListener {
                        callback(expense)
                        true
                    }
                }
            }
        }
    }

    class ExpenseDiffCallback : DiffUtil.ItemCallback<RoomExpense>() {
        override fun areItemsTheSame(oldItem: RoomExpense, newItem: RoomExpense): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: RoomExpense, newItem: RoomExpense): Boolean {
            return oldItem == newItem
        }
    }
}
