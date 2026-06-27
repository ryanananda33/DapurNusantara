package com.example.dapurnusantara.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.dapurnusantara.R
import com.example.dapurnusantara.databinding.FragmentProfileBinding

/**
 * Profile Screen displaying user information, stats, navigation to Edit Profile/About,
 * and handles Logout.
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeViewModel()

        binding.optionEditProfile.setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_edit_profile)
        }

        binding.optionAbout.setOnClickListener {
            findNavController().navigate(R.id.action_profile_to_about)
        }

        binding.btnLogout.setOnClickListener {
            viewModel.logout()
        }
    }

    override fun onResume() {
        super.onResume()
        // Reload profile data on resume to reflect edits made in Edit Profile Screen
        viewModel.loadProfileData()
    }

    private fun observeViewModel() {
        // User profile info observer
        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                binding.tvUserName.text = profile.nama ?: "Nama Pengguna"
                binding.tvUserEmail.text = profile.email ?: "email@pengguna.com"

                if (!profile.foto_url.isNullOrBlank()) {
                    Glide.with(this)
                        .load(profile.foto_url)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(binding.ivAvatar)
                } else {
                    binding.ivAvatar.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            }
        }

        // Favorites count observer
        viewModel.favoriteCount.observe(viewLifecycleOwner) { count ->
            binding.tvFavCount.text = count.toString()
        }

        // Logout result observer
        viewModel.logoutResult.observe(viewLifecycleOwner) { result ->
            if (result == null) return@observe

            if (result.isSuccess) {
                Toast.makeText(context, "Logout Berhasil", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_profile_to_login)
            } else {
                Toast.makeText(context, "Logout Gagal. Coba lagi.", Toast.LENGTH_SHORT).show()
            }
            viewModel.resetLogoutResult()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
