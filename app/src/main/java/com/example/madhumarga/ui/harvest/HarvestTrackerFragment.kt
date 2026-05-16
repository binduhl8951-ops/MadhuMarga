package com.example.madhumarga.ui.harvest

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.madhumarga.data.model.Harvest
import com.example.madhumarga.data.repository.FirestoreRepository
import com.example.madhumarga.databinding.FragmentHarvestTrackerBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HarvestTrackerFragment : Fragment() {

    private var _binding: FragmentHarvestTrackerBinding? = null
    private val binding get() = _binding!!
    private val args: HarvestTrackerFragmentArgs by navArgs()
    private val repository = FirestoreRepository()
    private lateinit var adapter: HarvestAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHarvestTrackerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = HarvestAdapter()
        binding.harvestRecyclerView.adapter = adapter
        binding.harvestRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        loadHarvests()

        binding.saveHarvestButton.setOnClickListener {
            val qtyStr = binding.quantityInput.text?.toString()?.trim() ?: ""
            val qty = qtyStr.toDoubleOrNull()
            if (qty == null || qty <= 0.0) {
                Toast.makeText(requireContext(), "Enter a valid quantity (kg)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            binding.saveHarvestButton.isEnabled = false

            viewLifecycleOwner.lifecycleScope.launch {
                repository.addHarvest(args.hiveId, Harvest(date = today, quantityKg = qty))
                binding.quantityInput.text?.clear()
                binding.saveHarvestButton.isEnabled = true
                Toast.makeText(requireContext(), "Harvest logged!", Toast.LENGTH_SHORT).show()
                loadHarvests()
            }
        }
    }

    private fun loadHarvests() {
        viewLifecycleOwner.lifecycleScope.launch {
            val list = repository.getHarvests(args.hiveId)
            adapter.submitList(list)
            val total = list.sumOf { it.quantityKg }
            binding.totalHarvestText.text = "%.2f kg".format(total)
            binding.emptyHarvestsText.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
