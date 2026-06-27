package com.example.dapurnusantara.ui.recipe

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.dapurnusantara.R
import com.example.dapurnusantara.databinding.FragmentDetailBinding
import com.example.dapurnusantara.util.loadRecipeImage

/**
 * Detail screen displaying recipe information, ingredients list, step instructions,
 * and handles favoriting.
 */
class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels()
    private var recipeId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            recipeId = it.getString("recipeId") ?: ""
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeViewModel()

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.btnFavorite.setOnClickListener {
            viewModel.toggleFavorite()
        }

        binding.btnToggleFav.setOnClickListener {
            viewModel.toggleFavorite()
        }

        // Fetch details
        viewModel.loadRecipeDetails(recipeId)
    }

    private fun observeViewModel() {
        // Loading state
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.scrollView.visibility = if (loading) View.GONE else View.VISIBLE
        }

        // Recipe data observer
        viewModel.recipe.observe(viewLifecycleOwner) { meal ->
            if (meal != null) {
                binding.tvRecipeName.text = meal.strMeal
                binding.tvRecipeOrigin.text = "Asal: ${meal.strArea ?: "Nusantara"}"
                binding.tvRecipeCategory.text = meal.strCategory ?: "Makanan"
                binding.tvRecipeArea.text = meal.strArea ?: "Nusantara"
                binding.tvRecipeInstructions.text = meal.strInstructions

                // Load image
                binding.ivRecipeImage.loadRecipeImage(meal.strMealThumb)
            }
        }

        // Bulleted Ingredients list
        viewModel.ingredientsText.observe(viewLifecycleOwner) { text ->
            binding.tvRecipeIngredients.text = text
        }

        // Favorites state observer
        viewModel.isFavorite.observe(viewLifecycleOwner) { isFav ->
            // Update quick toggle button
            binding.btnToggleFav.setImageResource(
                if (isFav) R.drawable.ic_favorite else R.drawable.ic_favorite
            )
            binding.btnToggleFav.alpha = if (isFav) 1.0f else 0.4f

            // Update main footer button text
            binding.btnFavorite.text = if (isFav) "Hapus dari Favorit" else "Favoritkan Resep"
            
            // Toast helper
            val stateMsg = if (isFav) "Ditambahkan ke Favorit" else "Dihapus dari Favorit"
            Toast.makeText(context, stateMsg, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
