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

class HistoryOrderAdapter(private val orders: List<Order>) :
    RecyclerView.Adapter<HistoryOrderAdapter.HistoryViewHolder>() {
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
        holder.tvOrderStatus.text = when (item.status) {
            "PENDING" -> "CHỜ XỬ LÝ"
            "SHIPPED" -> "ĐANG GIAO"
            "DELIVERED" -> "ĐÃ GIAO"
            else -> item.status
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
    }
}