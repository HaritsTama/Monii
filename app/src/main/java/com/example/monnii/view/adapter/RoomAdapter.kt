package com.example.monnii.view.adapter

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.monnii.databinding.ItemRoomBinding
import com.example.monnii.modeldata.Room

class RoomAdapter(
    private val onRoomClick: (Room) -> Unit
) : ListAdapter<Room, RoomAdapter.RoomViewHolder>(RoomDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val binding = ItemRoomBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RoomViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class RoomViewHolder(
        private val binding: ItemRoomBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(room: Room) {
            binding.apply {
                tvRoomName.text = room.name
                tvRoomCode.text = "Kode: ${room.code}"
                tvRoomCreator.text = "Dibuat oleh: ${room.creatorName}"
                
                // Set random color for room icon
                val colors = listOf(
                    Color.parseColor("#F44336"), Color.parseColor("#E91E63"),
                    Color.parseColor("#9C27B0"), Color.parseColor("#3F51B5"),
                    Color.parseColor("#2196F3"), Color.parseColor("#4CAF50")
                )
                val colorIndex = room.code.hashCode().let { Math.abs(it) % colors.size }
                
                val drawable = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(colors[colorIndex])
                }
                viewRoomColor.background = drawable
                
                root.setOnClickListener { onRoomClick(room) }
            }
        }
    }

    class RoomDiffCallback : DiffUtil.ItemCallback<Room>() {
        override fun areItemsTheSame(oldItem: Room, newItem: Room): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Room, newItem: Room): Boolean {
            return oldItem == newItem
        }
    }
}
