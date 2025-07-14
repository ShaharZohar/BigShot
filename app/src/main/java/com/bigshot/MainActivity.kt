package com.bigshot

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.setupWithNavController
import com.bigshot.databinding.ActivityMainBinding
import com.bigshot.util.LocaleHelper
import com.bigshot.viewmodel.AuthViewModel
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var authViewModel: AuthViewModel
    private lateinit var appBarConfiguration: AppBarConfiguration

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge UI (alternative to enableEdgeToEdge for Activity 1.7.2)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        // Set up toolbar
        setSupportActionBar(binding.toolbar)
        
        // Set up insets
        ViewCompat.setOnApplyWindowInsetsListener(binding.mainContainer) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        // Set up navigation
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController
        
        // Set up AppBarConfiguration with top-level destinations
        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.homeFragment,
                R.id.searchFragment,
                R.id.addEditPropertyFragment,
                R.id.myPropertiesFragment,
                R.id.profileFragment
            )
        )
        
        // Connect toolbar with navigation controller
        binding.toolbar.setupWithNavController(navController, appBarConfiguration)
        
        // Set up bottom navigation
        val bottomNavView: BottomNavigationView = binding.bottomNav
        bottomNavView.setupWithNavController(navController)
        
        // Initialize ViewModel
        authViewModel = ViewModelProvider(this)[AuthViewModel::class.java]
        
        // Hide bottom navigation on login/register screens
        navController.addOnDestinationChangedListener { _, destination, _ ->
            val hideNavDestinations = listOf(
                R.id.loginFragment,
                R.id.registerFragment
            )
            binding.bottomNav.isVisible = destination.id !in hideNavDestinations
        }
        
        // Update menu items based on user role
        authViewModel.userProfile.observe(this) { user ->
            val menu = binding.bottomNav.menu
            val addPropertyItem = menu.findItem(R.id.addEditPropertyFragment)
            val myPropertiesItem = menu.findItem(R.id.myPropertiesFragment)
            
            // Only show agent-specific menu items if the user is an agent
            if (user != null && user.isAgent) {
                addPropertyItem.isVisible = true
                myPropertiesItem.isVisible = true
            } else {
                addPropertyItem.isVisible = false
                myPropertiesItem.isVisible = false
            }
        }
    }
    
    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.top_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.language_english -> {
                changeLanguage("en")
                true
            }
            R.id.language_hebrew -> {
                changeLanguage("iw")
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    /**
     * Change the app language and restart the activity
     */
    private fun changeLanguage(languageCode: String) {
        LocaleHelper.setLocale(this, languageCode)
        recreate() // Restart the activity to apply language change
    }
    
    // Apply saved language on activity creation
    override fun attachBaseContext(newBase: Context) {
        val language = LocaleHelper.getLanguage(newBase)
        super.attachBaseContext(LocaleHelper.setLocale(newBase, language))
    }
    
    // Handle navigation via back button
    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}