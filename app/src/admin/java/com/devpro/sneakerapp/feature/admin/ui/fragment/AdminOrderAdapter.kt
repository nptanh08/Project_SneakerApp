package com.devpro.sneakerapp.feature.admin.ui.fragment

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.checkout.data.model.Order

class AdminOrderAdapter(
    private var orders: List<Order>,
    private val onUpdateStatus: (Order, String) -> Unit
) : RecyclerView.Adapter<AdminOrderAdapter.AdminOrderViewHolder>() {

    private val statusOptions = listOf("PENDING", "SHIPPING", "DELIVERED", "CANCELLED")
    private val statusDisplay = listOf("Chờ xác nhận", "Đi đơn", "Nhận hàng", "Hủy hàng")

    fun updateData(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AdminOrderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_order, parent, false)
        return AdminOrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: AdminOrderViewHolder, position: Int) {
        val order = orders[position]
        holder.tvOrderId.text = "Order #${order.orderId}"
        holder.tvCustomerInfo.text = "Khách: ${order.customerName} - ${order.customerPhone}"
        holder.tvOrderTotal.text = String.format("Tổng: %,.0f đ", order.totalAmount)

        val spinnerAdapter = ArrayAdapter(
            holder.itemView.context,
            android.R.layout.simple_spinner_item,
            statusDisplay
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        holder.spinnerStatus.adapter = spinnerAdapter

        // Set current status
        val statusIndex = statusOptions.indexOf(order.status)
        if (statusIndex >= 0) {
            holder.spinnerStatus.setSelection(statusIndex)
        }

        holder.btnUpdateStatus.setOnClickListener {
            val selectedIndex = holder.spinnerStatus.selectedItemPosition
            if (selectedIndex >= 0 && selectedIndex < statusOptions.size) {
                val newStatus = statusOptions[selectedIndex]
                if (newStatus != order.status) {
                    onUpdateStatus(order, newStatus)
                }
            }
        }
    }

    override fun getItemCount(): Int = orders.size

    class AdminOrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderId: TextView = view.findViewById(R.id.tvOrderId)
        val tvCustomerInfo: TextView = view.findViewById(R.id.tvCustomerInfo)
        val tvOrderTotal: TextView = view.findViewById(R.id.tvOrderTotal)
        val spinnerStatus: Spinner = view.findViewById(R.id.spinnerStatus)
        val btnUpdateStatus: Button = view.findViewById(R.id.btnUpdateStatus)
    }
}
