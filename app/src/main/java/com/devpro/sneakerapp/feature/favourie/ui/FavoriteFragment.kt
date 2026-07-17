package com.devpro.sneakerapp.feature.favourie.ui

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.detail.ui.ProductDetailActivity
import com.devpro.sneakerapp.feature.favourie.viewmodel.FavoriteViewModel
import com.devpro.sneakerapp.feature.home.data.model.Sneaker
import com.devpro.sneakerapp.feature.home.ui.SneakerAdapter
import com.devpro.sneakerapp.feature.home.ui.SneakerItemClickListener
import com.devpro.sneakerapp.feature.home.ui.QuickAddCartBottomSheet
import com.devpro.sneakerapp.core.database.AppDatabase
import com.devpro.sneakerapp.feature.cart.data.model.CartItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class FavoriteFragment : Fragment() {
    private lateinit var viewmodel: FavoriteViewModel
    private lateinit var sneakerAdapter: SneakerAdapter
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_favorite, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvFavorites)
        val llEmptyState = view.findViewById<LinearLayout>(R.id.llEmptyState)
        viewmodel = ViewModelProvider(this)[FavoriteViewModel::class.java]


        sneakerAdapter = SneakerAdapter(emptyList(), object : SneakerItemClickListener {
            override fun onClickItem(sneaker: Sneaker) {
                val intent = Intent(requireContext(), ProductDetailActivity::class.java)
                intent.putExtra(Constants.SNEAKER_DATA, sneaker)
                startActivity(intent)
            }

            override fun onClickFavorite(
                sneaker: Sneaker,
                isCurrentlyFavorite: Boolean
            ) {
                viewmodel.removeFavorite(sneaker.id)
                Toast.makeText(requireContext(), "Đã xóa khỏi Yêu thích", Toast.LENGTH_SHORT).show()
            }

            override fun onClickAddCart(sneaker: Sneaker) {
                val bottomSheet = QuickAddCartBottomSheet(sneaker) { snk, size, color, quantity ->
                    CoroutineScope(Dispatchers.IO).launch {
                        val database = AppDatabase.getDatabase(requireContext())
                        val itemIDCart = "${snk.id}_${size}_${color}"
                        val item = CartItem(
                            id = itemIDCart,
                            name = snk.name,
                            brand = snk.brand,
                            imageUrl = snk.imageUrl,
                            size = size,
                            price = snk.price,
                            quantity = quantity
                        )
                        
                        val existingItem = database.cartDao().getCartItemById(itemIDCart)
                        if (existingItem != null) {
                            item.quantity = existingItem.quantity + quantity
                        }
                        
                        database.cartDao().insertOrUpdate(item)
                        
                        CoroutineScope(Dispatchers.Main).launch {
                            Toast.makeText(requireContext(), "Đã thêm $quantity ${snk.name} vào giỏ hàng", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                bottomSheet.show(parentFragmentManager, "QuickAddCart")
            }
        })
        recyclerView.adapter = sneakerAdapter
        viewmodel.allFavorites.observe(viewLifecycleOwner) { favoriteItems ->
            if (favoriteItems.isEmpty()) {
                llEmptyState.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            } else {
                llEmptyState.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                val sneakerList = favoriteItems.map { it.sneaker }
                sneakerAdapter.updateData(sneakerList)
                sneakerAdapter.updateFavorite(favoriteItems.map { it.favoriteId }.toSet())

            }


        }
    }
}