package com.devpro.sneakerapp.feature.home.ui

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.detail.ui.ProductDetailActivity
import com.devpro.sneakerapp.feature.favourie.data.model.FavoriteItem
import com.devpro.sneakerapp.feature.favourie.viewmodel.FavoriteViewModel
import com.devpro.sneakerapp.feature.home.data.model.Sneaker
import com.devpro.sneakerapp.feature.home.viewmodel.HomeViewModel


class HomeFragment : Fragment(), SneakerItemClickListener {
    private lateinit var sneakerAdapter: SneakerAdapter
    private lateinit var rvSneakers: RecyclerView
    private lateinit var homeViewModel: HomeViewModel

    private lateinit var brandAdapter: BrandAdapter
    private lateinit var rvBrands: RecyclerView
    private var allSneakers: List<Sneaker> = emptyList()
    private lateinit var favoriteViewModel: FavoriteViewModel


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        rvSneakers = view.findViewById(R.id.rvSneakers)
        rvBrands = view.findViewById(R.id.rvBrands)
        favoriteViewModel = ViewModelProvider(this)[FavoriteViewModel::class.java]



        sneakerAdapter = SneakerAdapter(emptyList(), this)
        brandAdapter = BrandAdapter(emptyList()) {
            filterSneakers(it)
        }

        rvSneakers.layoutManager = GridLayoutManager(context, 2)
        rvBrands.layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)


        rvSneakers.adapter = sneakerAdapter
        rvBrands.adapter = brandAdapter
        return view
    }

    private fun filterSneakers(name: String) {
        if (name == "Tất cả") {
            sneakerAdapter.updateData(allSneakers)
        } else {
            val filteredList = allSneakers.filter { sneaker ->
                sneaker.brand.equals(name, ignoreCase = true)
            }
            sneakerAdapter.updateData(filteredList)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        homeViewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        homeViewModel.response.observe(viewLifecycleOwner) { response ->
            when (response) {
                is NetworkResult.Success -> {
                    response.data?.let {
                        sneakerAdapter.updateData(it)
                    }
                }

                is NetworkResult.Error -> {
                    Toast.makeText(requireContext(), response.message, Toast.LENGTH_SHORT).show()
                }

                is NetworkResult.Loading -> {
                    Log.d("HomeFragment", "Đang tải dữ liệu...")
                }
            }

            response.data?.let { item ->
                allSneakers = item
                sneakerAdapter.updateData(item)

                val brandList = mutableListOf<String>("Tất cả")
                val brandSet = item.map { it.brand }.distinct()

                brandList.addAll(brandSet)
                brandAdapter.updateData(brandList)

            }
        }
        favoriteViewModel.allFavorites.observe(viewLifecycleOwner) { favoriteItems ->
            val favoriteIDs = favoriteItems.map { it.favoriteId }.toSet()
            sneakerAdapter.updateFavorite(favoriteIDs)
        }
    }

    override fun onClickItem(sneaker: Sneaker) {
        val intent = android.content.Intent(requireContext(), ProductDetailActivity::class.java)
        intent.putExtra(Constants.SNEAKER_DATA, sneaker)
        startActivity(intent)
    }

    override fun onClickFavorite(sneakers: Sneaker, isCurrentlyFavorite: Boolean) {


        if (isCurrentlyFavorite) {
            favoriteViewModel.removeFavorite(sneakers.id)
            Toast.makeText(requireContext(), "Đã bỏ thả tim ${sneakers.name}", Toast.LENGTH_SHORT)
                .show()
        } else {
            val fv = FavoriteItem(
                favoriteId = sneakers.id,
                sneaker = sneakers
            )
            favoriteViewModel.addFavorite(fv)
        }

        Toast.makeText(requireContext(), "Đã thả tim ${sneakers.name}", Toast.LENGTH_SHORT).show()
    }

    override fun onClickAddCart(sneaker: Sneaker) {
        Toast.makeText(requireContext(), "Đã thêm ${sneaker.name} vào giỏ hàng", Toast.LENGTH_SHORT)
            .show()
    }
}