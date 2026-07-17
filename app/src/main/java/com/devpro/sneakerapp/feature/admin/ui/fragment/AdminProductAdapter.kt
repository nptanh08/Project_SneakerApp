package com.devpro.sneakerapp.feature.admin.ui.fragment

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.home.data.model.Sneaker

class AdminProductAdapter(
    private var products: List<Sneaker>,
    private val onEdit: (Sneaker) -> Unit,
    private val onDelete: (Sneaker) -> Unit
) : RecyclerView.Adapter<AdminProductAdapter.ProductViewHolder>() {

    fun updateData(newProducts: List<Sneaker>) {
        products = newProducts
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_admin_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        holder.tvProductName.text = product.name
        holder.tvProductBrand.text = product.brand
        holder.tvProductPrice.text = String.format("%,.0f đ", product.price)
        holder.tvProductStock.text = "Stock: ${product.stock}"

        Glide.with(holder.itemView.context)
            .load(product.imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .into(holder.ivProductImage)

        holder.btnEditProduct.setOnClickListener { onEdit(product) }
        holder.btnDeleteProduct.setOnClickListener { onDelete(product) }
    }

    override fun getItemCount(): Int = products.size

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivProductImage: ImageView = view.findViewById(R.id.ivProductImage)
        val tvProductName: TextView = view.findViewById(R.id.tvProductName)
        val tvProductBrand: TextView = view.findViewById(R.id.tvProductBrand)
        val tvProductPrice: TextView = view.findViewById(R.id.tvProductPrice)
        val tvProductStock: TextView = view.findViewById(R.id.tvProductStock)
        val btnEditProduct: ImageButton = view.findViewById(R.id.btnEditProduct)
        val btnDeleteProduct: ImageButton = view.findViewById(R.id.btnDeleteProduct)
    }
}
