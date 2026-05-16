package com.example.madhumarga.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.madhumarga.data.model.Hive
import com.example.madhumarga.databinding.ItemHiveBinding

class HiveAdapter(
    private val onInspect: (Hive) -> Unit,
    private val onHarvest: (Hive) -> Unit
) : ListAdapter<Hive, HiveAdapter.HiveViewHolder>(DiffCallback()) {

    inner class HiveViewHolder(private val binding: ItemHiveBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(hive: Hive) {
            binding.hiveName.text = hive.name
            binding.hiveLocation.text = if (hive.location.isNotBlank()) "📍 ${hive.location}" else "No location set"
            binding.inspectButton.setOnClickListener { onInspect(hive) }
            binding.harvestButton.setOnClickListener { onHarvest(hive) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HiveViewHolder {
        val binding = ItemHiveBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return HiveViewHolder(binding)
    }

    override fun onBindViewHolder(holder: HiveViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class DiffCallback : DiffUtil.ItemCallback<Hive>() {
        override fun areItemsTheSame(oldItem: Hive, newItem: Hive) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Hive, newItem: Hive) = oldItem == newItem
    }
}
