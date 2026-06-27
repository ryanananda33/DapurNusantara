package com.example.dapurnusantara.ui.category

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.dapurnusantara.R
import com.example.dapurnusantara.databinding.FragmentCategoryBinding
import com.example.dapurnusantara.ui.adapter.RegionAdapter

/**
 * Fragment displaying Indonesian regions in a clean Grid list.
 */
class CategoryFragment : Fragment() {

    private var _binding: FragmentCategoryBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CategoryViewModel by viewModels()
    private lateinit var regionAdapter: RegionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.regions.observe(viewLifecycleOwner) { regionList ->
            regionAdapter = RegionAdapter(regionList) { selectedRegion ->
                // Navigate to Daftar Resep Screen
                val bundle = bundleOf("regionName" to selectedRegion)
                findNavController().navigate(R.id.action_category_to_recipe_list, bundle)
            }
            binding.rvCategoriesGrid.apply {
                layoutManager = GridLayoutManager(context, 2)
                adapter = regionAdapter
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
