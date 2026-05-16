package com.example.madhumarga.ui.inspection

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.madhumarga.data.model.Inspection
import com.example.madhumarga.data.repository.FirestoreRepository
import com.example.madhumarga.databinding.FragmentInspectionLogBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class InspectionLogFragment : Fragment() {

    private var _binding: FragmentInspectionLogBinding? = null
    private val binding get() = _binding!!
    private val args: InspectionLogFragmentArgs by navArgs()
    private val repository = FirestoreRepository()
    private lateinit var adapter: InspectionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentInspectionLogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        binding.dateText.text = "Date: $today"

        adapter = InspectionAdapter()
        binding.inspectionRecyclerView.adapter = adapter
        binding.inspectionRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        loadInspections()

        binding.saveInspectionButton.setOnClickListener {
            val queenSeen = binding.queenYes.isChecked
            val pestsSeen = binding.pestsYes.isChecked
            val activityLevel = when {
                binding.activityLow.isChecked -> "Low"
                binding.activityHigh.isChecked -> "High"
                else -> "Medium"
            }
            val honeyFlow = binding.honeyYes.isChecked

            binding.saveInspectionButton.isEnabled = false
            viewLifecycleOwner.lifecycleScope.launch {
                repository.addInspection(
                    args.hiveId,
                    Inspection(
                        date = today,
                        queenSeen = queenSeen,
                        pestsSeen = pestsSeen,
                        activityLevel = activityLevel,
                        honeyFlow = honeyFlow
                    )
                )
                Toast.makeText(requireContext(), "Inspection saved!", Toast.LENGTH_SHORT).show()
                binding.saveInspectionButton.isEnabled = true
                resetForm()
                loadInspections()
            }
        }
    }

    private fun loadInspections() {
        viewLifecycleOwner.lifecycleScope.launch {
            val list = repository.getInspections(args.hiveId)
            adapter.submitList(list)
            binding.emptyInspectionsText.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun resetForm() {
        binding.queenNo.isChecked = true
        binding.pestsNo.isChecked = true
        binding.activityMedium.isChecked = true
        binding.honeyNo.isChecked = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
