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
import com.devpro.sneakerapp.databinding.ActivityRegisterBinding
import com.devpro.sneakerapp.feature.auth.viewmodel.AuthViewModel
import com.devpro.sneakerapp.feature.main.ui.MainActivity
import com.devpro.sneakerapp.feature.profile.viewmodel.ProfileViewModel

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    val profileViewModel: AuthViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_register)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.register)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        listener()
        observer()
    }

    private fun observer() {
        profileViewModel.registerUser.observe(this) {result->
            when(result){
                is NetworkResult.Success->{
                    Toast.makeText(this, result.data, Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finishAffinity()
                }
                is NetworkResult.Error->{
                    binding.btnRegister.isEnabled = true
                    binding.btnRegister.text = "Đăng ký ngay"
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()                }
                is NetworkResult.Loading->{
                    binding.btnRegister.isEnabled = false
                    binding.btnRegister.text = "Đang đăng ký..."
                }

        }
    }
}

private fun listener() {
    binding.btnBack.setOnClickListener {
        finish()
    }
    binding.btnRegister.setOnClickListener {

        val name = binding.etName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString().trim()
        val confirmPass = binding.etConfirmPassword.text.toString().trim()
        val isTermsChecked = binding.cbTerms.isChecked

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || pass.isEmpty() || confirmPass.isEmpty() || !isTermsChecked) {
            return@setOnClickListener
        }

        if (!isTermsChecked) {
            Toast.makeText(this, "Bạn cần đồng ý với điều khoản!", Toast.LENGTH_SHORT).show()
            return@setOnClickListener
        }

        profileViewModel.register(email, pass, name, phone)

    }
}

}