package com.devpro.sneakerapp.feature.search.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.detail.ui.ProductDetailActivity
import com.devpro.sneakerapp.feature.home.data.model.Sneaker
import com.devpro.sneakerapp.feature.home.ui.SneakerAdapter
import com.devpro.sneakerapp.feature.home.ui.SneakerItemClickListener
import com.devpro.sneakerapp.feature.home.viewmodel.HomeViewModel

class SearchFragment : Fragment(), SneakerItemClickListener {

    private lateinit var sneakerAdapter: SneakerAdapter
    private lateinit var homeViewModel: HomeViewModel
    private var allSneakers: List<Sneaker> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_search, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvSearchResults = view.findViewById<RecyclerView>(R.id.rvSearchResults)
        val edtSearch = view.findViewById<EditText>(R.id.edtSearch)
        val tvNoResults = view.findViewById<TextView>(R.id.tvNoResults)

        rvSearchResults.layoutManager = GridLayoutManager(requireContext(), 2)
        sneakerAdapter = SneakerAdapter(emptyList(), this)
        rvSearchResults.adapter = sneakerAdapter

        homeViewModel = ViewModelProvider(requireActivity())[HomeViewModel::class.java]
        homeViewModel.response.observe(viewLifecycleOwner) { response ->
            if (response is NetworkResult.Success) {
                response.data?.let {
                    allSneakers = it
                    sneakerAdapter.updateData(it)
                }
            }
        }

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val keyword = s.toString().trim().lowercase()
                
                val filteredList = allSneakers.filter { sneaker ->
                    sneaker.name.lowercase().contains(keyword) || 
                    sneaker.brand.lowercase().contains(keyword)
                }

                sneakerAdapter.updateData(filteredList)

                if (filteredList.isEmpty() && keyword.isNotEmpty()) {
                    tvNoResults.visibility = View.VISIBLE
                } else {
                    tvNoResults.visibility = View.GONE
                }
            }
        })
    }

    override fun onClickItem(sneaker: Sneaker) {
        val intent = Intent(requireContext(), ProductDetailActivity::class.java)
        intent.putExtra(Constants.SNEAKER_DATA, sneaker)
        startActivity(intent)
    }

    override fun onClickFavorite(sneaker: Sneaker, isCurrentlyFavorite: Boolean) {
        Toast.makeText(requireContext(), "Đã thả tim ${sneaker.name}", Toast.LENGTH_SHORT).show()
    }

    override fun onClickAddCart(sneaker: Sneaker) {
        Toast.makeText(requireContext(), "Nhấn vào hình để xem chi tiết nhé", Toast.LENGTH_SHORT).show()
    }
}