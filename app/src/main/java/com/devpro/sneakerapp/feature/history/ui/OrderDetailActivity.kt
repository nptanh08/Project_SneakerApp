package com.devpro.sneakerapp.feature.history.ui

import android.graphics.Color
import android.icu.text.DateFormat
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.checkout.data.model.Order
import com.google.firebase.firestore.FirebaseFirestore

class OrderDetailActivity : AppCompatActivity() {

    private lateinit var firestore: FirebaseFirestore
    private var orderId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_order_detail)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.header)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        orderId = intent.getStringExtra("ORDER_ID") ?: ""
        if (orderId.isEmpty()) {
            Toast.makeText(this, "Không tìm thấy thông tin đơn hàng", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        firestore = FirebaseFirestore.getInstance()
        setupListeners()
        loadOrderDetails()
    }

    private fun setupListeners() {
        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.btnConfirmReceived).setOnClickListener {
            confirmOrderReceived()
        }
    }

    private fun loadOrderDetails() {
        firestore.collection(Constants.COLLECTION_ORDERS)
            .document(orderId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(this, "Lỗi tải dữ liệu", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val order = snapshot.toObject(Order::class.java)
                    if (order != null) {
                        updateUI(order)
                    }
                }
            }
    }

    private fun updateUI(order: Order) {
        val tvOrderId = findViewById<android.widget.TextView>(R.id.tvOrderId)
        val tvOrderDate = findViewById<android.widget.TextView>(R.id.tvOrderDate)
        val tvStatusText = findViewById<android.widget.TextView>(R.id.tvStatusText)
        
        val tvCustomerName = findViewById<android.widget.TextView>(R.id.tvCustomerName)
        val tvCustomerAddress = findViewById<android.widget.TextView>(R.id.tvCustomerAddress)
        
        val tvSubTotal = findViewById<android.widget.TextView>(R.id.tvSubTotal)
        val tvShippingFee = findViewById<android.widget.TextView>(R.id.tvShippingFee)
        val tvTotal = findViewById<android.widget.TextView>(R.id.tvTotal)
        
        val btnConfirmReceived = findViewById<View>(R.id.btnConfirmReceived)
        val rvOrderItems = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvOrderItems)

        tvOrderId.text = "Mã đơn: ${order.orderId}"
        tvOrderDate.text = "Ngày đặt: " + DateFormat.getInstance().format(order.createdAt)
        
        tvCustomerName.text = "${order.customerName} - ${order.customerPhone}"
        tvCustomerAddress.text = order.address

        // Trạng thái
        when (order.status) {
            "PENDING" -> {
                tvStatusText.text = "Trạng thái: Chờ xác nhận"
                tvStatusText.setTextColor(Color.parseColor("#FFA500"))
                btnConfirmReceived.visibility = View.GONE
            }
            "SHIPPING" -> {
                tvStatusText.text = "Trạng thái: Đi đơn"
                tvStatusText.setTextColor(Color.parseColor("#1E90FF"))
                btnConfirmReceived.visibility = View.VISIBLE
            }
            "DELIVERED" -> {
                tvStatusText.text = "Trạng thái: Nhận hàng"
                tvStatusText.setTextColor(Color.parseColor("#32CD32"))
                btnConfirmReceived.visibility = View.GONE
            }
            "CANCELLED" -> {
                tvStatusText.text = "Trạng thái: Hủy hàng"
                tvStatusText.setTextColor(Color.parseColor("#FF0000"))
                btnConfirmReceived.visibility = View.GONE
            }
            else -> {
                tvStatusText.text = "Trạng thái: ${order.status}"
                tvStatusText.setTextColor(Color.parseColor("#A09695"))
                btnConfirmReceived.visibility = View.GONE
            }
        }

        // Thanh toán
        val subTotal = order.totalAmount - order.shippingFee
        tvSubTotal.text = String.format("%,.0fđ", subTotal)
        tvShippingFee.text = String.format("%,.0fđ", order.shippingFee)
        tvTotal.text = String.format("%,.0fđ", order.totalAmount)

        // Sản phẩm
        rvOrderItems.layoutManager = LinearLayoutManager(this)
        rvOrderItems.adapter = OrderDetailItemAdapter(order.items)
    }

    private fun confirmOrderReceived() {
        firestore.collection(Constants.COLLECTION_ORDERS)
            .document(orderId)
            .update("status", "DELIVERED")
            .addOnSuccessListener {
                Toast.makeText(this, "Đã xác nhận nhận hàng thành công!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi cập nhật: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
