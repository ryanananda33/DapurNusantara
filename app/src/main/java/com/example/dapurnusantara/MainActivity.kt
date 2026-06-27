package com.example.dapurnusantara

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.dapurnusantara.databinding.ActivityMainBinding

/**
 * Main Activity of the Dapur Nusantara app.
 * Configures Navigation Component and BottomNavigationView visibility.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Inflate layout using ViewBinding
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Navigation Controller
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        // Bind Bottom Navigation to NavController
        binding.bottomNav.setupWithNavController(navController)

        // Set visibility rules for bottom navigation depending on the current screen
        navController.addOnDestinationChangedListener { _, destination, _ ->
            when (destination.id) {
                R.id.homeFragment,
                R.id.categoryFragment,
                R.id.favoriteFragment,
                R.id.profileFragment -> {
                    // Show bottom nav on main dashboard tabs
                    binding.bottomNav.visibility = View.VISIBLE
                }
                else -> {
                    // Hide bottom nav on splash, login, detail, onboarding, etc.
                    binding.bottomNav.visibility = View.GONE
                }
            }
        }
    }
}
