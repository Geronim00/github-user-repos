package com.example.githubuserrepos

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import com.example.githubuserrepos.data.repository.AppRepository
import com.example.githubuserrepos.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController

    @Inject
    lateinit var appRepository: AppRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        navController = navHostFragment.navController

        checkAuthentication()
    }

    private fun checkAuthentication() {
        // Check if user is logged in
        if (appRepository.isUserLoggedIn) {
            // If logged in, navigate to repositories list
            navController.navigate(R.id.repositoriesListFragment)
        } else {
            // If not logged in, navigate to log in screen
            navController.navigate(R.id.authFragment)
        }
    }
}