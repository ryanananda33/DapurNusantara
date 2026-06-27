package com.example.dapurnusantara.ui.splash

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.dapurnusantara.R
import com.example.dapurnusantara.databinding.FragmentSplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Splash Screen Fragment that displays the logo and delays transitions
 * to check user session status.
 */
class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: SplashViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Observe session status
        viewModel.isUserLoggedIn.observe(viewLifecycleOwner) { loggedIn ->
            lifecycleScope.launch {
                // Wait 2 seconds to show beautiful branding
                delay(2000)
                if (loggedIn) {
                    findNavController().navigate(R.id.action_splash_to_home)
                } else {
                    findNavController().navigate(R.id.action_splash_to_onboarding)
                }
            }
        }

        // Trigger session verification
        viewModel.checkUserSession()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
