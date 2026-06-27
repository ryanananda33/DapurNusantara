package com.example.dapurnusantara.ui.recipe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.dapurnusantara.R
import com.example.dapurnusantara.databinding.FragmentRecipeListBinding
import com.example.dapurnusantara.ui.adapter.RecipeAdapter

/**
 * Fragment that displays a list of recipes filtered by a selected geographical region.
 */
class RecipeListFragment : Fragment() {

    private var _binding: FragmentRecipeListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: RecipeListViewModel by viewModels()
    private lateinit var recipeAdapter: RecipeAdapter
    private var regionName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            regionName = it.getString("regionName") ?: ""
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipeListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvTitle.text = "Masakan $regionName"
        binding.tvDesc.text = "Daftar resep khas daerah $regionName terpopuler"

        setupRecyclerView()
        observeViewModel()

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // Fetch recipes
        viewModel.loadRecipesByRegion(regionName)
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeAdapter(
            meals = emptyList(),
            favoriteIds = emptySet(),
            onItemClick = { meal ->
                val bundle = bundleOf("recipeId" to meal.idMeal)
                findNavController().navigate(R.id.action_recipe_list_to_detail, bundle)
            },
            onFavClick = { meal, isFav ->
                viewModel.toggleFavorite(meal, isFav)
            }
        )

        binding.rvRecipes.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = recipeAdapter
        }
    }

    private fun observeViewModel() {
        // Loading state
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.rvRecipes.visibility = if (loading) View.GONE else View.VISIBLE
        }

        // Recipes list
        viewModel.recipes.observe(viewLifecycleOwner) { list ->
            recipeAdapter.submitList(list)
        }

        // Favorites state observer
        viewModel.favoriteIds.observe(viewLifecycleOwner) { favIds ->
            val currentList = viewModel.recipes.value ?: emptyList()
            recipeAdapter = RecipeAdapter(
                meals = currentList,
                favoriteIds = favIds,
                onItemClick = { meal ->
                    val bundle = bundleOf("recipeId" to meal.idMeal)
                    findNavController().navigate(R.id.action_recipe_list_to_detail, bundle)
                },
                onFavClick = { meal, isFav ->
                    viewModel.toggleFavorite(meal, isFav)
                }
            )
            binding.rvRecipes.adapter = recipeAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
