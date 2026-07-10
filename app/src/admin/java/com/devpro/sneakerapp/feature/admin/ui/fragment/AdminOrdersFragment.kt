package com.devpro.sneakerapp.feature.admin.ui.fragment

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.checkout.data.model.Order
import com.devpro.sneakerapp.feature.admin.utils.FcmSender
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class AdminOrdersFragment : Fragment() {

    private lateinit var rvOrders: RecyclerView
    private lateinit var adapter: AdminOrderAdapter
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_admin_orders, container, false)
        rvOrders = view.findViewById(R.id.rvAdminOrders)
        rvOrders.layoutManager = LinearLayoutManager(requireContext())
        
        adapter = AdminOrderAdapter(emptyList()) { order, newStatus ->
            updateOrderStatus(order, newStatus)
        }
        rvOrders.adapter = adapter

        fetchOrders()
        return view
    }

    private fun fetchOrders() {
        firestore.collection(Constants.COLLECTION_ORDERS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e("AdminOrders", "Listen failed.", error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val orders = snapshot.toObjects(Order::class.java)
                    adapter.updateData(orders)
                }
            }
    }

    private fun updateOrderStatus(order: Order, newStatus: String) {
        if (order.orderId.isEmpty()) return
        
        firestore.collection(Constants.COLLECTION_ORDERS).document(order.orderId)
            .update("status", newStatus)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
                if (newStatus == "SHIPPING") {
                    CoroutineScope(Dispatchers.IO).launch {
                        FcmSender.sendNotification(
                            requireContext(),
                            "user_${order.userId}",
                            "Đơn hàng đang giao",
                            "Ting ting! Đơn hàng #${order.orderId} của bạn đang trên đường vận chuyển!"
                        )
                    }
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Lỗi cập nhật: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
