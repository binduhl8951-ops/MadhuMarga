package com.example.madhumarga.ui.harvest

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.madhumarga.data.model.Harvest
import com.example.madhumarga.databinding.ItemHarvestBinding

class HarvestAdapter : ListAdapter<Harvest, HarvestAdapter.ViewHolder>(DiffCallback()) {

    inner class ViewHolder(private val binding: ItemHarvestBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Harvest) {
            binding.harvestDate.text = item.date
            binding.harvestQuantity.text = "%.2f kg".format(item.quantityKg)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHarvestBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    class DiffCallback : DiffUtil.ItemCallback<Harvest>() {
        override fun areItemsTheSame(old: Harvest, new: Harvest) = old.id == new.id
        override fun areContentsTheSame(old: Harvest, new: Harvest) = old == new
    }
}
