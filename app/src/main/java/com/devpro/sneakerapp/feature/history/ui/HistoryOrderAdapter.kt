package com.devpro.sneakerapp.feature.history.ui

import android.icu.text.DateFormat
import android.icu.text.SimpleDateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.checkout.data.model.Order
import java.util.Locale
import android.graphics.Color
import android.widget.Button
import android.content.Intent

class HistoryOrderAdapter(
    private val orders: List<Order>,
    private val onConfirmReceived: (Order) -> Unit
) : RecyclerView.Adapter<HistoryOrderAdapter.HistoryViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        position: Int
    ): HistoryViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_order_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: HistoryViewHolder,
        position: Int
    ) {
        val item = orders[position]
        holder.tvOrderId.text = item.orderId
        when (item.status) {
            "PENDING" -> {
                holder.tvOrderStatus.text = "Chờ xác nhận"
                holder.tvOrderStatus.setTextColor(Color.parseColor("#FFA500")) // Orange
                holder.btnConfirmReceived.visibility = View.GONE
            }
            "SHIPPING" -> {
                holder.tvOrderStatus.text = "Đi đơn"
                holder.tvOrderStatus.setTextColor(Color.parseColor("#1E90FF")) // Blue
                holder.btnConfirmReceived.visibility = View.VISIBLE
            }
            "DELIVERED" -> {
                holder.tvOrderStatus.text = "Nhận hàng"
                holder.tvOrderStatus.setTextColor(Color.parseColor("#32CD32")) // Green
                holder.btnConfirmReceived.visibility = View.GONE
            }
            "CANCELLED" -> {
                holder.tvOrderStatus.text = "Hủy hàng"
                holder.tvOrderStatus.setTextColor(Color.parseColor("#FF0000")) // Red
                holder.btnConfirmReceived.visibility = View.GONE
            }
            else -> {
                holder.tvOrderStatus.text = item.status
                holder.tvOrderStatus.setTextColor(Color.parseColor("#A09695"))
                holder.btnConfirmReceived.visibility = View.GONE
            }
        }
        
        holder.btnConfirmReceived.setOnClickListener {
            onConfirmReceived(item)
        }
        
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, OrderDetailActivity::class.java)
            intent.putExtra("ORDER_ID", item.orderId)
            context.startActivity(intent)
        }
        
        holder.tvOrderDate.text = DateFormat.getInstance().format(item.createdAt)
        holder.tvOrderItemsCount.text = "Gồm: ${item.items.size} sản phẩm"
        holder.tvOrderTotal.text = String.format("%,.0fđ", item.totalAmount)
    }

    override fun getItemCount(): Int = orders.size

    class HistoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvOrderId: TextView = view.findViewById(R.id.tvOrderId)
        val tvOrderStatus: TextView = view.findViewById(R.id.tvOrderStatus)
        val tvOrderDate: TextView = view.findViewById(R.id.tvOrderDate)
        val tvOrderItemsCount: TextView = view.findViewById(R.id.tvOrderItemsCount)
        val tvOrderTotal: TextView = view.findViewById(R.id.tvOrderTotal)
        val btnConfirmReceived: Button = view.findViewById(R.id.btnConfirmReceived)
    }
}