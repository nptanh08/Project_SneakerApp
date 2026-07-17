package com.devpro.sneakerapp.feature.auth.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.devpro.sneakerapp.R

import com.google.firebase.auth.FirebaseAuth
import okhttp3.internal.http2.Http2Reader

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.splash)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Handler(Looper.getMainLooper()).postDelayed({
            checkLogin()
        }, 2000)
    }
// check dang nhap, ktra filebase co ton tai ko
    fun checkLogin() {
        val currencyUser = FirebaseAuth.getInstance().currentUser
        if (currencyUser == null) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection(com.devpro.sneakerapp.core.utils.Constants.COLLECTION_USERS)
                .document(currencyUser.uid)
                .get()
                .addOnSuccessListener { document ->
                    val role = document.getString("role") ?: "USER"
                    if (role == "ADMIN") {
                        startActivity(Intent(this@SplashActivity, com.devpro.sneakerapp.feature.admin.ui.AdminMainActivity::class.java))
                    } else {
                        startActivity(Intent(this@SplashActivity, com.devpro.sneakerapp.feature.main.ui.MainActivity::class.java))
                    }
                    finish()
                }
                .addOnFailureListener {
                    startActivity(Intent(this@SplashActivity, com.devpro.sneakerapp.feature.main.ui.MainActivity::class.java))
                    finish()
                }
        }
    }
}