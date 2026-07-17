package com.devpro.sneakerapp.feature.admin.ui.fragment

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.checkout.data.model.Order
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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
        holder.tvOrderId.text = "#${order.orderId}"
        holder.tvCustomerName.text = order.customerName
        holder.tvCustomerPhone.text = order.customerPhone
        holder.tvOrderAddress.text = order.address
        holder.tvOrderTotal.text = String.format("%,.0f đ", order.totalAmount)
        
        // cap nhat trang thai
        val statusIndex = statusOptions.indexOf(order.status)
        if (statusIndex >= 0) {
            holder.tvOrderStatus.text = statusDisplay[statusIndex].uppercase()
        } else {
            holder.tvOrderStatus.text = order.status.uppercase()
        }
        
        // trang thai co ban
        when (order.status) {
            "CANCELLED" -> {
                holder.tvOrderStatus.setBackgroundResource(R.drawable.bg_circle_solid)
                holder.tvOrderStatus.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#B3261E"))
            }
            "DELIVERED" -> {
                holder.tvOrderStatus.setBackgroundResource(R.drawable.bg_circle_solid)
                holder.tvOrderStatus.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#A09695"))
            }
            else -> {
                holder.tvOrderStatus.setBackgroundResource(R.drawable.bg_circle_outline)
                holder.tvOrderStatus.backgroundTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#2D2321"))
            }
        }

        holder.btnChangeStatus.text = "CẬP NHẬT"
        
        when (order.status) {
            "PENDING" -> {
                holder.btnChangeStatus.visibility = View.VISIBLE
                holder.btnCancelOrder.visibility = View.VISIBLE
                holder.btnChangeStatus.text = "ĐI ĐƠN"
                
                holder.btnChangeStatus.setOnClickListener {
                    onUpdateStatus(order, "SHIPPING")
                }
                holder.btnCancelOrder.setOnClickListener {
                    onUpdateStatus(order, "CANCELLED")
                }
            }
            "SHIPPING" -> {
                holder.btnChangeStatus.visibility = View.VISIBLE
                holder.btnCancelOrder.visibility = View.VISIBLE
                holder.btnChangeStatus.text = "NHẬN HÀNG"
                
                holder.btnChangeStatus.setOnClickListener {
                    onUpdateStatus(order, "DELIVERED")
                }
                holder.btnCancelOrder.setOnClickListener {
                    onUpdateStatus(order, "CANCELLED")
                }
            }
            else -> {
                // DELIVERED or CANCELLED
                holder.btnChangeStatus.visibility = View.GONE
                holder.btnCancelOrder.visibility = View.GONE
            }
        }
    }

    override fun getItemCount(): Int = orders.size

    class AdminOrderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderId: TextView = view.findViewById(R.id.tvOrderId)
        val tvOrderStatus: TextView = view.findViewById(R.id.tvOrderStatus)
        val tvCustomerName: TextView = view.findViewById(R.id.tvCustomerName)
        val tvCustomerPhone: TextView = view.findViewById(R.id.tvCustomerPhone)
        val tvOrderAddress: TextView = view.findViewById(R.id.tvOrderAddress)
        val tvOrderTotal: TextView = view.findViewById(R.id.tvOrderTotal)
        val btnChangeStatus: MaterialButton = view.findViewById(R.id.btnChangeStatus)
        val btnCancelOrder: MaterialButton = view.findViewById(R.id.btnCancelOrder)
    }
}
