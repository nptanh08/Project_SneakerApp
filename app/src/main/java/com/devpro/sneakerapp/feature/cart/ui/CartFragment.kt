package com.devpro.sneakerapp.feature.cart.ui

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.database.AppDatabase
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.feature.cart.data.repository.CartRepository
import com.devpro.sneakerapp.feature.cart.viewmodel.CartViewModel
import com.devpro.sneakerapp.feature.cart.viewmodel.CartViewModelFactory
import com.devpro.sneakerapp.feature.checkout.ui.CheckoutActivity
import kotlinx.coroutines.launch

class CartFragment : Fragment() {
    private lateinit var viewModel: CartViewModel
    private lateinit var btnCheckOut : Button

    private lateinit var adapter: CartAdapter
    private lateinit var tvSubtotal: TextView
    private lateinit var tvTotal: TextView
    private lateinit var tvCartItemCount: TextView
    private lateinit var recyclerView: RecyclerView


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_cart, container, false)
        tvSubtotal = view.findViewById(R.id.tvSubtotal)
        tvTotal = view.findViewById(R.id.tvTotal)
        tvCartItemCount = view.findViewById(R.id.tvCartItemCount)
        recyclerView = view.findViewById(R.id.rvCartItems)
        btnCheckOut = view.findViewById(R.id.btnCheckout)

        val database = AppDatabase.getDatabase(requireContext())
        val repository = CartRepository(database.cartDao())
        val factory = CartViewModelFactory(repository)

        viewModel = ViewModelProvider(this, factory)[CartViewModel::class.java]

        adapter = CartAdapter(
            items = emptyList(),
            onIncrease = { viewModel.increaseQuantity(it) },
            onDecrease = { viewModel.decreaseQuantity(it) },
            onDelete = { viewModel.removeFromCart(it) }
        )

        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.cartItem.collect { items ->
                adapter.updateData(items)

                val total = items.sumOf { it.quantity }
                tvCartItemCount.text = "$total MÓN"
            }
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.total.collect { total ->
                val price = String.format("%,.0fđ", total)
                tvSubtotal.text = price
                tvTotal.text = price
            }
        }

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        btnCheckOut.setOnClickListener {
            val currentTotal = viewModel.total.value?:0.0

            if (currentTotal>0.0){

                val intent = Intent(requireContext(), CheckoutActivity::class.java)
                intent.putExtra(Constants.TOTAL_AMOUNT, currentTotal)
                startActivity(intent)
            } else{
                Toast.makeText(requireContext(), "Giỏ hàng đang trống, hãy chọn mua thêm nhé!", Toast.LENGTH_SHORT).show()
            }
        }


    }


}