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
    private var allOrders: List<Order> = emptyList()
    private var currentFilter = ""
    private val firestore = FirebaseFirestore.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_admin_orders, container, false)
        rvOrders = view.findViewById(R.id.rvAdminOrders)
        rvOrders.layoutManager = LinearLayoutManager(requireContext())
        
        adapter = AdminOrderAdapter(emptyList()) { order, newStatus ->
            updateOrderStatus(order, newStatus)
        }
        rvOrders.adapter = adapter

        val etSearchOrders = view.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etSearchOrders)
        etSearchOrders.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                filterOrders(s.toString())
            }
        })

        val btnFilter = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnFilter)
        btnFilter.setOnClickListener {
            val statusOptions = arrayOf("Tất cả", "Chờ xác nhận", "Đi đơn", "Nhận hàng", "Hủy hàng")
            val statusKeys = arrayOf("", "PENDING", "SHIPPING", "DELIVERED", "CANCELLED")
            
            com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext())
                .setTitle("Lọc đơn hàng")
                .setItems(statusOptions) { _, which ->
                    currentFilter = statusKeys[which]
                    filterOrders(etSearchOrders.text?.toString() ?: "")
                }
                .show()
        }

        fetchOrders()
        return view
    }

    private fun filterOrders(query: String) {
        val lowerQuery = query.lowercase()
        val filtered = allOrders.filter {
            val matchQuery = it.orderId.lowercase().contains(lowerQuery) || 
                             it.customerName.lowercase().contains(lowerQuery) ||
                             it.customerPhone.lowercase().contains(lowerQuery)
            val matchFilter = currentFilter.isEmpty() || it.status == currentFilter
            matchQuery && matchFilter
        }
        adapter.updateData(filtered)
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
                    allOrders = snapshot.toObjects(Order::class.java)
                    val etSearchOrders = view?.findViewById<com.google.android.material.textfield.TextInputEditText>(R.id.etSearchOrders)
                    filterOrders(etSearchOrders?.text?.toString() ?: "")
                }
            }
    }

    private fun updateOrderStatus(order: Order, newStatus: String) {
        if (order.orderId.isEmpty()) return
        
        firestore.collection(Constants.COLLECTION_ORDERS).document(order.orderId)
            .update("status", newStatus)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Cập nhật thành công!", Toast.LENGTH_SHORT).show()
                
                // Trừ stock nếu duyệt đơn (chuyển sang SHIPPING)
                if (newStatus == "SHIPPING") {
                    order.items.forEach { cartItem ->
                        val sneakerId = cartItem.productId
                        val productRef = firestore.collection("products").document(sneakerId)
                        firestore.runTransaction { transaction ->
                            val snapshot = transaction.get(productRef)
                            val currentStock = snapshot.getLong("stock") ?: 0
                            if (currentStock >= cartItem.quantity) {
                                transaction.update(productRef, "stock", currentStock - cartItem.quantity)
                            } else {
                                transaction.update(productRef, "stock", 0)
                            }
                            null
                        }.addOnFailureListener { e ->
                            Log.e("AdminOrders", "Lỗi trừ stock: ${e.message}")
                        }
                    }
                }

                val title = when (newStatus) {
                    "SHIPPING" -> "Đơn hàng đang giao"
                    "DELIVERED" -> "Giao hàng thành công"
                    "CANCELLED" -> "Đơn hàng đã hủy"
                    else -> "Cập nhật đơn hàng"
                }
                val body = when (newStatus) {
                    "SHIPPING" -> "Ting ting! Đơn hàng #${order.orderId} của bạn đang trên đường vận chuyển!"
                    "DELIVERED" -> "Tuyệt vời! Đơn hàng #${order.orderId} đã được giao thành công."
                    "CANCELLED" -> "Rất tiếc! Đơn hàng #${order.orderId} đã bị hủy."
                    else -> "Đơn hàng #${order.orderId} vừa cập nhật trạng thái."
                }
                CoroutineScope(Dispatchers.IO).launch {
                    FcmSender.sendNotification(
                        requireContext(),
                        "user_${order.userId}",
                        title,
                        body
                    )
                }
            }
            .addOnFailureListener {
                Toast.makeText(requireContext(), "Lỗi cập nhật: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
