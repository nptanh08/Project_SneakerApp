package com.devpro.sneakerapp.feature.cart.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.cart.data.model.CartItem

class CartAdapter(
    private var items: List<CartItem>,
    private val onIncrease: (CartItem) -> Unit,
    private val onDecrease: (CartItem) -> Unit,
    private val onDelete: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartHoler>() {
    override fun onCreateViewHolder(
        p0: ViewGroup,
        p1: Int
    ): CartHoler {

        val view = LayoutInflater.from(p0.context).inflate(R.layout.item_cart, p0, false)
        return CartHoler(view)
    }

    @SuppressLint("DefaultLocale", "SetTextI18n")
    override fun onBindViewHolder(
        holder: CartHoler,
        poition: Int
    ) {
        val item = items[poition]
        holder.tvBrand.text = item.brand
        holder.tvName.text = item.name
        holder.tvSize.text = "Size: ${item.size} EU"
        holder.tvPrice.text = String.format("%,.0fđ", item.price)
        holder.tvQuantity.text = item.quantity.toString()
        Glide.with(holder.itemView.context)
            .load(item.imageUrl)
            .into(holder.ivImage)

        holder.btnPlus.setOnClickListener {
            onIncrease(item)
        }
        holder.btnMinus.setOnClickListener {
            onDecrease(item)
        }
        holder.btnDelete.setOnClickListener {
            onDelete(item)
        }

    }

    override fun getItemCount(): Int =items.size
    @SuppressLint("NotifyDataSetChanged")
    fun updateData(items: List<CartItem>) {
        this.items = items
        notifyDataSetChanged()
    }

    class CartHoler(private val view: View) : RecyclerView.ViewHolder(view) {
        val ivImage: ImageView = view.findViewById(R.id.ivCartImage)
        val tvBrand: TextView = view.findViewById(R.id.tvCartBrand)
        val tvName: TextView = view.findViewById(R.id.tvCartName)
        val tvSize: TextView = view.findViewById(R.id.tvCartSize)
        val tvPrice: TextView = view.findViewById(R.id.tvCartPrice)
        val tvQuantity: TextView = view.findViewById(R.id.tvCartQuantity)
        val btnMinus: TextView = view.findViewById(R.id.btnCartMinus)
        val btnPlus: TextView = view.findViewById(R.id.btnCartPlus)
        val btnDelete: ImageView = view.findViewById(R.id.btnCartDelete)
    }
}