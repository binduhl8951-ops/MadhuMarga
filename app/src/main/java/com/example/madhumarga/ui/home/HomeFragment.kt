package com.example.madhumarga.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.madhumarga.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HiveViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = HiveAdapter(
            onInspect = { hive ->
                val action = HomeFragmentDirections.actionHomeToInspection(hive.id, hive.name)
                findNavController().navigate(action)
            },
            onHarvest = { hive ->
                val action = HomeFragmentDirections.actionHomeToHarvest(hive.id, hive.name)
                findNavController().navigate(action)
            }
        )

        binding.hiveRecyclerView.adapter = adapter
        binding.hiveRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewModel.hives.observe(viewLifecycleOwner) { hives ->
            adapter.submitList(hives)
            binding.emptyText.visibility = if (hives.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.lowActivityHiveName.observe(viewLifecycleOwner) { hiveName ->
            if (hiveName != null) {
                binding.alertBanner.visibility = View.VISIBLE
                binding.alertText.text = "Low activity detected in: $hiveName — check immediately!"
            } else {
                binding.alertBanner.visibility = View.GONE
            }
        }

        binding.addHiveFab.setOnClickListener {
            findNavController().navigate(HomeFragmentDirections.actionHomeToAddHive())  // SafeArgs: action_home_to_add_hive
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadHives()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
