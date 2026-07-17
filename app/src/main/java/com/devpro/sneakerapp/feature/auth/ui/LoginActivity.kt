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
import com.google.firebase.auth.FirebaseAuth
import android.widget.EditText
import android.app.AlertDialog
import android.text.InputType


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
                    Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show()
                    val role = result.data
                    if (role == "ADMIN") {
                        startActivity(Intent(this, com.devpro.sneakerapp.feature.admin.ui.AdminMainActivity::class.java))
                    } else {
                        startActivity(Intent(this, com.devpro.sneakerapp.feature.main.ui.MainActivity::class.java))
                    }
                    finishAffinity()
                }

                is NetworkResult.Error -> {
                    binding.btnLogin.isEnabled = true
                    binding.btnLogin.text = "Đăng nhập"
                    val errorMsg = if (result.message?.contains("credential", ignoreCase = true) == true || result.message?.contains("invalid", ignoreCase = true) == true) {
                        "Tài khoản hoặc mật khẩu không chính xác!"
                    } else {
                        result.message
                    }
                    Toast.makeText(this, errorMsg, Toast.LENGTH_LONG).show()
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
        
        binding.tvForgotPassword.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Quên mật khẩu")
            builder.setMessage("Nhập email của bạn để nhận link đặt lại mật khẩu:")

            val input = EditText(this)
            input.inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            input.hint = "example@gmail.com"
            builder.setView(input)

            builder.setPositiveButton("Gửi") { dialog, _ ->
                val emailStr = input.text.toString().trim()
                if (emailStr.isNotEmpty()) {
                    FirebaseAuth.getInstance().sendPasswordResetEmail(emailStr)
                        .addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Toast.makeText(this, "Email khôi phục mật khẩu đã được gửi!", Toast.LENGTH_LONG).show()
                            } else {
                                Toast.makeText(this, "Lỗi: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                            }
                        }
                } else {
                    Toast.makeText(this, "Email không được để trống!", Toast.LENGTH_SHORT).show()
                }
            }
            builder.setNegativeButton("Hủy") { dialog, _ -> dialog.cancel() }
            builder.show()
        }
    }
}