package com.devpro.sneakerapp.feature.home.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R

class BrandAdapter(
    private var brands: List<String>,
    private val onBrandSelected: (String) -> Unit
) : RecyclerView.Adapter<BrandAdapter.BrandViewHolder>() {
    private var selectedPosition = 0

    override fun onCreateViewHolder(
        parent: ViewGroup,
        p1: Int
    ): BrandViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_brand, parent, false)
        return BrandViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: BrandViewHolder,
        position: Int
    ) {
        val brand = brands[position]
        holder.tvBrandName.text = brand

        if (position == selectedPosition) {
            holder.tvBrandName.backgroundTintList =
                ColorStateList.valueOf(Color.parseColor("#FF5E3A"))
        } else {
            holder.tvBrandName.backgroundTintList =
                ColorStateList.valueOf(Color.parseColor("#1A1514"))
        }

        holder.tvBrandName.setOnClickListener {
            val previousSelectedPosition = selectedPosition
            selectedPosition = holder.adapterPosition

            notifyItemChanged(previousSelectedPosition)
            notifyItemChanged(selectedPosition)

            onBrandSelected(brand)
        }
    }

    override fun getItemCount(): Int = brands.size
    fun updateData(newData: List<String>) {
        brands = newData
        notifyDataSetChanged()
    }

    class BrandViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvBrandName: TextView = view.findViewById(R.id.tvBrandName)
    }

}