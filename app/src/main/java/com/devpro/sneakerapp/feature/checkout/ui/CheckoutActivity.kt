package com.devpro.sneakerapp.feature.checkout.ui

import android.content.Intent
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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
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

        binding.btnPlaceOrder.setOnClickListener {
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
                    customerName = "Nguyễn Văn A",
                    customerPhone = "0987654321",
                    address = "Số 1 Đại Cồ Việt, Hà Nội",
                    totalAmount = total,
                    paymentMethod = payment,
                    items = orderItems
                )
                viewmodel.orderPlace(newOrder)
            }
        }
    }

    private fun setView(total: Double) {
        binding.tvCheckoutTotal.text = String.format("%,.0fđ", total)
        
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