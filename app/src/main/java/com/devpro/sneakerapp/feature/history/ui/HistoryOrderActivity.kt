package com.devpro.sneakerapp.feature.history.ui

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.LinearLayoutManager
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.databinding.ActivityHistoryOrderBinding
import com.devpro.sneakerapp.feature.checkout.data.model.Order
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HistoryOrderActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHistoryOrderBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_history_order)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.history)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setView()
        setListener()

    }

    private fun setView() {
        binding.rvOrders.layoutManager = LinearLayoutManager(this)

        val userID = FirebaseAuth.getInstance().currentUser?.uid
        if (userID==null){
            binding.tvEmpty.visibility = View.VISIBLE
            return
        }

        FirebaseFirestore.getInstance().collection(Constants.COLLECTION_ORDERS)
            .whereEqualTo(Constants.USER_ID, userID)
            .addSnapshotListener { querySnapshot, error ->
                if (error != null) {
                    binding.tvEmpty.text = "Lỗi khi tải dữ liệu! Vui lòng thử lại sau."
                    binding.tvEmpty.visibility = View.VISIBLE
                    return@addSnapshotListener
                }

                if (querySnapshot != null) {
                    val orderList = querySnapshot
                        .toObjects(Order::class.java)
                        .sortedByDescending { it.createdAt }
                    if (orderList.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        binding.rvOrders.adapter = HistoryOrderAdapter(
                            orderList,
                            { order -> confirmOrderReceived(order) },
                            { order -> cancelOrder(order) }
                        )
                    }
                }
            }
    }

    private fun confirmOrderReceived(order: Order) {
        if (order.orderId.isEmpty()) return
        
        FirebaseFirestore.getInstance().collection(Constants.COLLECTION_ORDERS)
            .document(order.orderId)
            .update("status", "DELIVERED")
            .addOnSuccessListener {
                Toast.makeText(this, "Đã xác nhận nhận hàng thành công!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi cập nhật: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun cancelOrder(order: Order) {
        if (order.orderId.isEmpty()) return
        
        FirebaseFirestore.getInstance().collection(Constants.COLLECTION_ORDERS)
            .document(order.orderId)
            .update("status", "CANCELLED")
            .addOnSuccessListener {
                Toast.makeText(this, "Đã hủy đơn hàng thành công!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi hủy đơn: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun setListener() {
        binding.btnBack.setOnClickListener {
            finish()
        }
    }
}