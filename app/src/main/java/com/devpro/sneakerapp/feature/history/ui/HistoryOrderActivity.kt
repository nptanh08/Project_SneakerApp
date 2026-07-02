package com.devpro.sneakerapp.feature.history.ui

import android.os.Bundle
import android.view.View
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
            .get()
            .addOnSuccessListener { querySnapshot ->
                val  orderList = querySnapshot
                    .toObjects(Order::class.java)
                    .sortedByDescending { it.createdAt }
                if (orderList.isEmpty()){
                    binding.tvEmpty.visibility = View.VISIBLE
                } else{
                    binding.tvEmpty.visibility = View.GONE
                    binding.rvOrders.adapter = HistoryOrderAdapter(orderList)
                }
            }
            .addOnFailureListener {
                binding.tvEmpty.text = "Lỗi khi tải dữ liệu! Vui lòng thử lại sau."
                binding.tvEmpty.visibility = View.VISIBLE
            }
    }

    private fun setListener() {
        binding.btnBack.setOnClickListener {
            finish()
        }
    }
}