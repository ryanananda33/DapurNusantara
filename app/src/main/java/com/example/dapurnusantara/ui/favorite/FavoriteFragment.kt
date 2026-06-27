package com.example.dapurnusantara.ui.favorite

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
import com.example.dapurnusantara.databinding.FragmentFavoriteBinding
import com.example.dapurnusantara.ui.adapter.FavoriteAdapter

/**
 * Fragment that displays a vertical list of saved recipes retrieved from Supabase.
 */
class FavoriteFragment : Fragment() {

    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoriteViewModel by viewModels()
    private lateinit var favoriteAdapter: FavoriteAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
    }

    override fun onResume() {
        super.onResume()
        // Reload list on resume to capture changes made in Detail Screen
        viewModel.loadFavorites()
    }

    private fun setupRecyclerView() {
        favoriteAdapter = FavoriteAdapter(
            favorites = emptyList(),
            onItemClick = { favorite ->
                // Navigate to details passing recipeId
                val bundle = bundleOf("recipeId" to favorite.recipe_id)
                findNavController().navigate(R.id.action_favorite_to_detail, bundle)
            },
            onDeleteClick = { favorite ->
                viewModel.removeFavorite(favorite.recipe_id)
            }
        )

        binding.rvFavorites.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = favoriteAdapter
        }
    }

    private fun observeViewModel() {
        // Loading state
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            if (loading) {
                binding.rvFavorites.visibility = View.GONE
                binding.layoutEmpty.visibility = View.GONE
            } else {
                binding.rvFavorites.visibility = View.VISIBLE
            }
        }

        // Favorites list observer
        viewModel.favorites.observe(viewLifecycleOwner) { list ->
            favoriteAdapter.submitList(list)
            
            // Toggle empty state layout visibility
            if (list.isEmpty() && viewModel.isLoading.value == false) {
                binding.layoutEmpty.visibility = View.VISIBLE
                binding.rvFavorites.visibility = View.GONE
            } else {
                binding.layoutEmpty.visibility = View.GONE
                binding.rvFavorites.visibility = View.VISIBLE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
