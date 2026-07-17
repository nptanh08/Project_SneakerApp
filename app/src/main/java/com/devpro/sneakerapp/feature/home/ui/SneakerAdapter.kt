package com.devpro.sneakerapp.feature.home.ui

import android.annotation.SuppressLint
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
import com.devpro.sneakerapp.feature.home.viewmodel.onItemClick
import com.google.android.material.card.MaterialCardView

interface SneakerItemClickListener {
    fun onClickItem(sneaker: Sneaker)
    fun onClickFavorite(sneaker: Sneaker, isCurrentlyFavorite: Boolean)
    fun onClickAddCart(sneaker: Sneaker)
}

class SneakerAdapter(
    private var items: List<Sneaker>,
    private val listener: SneakerItemClickListener,
    private val isHorizontal: Boolean = false
) : RecyclerView.Adapter<SneakerAdapter.SneakerViewHolder>() {

    private var favoriteIDs: Set<String> = emptySet()

    override fun onCreateViewHolder(
        p0: ViewGroup,
        p1: Int
    ): SneakerViewHolder {
        val view = LayoutInflater.from(p0.context).inflate(R.layout.item_sneaker, p0, false)
        if (isHorizontal) {
            val layoutParams = view.layoutParams
            layoutParams.width = (p0.context.resources.displayMetrics.widthPixels * 0.45).toInt()
            view.layoutParams = layoutParams
        }
        return SneakerViewHolder(view)
    }

    @SuppressLint("DefaultLocale")
    override fun onBindViewHolder(
        holder: SneakerViewHolder,
        position: Int
    ) {
        val sneaker = items[position]

        holder.tvBrand.text = sneaker.brand
        holder.tvName.text = sneaker.name
        holder.tvRating.text = sneaker.rating.toString()
        holder.tvPrice.text = String.format("%,.0fđ", sneaker.price).replace(',', '.')

        Glide.with(holder.view.context)
            .load(sneaker.imageUrl)
            .placeholder(android.R.drawable.ic_menu_gallery)
            .error(android.R.drawable.ic_menu_gallery)
            .into(holder.ivSneakerImage)


        holder.btnAddCart.setOnClickListener {
            listener.onClickAddCart(sneaker)
        }
        holder.view.setOnClickListener {
            listener.onClickItem(sneaker)
        }

        val checkFv = favoriteIDs.contains(sneaker.id)
        if (checkFv) {
            holder.btnFavorite.setImageResource(R.drawable.ic_fv) // Tim đỏ
        } else {
            holder.btnFavorite.setImageResource(R.drawable.ic_heart) // Tim rỗng

        }

        holder.btnFavorite.setOnClickListener {
            listener.onClickFavorite(sneaker, checkFv)
        }
    }

    override fun getItemCount(): Int = items.size

    class SneakerViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val tvBrand: TextView = itemView.findViewById(R.id.tvBrand)
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvRating: TextView = itemView.findViewById(R.id.tvRating)
        val tvPrice: TextView = itemView.findViewById(R.id.tvPrice)

        val ivSneakerImage: ImageView = itemView.findViewById(R.id.ivSneakerImage)
        val btnFavorite: ImageButton = itemView.findViewById(R.id.btnFavorite)
        val btnAddCart: MaterialCardView = itemView.findViewById(R.id.btnAddCart)
    }

    @SuppressLint("NotifyDataSetChanged")
    public fun updateData(newData: List<Sneaker>) {
        items = newData
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateFavorite(ids: Set<String>) {
        favoriteIDs = ids
        notifyDataSetChanged()
    }
}