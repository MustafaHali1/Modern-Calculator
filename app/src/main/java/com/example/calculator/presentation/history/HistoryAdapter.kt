package com.example.calculator.presentation.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.calculator.databinding.ItemHistoryBinding
import com.example.calculator.domain.model.CalculationRecord

class HistoryAdapter : ListAdapter<CalculationRecord, HistoryAdapter.ViewHolder>(DiffCallback) {

    class ViewHolder(private val binding: ItemHistoryBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(record: CalculationRecord) {
            binding.tvHistoryExpression.text = record.expression
            binding.tvHistoryResult.text = "= ${record.result}"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    object DiffCallback : DiffUtil.ItemCallback<CalculationRecord>() {
        override fun areItemsTheSame(oldItem: CalculationRecord, newItem: CalculationRecord) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: CalculationRecord, newItem: CalculationRecord) = oldItem == newItem
    }
}