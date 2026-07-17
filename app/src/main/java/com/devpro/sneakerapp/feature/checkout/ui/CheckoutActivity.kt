package com.devpro.sneakerapp.feature.checkout.ui

import android.content.Intent
import android.location.Location
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.ViewModel
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.database.AppDatabase
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.databinding.ActivityCheckoutBinding
import com.devpro.sneakerapp.feature.checkout.data.model.Order
import com.devpro.sneakerapp.feature.checkout.data.model.OrderItem
import com.devpro.sneakerapp.feature.checkout.viewmodel.CheckoutViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class CheckoutActivity : AppCompatActivity() {
    private lateinit var binding: ActivityCheckoutBinding
    private val viewmodel: CheckoutViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        val total = intent.getDoubleExtra(Constants.TOTAL_AMOUNT, 0.0)

        binding = DataBindingUtil.setContentView(this, R.layout.activity_checkout)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.checkout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        setView(total)
        setListener(total)
        loadKPoints()
    }

    private fun setListener(total: Double) {
        binding.btnCheckoutBack.setOnClickListener {
            finish()
        }

        binding.rbCOD.setOnClickListener {
            binding.rbCOD.isChecked = true
            binding.rbATM.isChecked = false
            binding.cvPaymentCOD.strokeWidth = (resources.displayMetrics.density * 1.5).toInt()
            binding.cvPaymentATM.strokeWidth = 0
        }

        binding.rbATM.setOnClickListener {
            binding.rbCOD.isChecked = false
            binding.rbATM.isChecked = true
            binding.cvPaymentATM.strokeWidth = (resources.displayMetrics.density * 1.5).toInt()
            binding.cvPaymentCOD.strokeWidth = 0
        }

        binding.ivEditAddress.setOnClickListener {
            val intent = Intent(this, com.devpro.sneakerapp.feature.address.ui.ShippingAddressActivity::class.java)
            startActivity(intent)
        }

        binding.btnPlaceOrder.setOnClickListener {
            val sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
            val name = sharedPreferences.getString("userName", "") ?: ""
            val phone = sharedPreferences.getString("userPhone", "") ?: ""
            val address = sharedPreferences.getString("userAddress", "") ?: ""

            if (name.isEmpty() || phone.isEmpty() || address.isEmpty()) {
                Toast.makeText(this, "Vui lòng cập nhật Địa chỉ giao hàng!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val payment = if (binding.rbCOD.isChecked) "COD" else "ATM"

            val userID = FirebaseAuth.getInstance().currentUser?.uid ?: "Khách vãng lai"

            lifecycleScope.launch {
                val cartItem = AppDatabase.getDatabase(this@CheckoutActivity)
                    .cartDao().getAllCartItemsNow()

                val orderItems = cartItem.map {
                    OrderItem(
                        productId = it.id,
                        name = it.name,
                        brand = it.brand,
                        size = it.size,
                        imageUrl = it.imageUrl,
                        price = it.price,
                        quantity = it.quantity
                    )
                }
                val newOrder = Order(
                    userId = userID,
                    customerName = name,
                    customerPhone = phone,
                    address = address,
                    totalAmount = total + currentShippingFee - currentKPointDiscount,
                    shippingFee = currentShippingFee,
                    paymentMethod = payment,
                    items = orderItems
                )
                
                // Trừ điểm K-Point nếu có sử dụng
                if (isUsingKPoints && availableKPoints > 0) {
                    FirebaseFirestore.getInstance().collection("users").document(userID)
                        .update("kPoints", 0) // Trừ hết điểm
                }
                
                viewmodel.orderPlace(newOrder)
            }
        }

        binding.swKPoint.setOnCheckedChangeListener { _, isChecked ->
            isUsingKPoints = isChecked
            val total = intent.getDoubleExtra(Constants.TOTAL_AMOUNT, 0.0)
            updateTotalUI(total)
        }
    }

    private var currentShippingFee: Double = 0.0
    private var availableKPoints: Int = 0
    private var currentKPointDiscount: Double = 0.0
    private var isUsingKPoints: Boolean = false

    private fun loadKPoints() {
        val userID = FirebaseAuth.getInstance().currentUser?.uid ?: return
        FirebaseFirestore.getInstance().collection("users").document(userID).get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    availableKPoints = doc.getLong("kPoints")?.toInt() ?: 0
                    if (availableKPoints > 0) {
                        val discount = availableKPoints * 1000.0
                        binding.swKPoint.isEnabled = true
                        binding.tvKPointDesc.text = "Bạn có $availableKPoints điểm (Giảm ${String.format("%,.0fđ", discount)})"
                    } else {
                        binding.swKPoint.isEnabled = false
                        binding.tvKPointDesc.text = "Bạn chưa có K-Point nào"
                    }
                }
            }
    }

    override fun onResume() {
        super.onResume()
        val sharedPreferences = getSharedPreferences("UserPrefs", android.content.Context.MODE_PRIVATE)
        val name = sharedPreferences.getString("userName", "Chưa có tên")
        val phone = sharedPreferences.getString("userPhone", "Chưa có SĐT")
        val address = sharedPreferences.getString("userAddress", "Vui lòng bấm vào đây để nhập địa chỉ giao hàng")
        val userLat = sharedPreferences.getFloat("userLat", 0f).toDouble()
        val userLng = sharedPreferences.getFloat("userLng", 0f).toDouble()

        binding.tvReceiverName.text = "$name - $phone"
        binding.tvReceiverAddress.text = address

        // Tọa độ Hồ Gươm (Mặc định)
        val shopLat = 21.028511
        val shopLng = 105.804817

        if (userLat != 0.0 && userLng != 0.0) {
            val results = FloatArray(1)
            Location.distanceBetween(shopLat, shopLng, userLat, userLng, results)
            val distanceInKm = results[0] / 1000f

            currentShippingFee = if (distanceInKm <= 3) {
                15000.0
            } else {
                15000.0 + (distanceInKm - 3) * 5000.0
            }
        } else {
            currentShippingFee = 0.0
        }

        val total = intent.getDoubleExtra(Constants.TOTAL_AMOUNT, 0.0)
        updateTotalUI(total)
    }

    private fun updateTotalUI(subTotal: Double) {
        if (isUsingKPoints && availableKPoints > 0) {
            currentKPointDiscount = availableKPoints * 1000.0
            binding.tvKPointDiscountLabel.visibility = View.VISIBLE
            binding.tvKPointDiscount.visibility = View.VISIBLE
            binding.tvKPointDiscount.text = "-${String.format("%,.0fđ", currentKPointDiscount)}"
        } else {
            currentKPointDiscount = 0.0
            binding.tvKPointDiscountLabel.visibility = View.GONE
            binding.tvKPointDiscount.visibility = View.GONE
        }
        
        binding.tvSubTotal.text = String.format("%,.0fđ", subTotal)
        binding.tvShippingFee.text = String.format("%,.0fđ", currentShippingFee)
        
        var finalTotal = subTotal + currentShippingFee - currentKPointDiscount
        if (finalTotal < 0) finalTotal = 0.0
        
        binding.tvCheckoutTotal.text = String.format("%,.0fđ", finalTotal)
    }

    private fun setView(total: Double) {
        
        binding.rvCheckoutItems.layoutManager = LinearLayoutManager(this)
        lifecycleScope.launch {
            val cartItems = AppDatabase.getDatabase(this@CheckoutActivity)
                .cartDao().getAllCartItemsNow()
            binding.rvCheckoutItems.adapter = CheckoutAdapter(cartItems)
        }

        viewmodel.result.observe(this) { result ->
            when (result) {
                is NetworkResult.Success -> {
                    lifecycleScope.launch {
                        val data = AppDatabase.getDatabase(this@CheckoutActivity)
                        data.cartDao().deleteAllCartItems()

                        val intent = Intent(
                            this@CheckoutActivity,
                            OrderSuccessActivity::class.java
                        )
                        startActivity(intent)
                        finish()
                    }
                }

                is NetworkResult.Loading -> {
                    binding.btnPlaceOrder.isEnabled = false
                    binding.btnPlaceOrder.text = "Đang đặt hàng..."
                }

                is NetworkResult.Error -> {
                    binding.btnPlaceOrder.isEnabled = true
                    binding.btnPlaceOrder.text = "Đặt hàng"
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}