package com.example.bacanow

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // --- PERBAIKAN DI SINI: MENERIMA DATA putExtra ---
        val userEmail = intent.getStringExtra("USER_EMAIL")
        if (userEmail != null && savedInstanceState == null) { // Hanya tampilkan saat pertama kali dibuat
            Toast.makeText(this, "Selamat datang, $userEmail", Toast.LENGTH_LONG).show()
        }

        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        bottomNavigationView.setOnItemSelectedListener { item ->
            var selectedFragment: Fragment? = null
            when (item.itemId) {
                R.id.navigation_home -> {
                    selectedFragment = DashboardFragment()
                }
                R.id.navigation_books -> {
                    selectedFragment = BookListFragment()
                }
                R.id.navigation_add -> {
                    selectedFragment = AddBookFragment.newInstance()
                }
                R.id.navigation_profile -> {
                    selectedFragment = ProfileFragment()
                }
            }

            if (selectedFragment != null) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, selectedFragment)
                    .addToBackStack(null)
                    .commit()
            }
            true
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, DashboardFragment())
                .commit()
        }
    }
}