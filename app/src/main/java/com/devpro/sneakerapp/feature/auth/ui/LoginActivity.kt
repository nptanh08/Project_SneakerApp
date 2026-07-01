package com.devpro.sneakerapp.feature.auth.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.databinding.ActivityLoginBinding
import com.devpro.sneakerapp.feature.auth.viewmodel.AuthViewModel
import com.devpro.sneakerapp.feature.main.ui.MainActivity

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    val authiewModel: AuthViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.login)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setListener()
        setObserver()
    }

    private fun setObserver() {
        authiewModel.loginUsser.observe(this) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    Toast.makeText(this, result.data, Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }

                is NetworkResult.Error -> {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Đăng nhập"
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }

                is NetworkResult.Loading -> {
                    binding.btnLogin.isEnabled = false
                    binding.btnLogin.text = "Đang đăng nhập..."
                }
            }

        }
    }

    private fun setListener() {
        binding.btnRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }



        binding.btnLogin.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val pass = binding.etPassword.text.toString().trim()

            if (email.isEmpty() || pass.isEmpty()) {
                return@setOnClickListener
            }
            authiewModel.login(email, pass)
        }
    }
}