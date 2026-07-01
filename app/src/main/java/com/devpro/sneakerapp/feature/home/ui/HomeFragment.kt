package com.devpro.sneakerapp.feature.home.ui

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.detail.ui.ProductDetailActivity
import com.devpro.sneakerapp.feature.home.data.model.Sneaker
import com.devpro.sneakerapp.feature.home.viewmodel.HomeViewModel


class HomeFragment : Fragment(), SneakerItemClickListener {
    private lateinit var sneakerAdapter: SneakerAdapter
    private lateinit var rvSneakers: RecyclerView
    private lateinit var homeViewModel: HomeViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        rvSneakers = view.findViewById(R.id.rvSneakers)
        rvSneakers.layoutManager = GridLayoutManager(context, 2)

        sneakerAdapter = SneakerAdapter(emptyList(), this)
        rvSneakers.adapter = sneakerAdapter
        return view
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
        }
    }

    override fun onClickItem(sneaker: Sneaker) {
        val intent = android.content.Intent(requireContext(), ProductDetailActivity::class.java)
        intent.putExtra(Constants.SNEAKER_DATA, sneaker)
        startActivity(intent)
    }

    override fun onClickFavorite(sneaker: com.devpro.sneakerapp.feature.home.data.model.Sneaker) {
        Toast.makeText(requireContext(), "Đã thả tim ${sneaker.name}", Toast.LENGTH_SHORT).show()
    }

    override fun onClickAddCart(sneaker: Sneaker) {
        Toast.makeText(requireContext(), "Đã thêm ${sneaker.name} vào giỏ hàng", Toast.LENGTH_SHORT).show()
    }
}