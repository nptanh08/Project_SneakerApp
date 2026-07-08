package com.devpro.sneakerapp.feature.favourie.ui

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.favourie.data.model.FavoriteItem

class FavoriteAdapter(
    private val onRemoveItem: (String) -> Unit
) : RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder>() {
    override fun onCreateViewHolder(
        p0: ViewGroup,
        p1: Int
    ): FavoriteViewHolder {
        val view = LayoutInflater.from(p0.context).inflate(R.layout.item_favorite, p0, false)
        return FavoriteViewHolder(view)
    }

    private var listItem = emptyList<FavoriteItem>()

    override fun onBindViewHolder(
        p0: FavoriteViewHolder,
        p1: Int
    ) {
        val item = listItem[p1].sneaker
        p0.tvName.text = item.name
        p0.tvBrand.text = item.brand
        p0.tvPrice.text = item.price.toString()
        p0.btnRemove.setOnClickListener {
            onRemoveItem(item.id)
        }
        Glide.with(p0.itemView.context)
            .load(item.imageUrl)
            .into(p0.ivSneaker)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<FavoriteItem>) {
        listItem = newList
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return listItem.size
    }

    class FavoriteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivSneaker: ImageView = itemView.findViewById(R.id.ivSneaker)
        val tvName: TextView = itemView.findViewById(R.id.tvSneakerName)
        val tvBrand: TextView = itemView.findViewById(R.id.tvBrand)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)
        val btnRemove: ImageView = itemView.findViewById(R.id.btnRemoveFavorite)
    }
}