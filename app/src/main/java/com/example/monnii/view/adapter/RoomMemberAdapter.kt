package com.example.monnii.view.adapter

import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.monnii.databinding.ItemRoomMemberBinding
import com.example.monnii.modeldata.RoomMember
import com.example.monnii.view.util.CurrencyUtils

class RoomMemberAdapter : ListAdapter<Pair<RoomMember, Long>, RoomMemberAdapter.MemberViewHolder>(MemberDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val binding = ItemRoomMemberBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MemberViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        val (member, total) = getItem(position)
        holder.bind(member, total)
    }

    inner class MemberViewHolder(
        private val binding: ItemRoomMemberBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(member: RoomMember, total: Long) {
            binding.apply {
                tvMemberName.text = member.userName
                tvMemberTotal.text = CurrencyUtils.formatRupiahSimple(total)
                
                // Set member color
                val drawable = GradientDrawable().apply {
                    cornerRadius = 4f
                    setColor(member.color)
                }
                viewMemberColor.background = drawable
            }
        }
    }

    class MemberDiffCallback : DiffUtil.ItemCallback<Pair<RoomMember, Long>>() {
        override fun areItemsTheSame(oldItem: Pair<RoomMember, Long>, newItem: Pair<RoomMember, Long>): Boolean {
            return oldItem.first.id == newItem.first.id
        }

        override fun areContentsTheSame(oldItem: Pair<RoomMember, Long>, newItem: Pair<RoomMember, Long>): Boolean {
            return oldItem == newItem
        }
    }
}
