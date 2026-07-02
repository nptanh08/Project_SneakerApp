package com.devpro.sneakerapp.feature.checkout.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.cart.data.model.CartItem

class CheckoutAdapter(private val items: List<CartItem>) : RecyclerView.Adapter<CheckoutAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivImage: ImageView = view.findViewById(R.id.ivCheckoutImage)
        val tvName: TextView = view.findViewById(R.id.tvCheckoutName)
        val tvSize: TextView = view.findViewById(R.id.tvCheckoutSize)
        val tvQuantity: TextView = view.findViewById(R.id.tvCheckoutQuantity)
        val tvPrice: TextView = view.findViewById(R.id.tvCheckoutPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_checkout, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.name
        holder.tvSize.text = "Size: ${item.size}"
        holder.tvQuantity.text = "x${item.quantity}"
        holder.tvPrice.text = String.format("%,.0fđ", item.price)
        
        Glide.with(holder.itemView.context)
            .load(item.imageUrl)
            .into(holder.ivImage)
    }
    override fun getItemCount() = items.size
}
