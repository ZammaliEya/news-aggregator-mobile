package com.example.newsaggregatormobile.ui.auth

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.newsaggregatormobile.R
import com.google.android.material.bottomnavigation.BottomNavigationView

class AuthActivity : AppCompatActivity() {
    private lateinit var bottomNavigation: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_auth)

        bottomNavigation = findViewById(R.id.bottomNavigation)

        setupNavigation()
    }

    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.authNavHost) as NavHostFragment
        val navController = navHostFragment.navController

        // Connecter les éléments du menu aux destinations
        bottomNavigation.setupWithNavController(navController)

        // Afficher le menu uniquement sur les écrans principaux
        navController.addOnDestinationChangedListener { _, destination, _ ->
            bottomNavigation.visibility =
                if (destination.id == R.id.homeFragment ||
                    destination.id == R.id.savedFragment ||
                    destination.id == R.id.offlineFragment ||
                    destination.id == R.id.profileFragment
                ) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
        }
    }
}