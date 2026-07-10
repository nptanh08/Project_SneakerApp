package com.devpro.sneakerapp.feature.main.ui

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.databinding.ActivityLoginBinding
import com.devpro.sneakerapp.databinding.ActivityMainBinding
import com.devpro.sneakerapp.feature.cart.ui.CartFragment
import com.devpro.sneakerapp.feature.favourie.ui.FavoriteFragment
import com.devpro.sneakerapp.feature.home.ui.HomeFragment
import com.devpro.sneakerapp.feature.profile.ui.ProfileFragment
import com.devpro.sneakerapp.feature.search.ui.SearchFragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.messaging.FirebaseMessaging
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import android.widget.Toast

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var TAG = "MainActivity"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        if (savedInstanceState == null) {
            replaceFragment(HomeFragment())
        }
        setUperListener()
        setupFCM()
    }

    private fun setupFCM() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            val topic = "user_${currentUser.uid}"
            FirebaseMessaging.getInstance().subscribeToTopic(topic)
                .addOnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        Log.w(TAG, "Lỗi đăng ký nhận thông báo", task.exception)
                    } else {
                        Log.d(TAG, "Đã đăng ký nhận thông báo thành công: $topic")
                    }
                }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Đã cấp quyền thông báo", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setUperListener() {
        binding.bottomNavigationView.setOnItemSelectedListener { item ->
            Log.d(TAG, "setUperListener: ${item.itemId}")
            when (item.itemId) {
                R.id.homeFragment -> {
                    replaceFragment(HomeFragment())
                    Log.d(TAG, "setUperListener: HomeFragment")
                    true
                }
                R.id.searchFragment -> {
                    replaceFragment(SearchFragment())
                    Log.d(TAG, "setUperListener: searchFragment")
                    true
                }
                R.id.favoriteFragment -> {
                    replaceFragment(FavoriteFragment())
                    Log.d(TAG, "setUperListener: favoriteFragment")
                    true
                }
                R.id.cartFragment -> {
                    replaceFragment(CartFragment())
                    Log.d(TAG, "setUperListener: cartFragment")
                    true
                }
                R.id.profileFragment -> {
                    replaceFragment(ProfileFragment())
                    Log.d(TAG, "setUperListener: profileFragment")
                    true
                }
                else -> false
            }
        }
    }

    private fun replaceFragment(newInstance: Fragment) {
        val supportFragmentManager = supportFragmentManager
        val beginTransaction = supportFragmentManager.beginTransaction()
        beginTransaction.replace(R.id.nav_host_fragment, newInstance)
            .commit()
    }

}