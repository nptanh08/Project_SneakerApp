package com.devpro.sneakerapp.feature.admin.ui.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.admin.ui.AddEditProductActivity
import com.devpro.sneakerapp.feature.home.data.model.Sneaker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class AdminProductsFragment : Fragment() {

    private lateinit var rvAdminProducts: RecyclerView
    private lateinit var fabAddProduct: FloatingActionButton
    private lateinit var adapter: AdminProductAdapter

    private val firestore = FirebaseFirestore.getInstance()
    private val productsCollection = firestore.collection("products")

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_admin_products, container, false)
        
        rvAdminProducts = view.findViewById(R.id.rvAdminProducts)
        fabAddProduct = view.findViewById(R.id.fabAddProduct)

        rvAdminProducts.layoutManager = LinearLayoutManager(context)
        adapter = AdminProductAdapter(emptyList(), this::onEditProduct, this::onDeleteProduct)
        rvAdminProducts.adapter = adapter

        fabAddProduct.setOnClickListener {
            val intent = Intent(requireContext(), AddEditProductActivity::class.java)
            startActivity(intent)
        }

        loadProducts()
        checkAndImportSampleData()

        return view
    }

    private fun checkAndImportSampleData() {
        productsCollection.get().addOnSuccessListener { snapshot ->
            if (snapshot.isEmpty) {
                try {
                    val inputStream = requireContext().assets.open("sneakers.json")
                    val size = inputStream.available()
                    val buffer = ByteArray(size)
                    inputStream.read(buffer)
                    inputStream.close()
                    val json = String(buffer, Charsets.UTF_8)
                    
                    val type = object : com.google.gson.reflect.TypeToken<List<Sneaker>>() {}.type
                    val sneakers: List<Sneaker> = com.google.gson.Gson().fromJson(json, type)
                    
                    for (sneaker in sneakers) {
                        productsCollection.document(sneaker.id).set(sneaker)
                    }
                    Toast.makeText(context, "Đã tự động nạp ${sneakers.size} sản phẩm mẫu!", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    private fun loadProducts() {
        productsCollection
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Toast.makeText(context, "Lỗi tải sản phẩm: ${error.message}", Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val products = snapshot.toObjects(Sneaker::class.java)
                    adapter.updateData(products)
                }
            }
    }

    private fun onEditProduct(sneaker: Sneaker) {
        val intent = Intent(requireContext(), AddEditProductActivity::class.java)
        intent.putExtra("EXTRA_SNEAKER", sneaker)
        startActivity(intent)
    }

    private fun onDeleteProduct(sneaker: Sneaker) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc chắn muốn xóa sản phẩm '${sneaker.name}' không?")
            .setPositiveButton("Xóa") { _, _ ->
                productsCollection.document(sneaker.id).delete()
                    .addOnSuccessListener {
                        Toast.makeText(context, "Đã xóa sản phẩm", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(context, "Lỗi xóa: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
