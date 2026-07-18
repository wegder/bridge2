package com.candle.bridge.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.candle.bridge.data.entity.Entry
import com.candle.bridge.databinding.ItemEntryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EntryAdapter(
    private val onItemClick: (Entry) -> Unit,
    private val onItemDelete: (Entry) -> Unit
) : ListAdapter<Entry, EntryAdapter.ViewHolder>(DiffCallback) {

    private val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEntryBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemEntryBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(entry: Entry) {
            binding.tvTitle.text = entry.title ?: ""
            binding.tvContent.text = entry.content
            binding.tvDate.text = dateFormat.format(Date(entry.createdAt))

            // 标题为空时隐藏
            if (entry.title.isNullOrEmpty()) {
                binding.tvTitle.visibility = android.view.View.GONE
            } else {
                binding.tvTitle.visibility = android.view.View.VISIBLE
            }

            // 收信人标签
            if (!entry.recipient.isNullOrEmpty()) {
                binding.tvTag.visibility = android.view.View.VISIBLE
                binding.tvTag.text = "致: ${entry.recipient}"
            } else if (!entry.projectName.isNullOrEmpty()) {
                binding.tvTag.visibility = android.view.View.VISIBLE
                binding.tvTag.text = "项目: ${entry.projectName}"
            } else {
                binding.tvTag.visibility = android.view.View.GONE
            }

            binding.root.setOnClickListener {
                onItemClick(entry)
            }

            binding.root.setOnLongClickListener {
                onItemDelete(entry)
                true
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Entry>() {
        override fun areItemsTheSame(oldItem: Entry, newItem: Entry): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Entry, newItem: Entry): Boolean =
            oldItem == newItem
    }
}
