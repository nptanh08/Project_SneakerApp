package com.devpro.sneakerapp.feature.profile.ui

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import android.content.Intent
import com.devpro.sneakerapp.feature.address.ui.MapActivity
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.profile.viewmodel.ProfileViewModel
import com.google.android.material.button.MaterialButton

class EditProfileActivity : AppCompatActivity() {

    private lateinit var profileViewModel: ProfileViewModel

    private lateinit var etName: EditText
    private lateinit var etPhone: EditText
    private lateinit var etAddress: EditText
    private lateinit var btnSave: MaterialButton
    private lateinit var btnBack: ImageView
    private lateinit var btnOpenMap: ImageView
    private lateinit var progressBar: ProgressBar

    private val mapLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val address = result.data?.getStringExtra("SELECTED_ADDRESS")
            if (!address.isNullOrEmpty()) {
                etAddress.setText(address)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_edit_profile)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.editProfileLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v?.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Dùng ViewModelProvider thay vì by viewModels để đồng bộ với đoạn trước
        profileViewModel = ViewModelProvider(this)[ProfileViewModel::class.java]

        // Ánh xạ ID (Không dùng DataBinding để tránh lỗi XML)
        etName = findViewById(R.id.etName)
        etPhone = findViewById(R.id.etPhone)
        etAddress = findViewById(R.id.etAddress)
        btnSave = findViewById(R.id.btnSave)
        btnBack = findViewById(R.id.btnBack)
        btnOpenMap = findViewById(R.id.btnOpenMap)
        progressBar = findViewById(R.id.progressBar)

        // Lấy dữ liệu cũ
        val oldName = intent.getStringExtra(Constants.EXTRA_NAME) ?: ""
        val oldPhone = intent.getStringExtra(Constants.EXTRA_PHONE) ?: ""
        val oldAddress = intent.getStringExtra("EXTRA_ADDRESS") ?: ""
        etName.setText(oldName)
        etPhone.setText(oldPhone)
        etAddress.setText(oldAddress)

        setListener()
        setObserver()
    }

    private fun setListener() {
        btnBack.setOnClickListener {
            finish()
        }

        btnOpenMap.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            mapLauncher.launch(intent)
        }

        btnSave.setOnClickListener {
            // SỬA LỖI: etName.text.toString() CHỨ KHÔNG PHẢI etName.toString()
            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val address = etAddress.text.toString().trim()
            
            if (name.isNotEmpty() && phone.isNotEmpty() && address.isNotEmpty()) {
                profileViewModel.updateProfile(name, phone, address)
            } else {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setObserver() {
        // Chú ý: Trong ViewModel hàm của bạn là updateResult hay updateProfile? Mình dùng updateResult theo code gốc mình gửi
        profileViewModel.updateProfile.observe(this) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    progressBar.visibility = View.GONE
                    btnSave.isEnabled = true
                    btnSave.text = "Lưu thay đổi"
                    Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
                    finish()
                }

                is NetworkResult.Error -> {
                    progressBar.visibility = View.GONE
                    btnSave.isEnabled = true
                    btnSave.text = "Lưu thay đổi"
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }

                is NetworkResult.Loading -> {
                    progressBar.visibility = View.VISIBLE
                    btnSave.isEnabled = false
                    btnSave.text = "Đang lưu..."
                }
            }
        }
    }
}