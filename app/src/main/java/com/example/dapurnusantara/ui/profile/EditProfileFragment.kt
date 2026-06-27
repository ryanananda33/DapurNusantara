package com.example.dapurnusantara.ui.profile

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.dapurnusantara.databinding.FragmentEditProfileBinding

/**
 * Fragment that displays forms to edit name, saving changes to Supabase profiles.
 * Updated to support selecting PNG/JPG images from the local gallery.
 */
class EditProfileFragment : Fragment() {

    private var _binding: FragmentEditProfileBinding? = null
    private val binding get() = _binding!!

    private val viewModel: EditProfileViewModel by viewModels()

    // Variabel untuk menyimpan jalur file foto (PNG/JPG) yang dipilih dari galeri lokal
    private var selectedImageUri: Uri? = null

    // Registrasi fitur pembuka galeri sistem Android (Pick Image)
    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            selectedImageUri = uri

            // Tampilkan foto lokal yang baru dipilih secara instan memakai Glide ke ID XML Anda (iv_edit_avatar)
            Glide.with(this)
                .load(uri)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.ivEditAvatar)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEditProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeViewModel()

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // Aksi ketika kontainer foto (ID: layout_avatar) diklik untuk ganti gambar (Mendukung PNG & JPG)
        binding.layoutAvatar.setOnClickListener {
            pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }

        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()

            if (name.isEmpty()) {
                Toast.makeText(context, "Nama wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // TODO: Sesuaikan fungsi di ViewModel Anda untuk menerima uri (selectedImageUri)
            // agar bisa diupload ke Storage Supabase Anda, bukan sekadar String teks URL lagi.
            // Saat ini saya kirim Uri-nya dalam bentuk String untuk menghindari error tipe data.
            viewModel.updateProfile(name, selectedImageUri?.toString() ?: "")
        }

        // Fetch current details
        viewModel.loadProfile()
    }

    private fun observeViewModel() {
        // Load existing profile values dari database database database database Supabase database
        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            if (profile != null) {
                binding.etName.setText(profile.nama ?: "")

                // Jika user belum memilih foto baru di HP, tampilkan foto lama yang ada dari internet (Supabase)
                // ke ID XML Anda (iv_edit_avatar)
                if (selectedImageUri == null && !profile.foto_url.isNullOrBlank()) {
                    Glide.with(this)
                        .load(profile.foto_url)
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(binding.ivEditAvatar)
                }
            }
        }

        // Loading indicator
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            // Pastikan Anda memiliki ProgressBar di XML atau baris ini bisa Anda hapus/komentari
            // binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.btnSave.isEnabled = !loading
        }

        // Update result
        viewModel.updateResult.observe(viewLifecycleOwner) { result ->
            if (result == null) return@observe

            if (result.isSuccess) {
                Toast.makeText(context, "Profil Berhasil Diubah!", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Gagal mengubah profil. Coba lagi."
                Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
            }
            viewModel.resetUpdateResult()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}