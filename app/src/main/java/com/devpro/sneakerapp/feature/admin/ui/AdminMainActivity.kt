package com.devpro.sneakerapp.feature.admin.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.admin.ui.fragment.AdminDashboardFragment
import com.devpro.sneakerapp.feature.admin.ui.fragment.AdminOrdersFragment
import com.devpro.sneakerapp.feature.admin.ui.fragment.AdminProductsFragment
import com.devpro.sneakerapp.feature.admin.ui.fragment.AdminUsersFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class AdminMainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_admin_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.admin_main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        if (savedInstanceState == null) {
            replaceFragment(AdminDashboardFragment())
        // Đặt Dashboard làm trang chủ
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.adminBottomNav)
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.adminDashboardFragment -> {
                    replaceFragment(AdminDashboardFragment())
                    true
                }
                R.id.adminOrdersFragment -> {
                    replaceFragment(AdminOrdersFragment())
                    true
                }
                R.id.adminProductsFragment -> {
                    replaceFragment(AdminProductsFragment())
                    true
                }
                R.id.adminUsersFragment -> {
                    replaceFragment(AdminUsersFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        val transaction = supportFragmentManager.beginTransaction()
        transaction.replace(R.id.adminFrameContainer, fragment)
        transaction.commit()
    }
}
