package com.example.ex1

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupActionBarWithNavController

/**
 * Activity chính của ứng dụng quản lý sinh viên
 * Sử dụng Navigation Component để quản lý các Fragment
 * Logic quản lý sinh viên được chuyển sang ViewModel và các Fragment
 */
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // Xử lý window insets để tránh bị che bởi system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Thiết lập Navigation Controller
        setupNavigation()
    }

    /**
     * Thiết lập Navigation Component
     * Kết nối NavController với ActionBar để hiển thị nút back
     */
    private fun setupNavigation() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        
        // Thiết lập ActionBar với NavController để tự động hiển thị nút back
        setupActionBarWithNavController(navController)
    }

    /**
     * Xử lý sự kiện nhấn nút back trên ActionBar
     */
    override fun onSupportNavigateUp(): Boolean {
        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHostFragment.navController
        return navController.navigateUp() || super.onSupportNavigateUp()
    }
}