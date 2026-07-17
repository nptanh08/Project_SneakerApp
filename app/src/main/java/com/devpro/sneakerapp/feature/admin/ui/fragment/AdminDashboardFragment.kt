package com.devpro.sneakerapp.feature.admin.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.auth.ui.LoginActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.admin.ui.AddEditProductActivity

class AdminDashboardFragment : Fragment() {
    
    private val firestore = FirebaseFirestore.getInstance()
    
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_admin_dashboard, container, false)
        
        val tvTotalRevenue = view.findViewById<TextView>(R.id.tvTotalRevenue)
        val tvTotalOrders = view.findViewById<TextView>(R.id.tvTotalOrders)
        val tvTotalUsers = view.findViewById<TextView>(R.id.tvTotalUsers)
        val btnLogoutAdmin = view.findViewById<Button>(R.id.btnLogoutAdmin)
        val btnAddNewDrop = view.findViewById<Button>(R.id.btnAddNewDrop)
        
        btnAddNewDrop.setOnClickListener {
            val intent = Intent(requireContext(), AddEditProductActivity::class.java)
            startActivity(intent)
        }
        
        btnLogoutAdmin.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(requireContext(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
        
        // Thống kê Doanh thu & Đơn hàng
        firestore.collection(Constants.COLLECTION_ORDERS).get()
            .addOnSuccessListener { querySnapshot ->
                var revenue = 0.0
                var orders = 0
                for (doc in querySnapshot.documents) {
                    val status = doc.getString("status")
                    if (status != "CANCELLED") {
                        // Doanh thu chỉ tính đơn chưa hủy
                        val amount = doc.getDouble("totalAmount") ?: 0.0
                        revenue += amount
                    }
                    orders++
                }
                tvTotalRevenue.text = String.format("%,.0fđ", revenue)
                tvTotalOrders.text = orders.toString()
            }
            
        // Thống kê Khách hàng
        firestore.collection(Constants.COLLECTION_USERS).get()
            .addOnSuccessListener { querySnapshot ->
                tvTotalUsers.text = querySnapshot.size().toString()
            }
            
        return view
    }
}
