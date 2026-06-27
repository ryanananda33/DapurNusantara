package com.example.dapurnusantara.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.dapurnusantara.R
import com.example.dapurnusantara.databinding.FragmentHomeBinding
import com.example.dapurnusantara.ui.adapter.RecipeAdapter
import com.example.dapurnusantara.ui.adapter.RegionAdapter
import com.example.dapurnusantara.util.loadRecipeImage

/**
 * Home Dashboard screen displaying welcome greeting, horizontal categories,
 * banner and a popular/latest recipe list.
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var recipeAdapter: RecipeAdapter
    private lateinit var regionAdapter: RegionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerViews()
        setupSearch()
        observeViewModel()

        // Fetch data
        viewModel.loadDashboardData()
    }

    private fun setupRecyclerViews() {
        // 1. Horizontal Region list setup
        val regions = listOf("Sumatera", "Jawa", "Kalimantan", "Sulawesi", "Bali & Nusa Tenggara", "Maluku & Papua")
        regionAdapter = RegionAdapter(regions) { selectedRegion ->
            // Navigate to recipe list passing region name as bundle
            val bundle = bundleOf("regionName" to selectedRegion)
            findNavController().navigate(R.id.action_home_to_recipe_list, bundle)
        }
        
        binding.rvRegions.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = regionAdapter
        }

        // 2. Popular Recipes list setup
        recipeAdapter = RecipeAdapter(
            meals = emptyList(),
            favoriteIds = emptySet(),
            onItemClick = { meal ->
                // Navigate to details screen
                val bundle = bundleOf("recipeId" to meal.idMeal)
                findNavController().navigate(R.id.action_home_to_detail, bundle)
            },
            onFavClick = { meal, isFav ->
                viewModel.toggleFavorite(meal, isFav)
            }
        )

        binding.rvPopularRecipes.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = recipeAdapter
        }

        // See all categories click
        binding.tvSeeAllCategories.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_category)
        }
    }

    private fun setupSearch() {
        binding.etSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val query = binding.etSearch.text.toString().trim()
                viewModel.searchRecipes(query)
                return@setOnEditorActionListener true
            }
            false
        }
    }

    private fun observeViewModel() {
        // User Profiles observer
        viewModel.userProfile.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                binding.tvWelcome.text = "Halo, ${profile.nama ?: "User"}!"
                if (!profile.foto_url.isNullOrBlank()) {
                    Glide.with(this)
                        .load(profile.foto_url)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(binding.ivProfilePic)
                }
            } else {
                binding.tvWelcome.text = "Halo, Kulineria!"
            }
        }

        // Recipes list observer
        viewModel.meals.observe(viewLifecycleOwner) { mealList ->
            recipeAdapter.submitList(mealList)
            
            // Set static banner info based on the first item
            if (mealList.isNotEmpty()) {
                val firstMeal = mealList.first()
                binding.tvBannerTitle.text = firstMeal.strMeal
                binding.ivBannerImage.loadRecipeImage(firstMeal.strMealThumb)
                
                binding.cardBanner.setOnClickListener {
                    val bundle = bundleOf("recipeId" to firstMeal.idMeal)
                    findNavController().navigate(R.id.action_home_to_detail, bundle)
                }
            }
        }

        // Favorites observer
        viewModel.favoriteIds.observe(viewLifecycleOwner) { favIds ->
            // Re-instantiate or submit with updated favorites set
            val currentMeals = viewModel.meals.value ?: emptyList()
            recipeAdapter = RecipeAdapter(
                meals = currentMeals,
                favoriteIds = favIds,
                onItemClick = { meal ->
                    val bundle = bundleOf("recipeId" to meal.idMeal)
                    findNavController().navigate(R.id.action_home_to_detail, bundle)
                },
                onFavClick = { meal, isFav ->
                    viewModel.toggleFavorite(meal, isFav)
                }
            )
            binding.rvPopularRecipes.adapter = recipeAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
