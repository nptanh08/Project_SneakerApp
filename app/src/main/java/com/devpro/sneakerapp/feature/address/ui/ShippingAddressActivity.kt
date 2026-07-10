package com.devpro.sneakerapp.feature.address.ui

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.devpro.sneakerapp.R

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.material.button.MaterialButton

class ShippingAddressActivity : AppCompatActivity() {
    private lateinit var sharedPreferences: SharedPreferences

    private var currentLat: Float = 0f
    private var currentLng: Float = 0f

    private val mapLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val address = result.data?.getStringExtra("SELECTED_ADDRESS")
            currentLat = result.data?.getDoubleExtra("SELECTED_LAT", 0.0)?.toFloat() ?: 0f
            currentLng = result.data?.getDoubleExtra("SELECTED_LNG", 0.0)?.toFloat() ?: 0f
            findViewById<EditText>(R.id.etAddress).setText(address) 
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_shipping_address)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        val etName = findViewById<EditText>(R.id.etName)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etAddress = findViewById<EditText>(R.id.etAddress)
        val btnSave = findViewById<MaterialButton>(R.id.btnSaveAddress)
        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnOpenMap = findViewById<ImageView>(R.id.btnOpenMap)

        etName.setText(sharedPreferences.getString("userName", ""))
        etPhone.setText(sharedPreferences.getString("userPhone", ""))
        etAddress.setText(sharedPreferences.getString("userAddress", ""))
        currentLat = sharedPreferences.getFloat("userLat", 0f)
        currentLng = sharedPreferences.getFloat("userLng", 0f)

        btnBack.setOnClickListener { finish() }

        btnOpenMap.setOnClickListener {
            val intent = Intent(this, MapActivity::class.java)
            mapLauncher.launch(intent)
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val address = etAddress.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            sharedPreferences.edit().apply {
                putString("userName", name)
                putString("userPhone", phone)
                putString("userAddress", address)
                putFloat("userLat", currentLat)
                putFloat("userLng", currentLng)
                apply()
            }

            Toast.makeText(this, "Lưu địa chỉ thành công!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}