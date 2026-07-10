package com.devpro.sneakerapp.feature.history.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.checkout.data.model.OrderItem

class OrderDetailItemAdapter(private val items: List<OrderItem>) :
    RecyclerView.Adapter<OrderDetailItemAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.name
        holder.tvPrice.text = String.format("%,.0fđ", item.price)
        holder.tvSize.text = "Size: ${item.size}"
        holder.tvQuantity.text = "x${item.quantity}"
        
        holder.btnDelete.visibility = View.GONE
        holder.btnMinus.visibility = View.GONE
        holder.btnPlus.visibility = View.GONE
        holder.llQuantity.setBackgroundResource(android.R.color.transparent)

        Glide.with(holder.itemView.context)
            .load(item.imageUrl)
            .into(holder.ivProduct)
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivProduct: ImageView = view.findViewById(R.id.ivCartImage)
        val tvName: TextView = view.findViewById(R.id.tvCartName)
        val tvPrice: TextView = view.findViewById(R.id.tvCartPrice)
        val tvSize: TextView = view.findViewById(R.id.tvCartSize)
        val tvQuantity: TextView = view.findViewById(R.id.tvCartQuantity)
        
        val btnDelete: ImageView = view.findViewById(R.id.btnCartDelete)
        val btnMinus: TextView = view.findViewById(R.id.btnCartMinus)
        val btnPlus: TextView = view.findViewById(R.id.btnCartPlus)
        val llQuantity: View = view.findViewById(R.id.llQuantity)
    }
}
