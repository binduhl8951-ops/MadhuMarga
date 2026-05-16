package com.example.madhumarga.ui.inspection

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.madhumarga.data.model.Inspection
import com.example.madhumarga.databinding.ItemInspectionBinding

class InspectionAdapter : ListAdapter<Inspection, InspectionAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemInspectionBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Inspection) {
            binding.inspectionDate.text = item.date
            binding.queenSeenText.text = "Queen seen: ${if (item.queenSeen) "Yes" else "No"}"
            binding.pestsSeenText.text = "Pests seen: ${if (item.pestsSeen) "Yes" else "No"}"
            binding.activityLevelText.text = "Activity: ${item.activityLevel}"
            binding.honeyFlowText.text = "Honey flow: ${if (item.honeyFlow) "Yes" else "No"}"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemInspectionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<Inspection>() {
        override fun areItemsTheSame(old: Inspection, new: Inspection) = old.id == new.id
        override fun areContentsTheSame(old: Inspection, new: Inspection) = old == new
    }
}
