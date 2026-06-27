package com.example.dapurnusantara.ui.auth

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.dapurnusantara.R
import com.example.dapurnusantara.databinding.FragmentLoginBinding

/**
 * Fragment that handles user sign in/login using Supabase Auth.
 */
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    private val viewModel: AuthViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe login actions
        viewModel.loginResult.observe(viewLifecycleOwner) { result ->
            if (result == null) return@observe
            
            if (result.isSuccess) {
                Toast.makeText(context, "Login Berhasil!", Toast.LENGTH_SHORT).show()
                findNavController().navigate(R.id.action_login_to_home)
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Login Gagal. Coba lagi."
                Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
            }
            viewModel.resetResults()
        }

        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(context, "Email dan Password wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.login(email, password)
        }


        binding.tvToRegister.setOnClickListener {
            // Navigate to register screen
            findNavController().navigate(R.id.action_login_to_register)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
