package com.devpro.sneakerapp.feature.admin.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.home.data.model.Sneaker
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID

class AddEditProductActivity : AppCompatActivity() {

    private lateinit var tvTitle: TextView
    private lateinit var ivProductImage: ImageView
    private lateinit var btnSelectImage: Button
    private lateinit var etProductName: EditText
    private lateinit var etProductBrand: EditText
    private lateinit var etProductCategory: EditText
    private lateinit var etProductPrice: EditText
    private lateinit var etProductStock: EditText
    private lateinit var etProductDescription: EditText
    private lateinit var cbIsPopular: CheckBox
    private lateinit var btnSaveProduct: Button

    private var imageUri: Uri? = null
    private var currentImageUrl: String = ""
    private var productId: String? = null
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val imagePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            imageUri = result.data?.data
            if (imageUri != null) {
                Glide.with(this).load(imageUri).into(ivProductImage)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_product)

        tvTitle = findViewById(R.id.tvTitle)
        ivProductImage = findViewById(R.id.ivProductImage)
        btnSelectImage = findViewById(R.id.btnSelectImage)
        etProductName = findViewById(R.id.etProductName)
        etProductBrand = findViewById(R.id.etProductBrand)
        etProductCategory = findViewById(R.id.etProductCategory)
        etProductPrice = findViewById(R.id.etProductPrice)
        etProductStock = findViewById(R.id.etProductStock)
        etProductDescription = findViewById(R.id.etProductDescription)
        cbIsPopular = findViewById(R.id.cbIsPopular)
        btnSaveProduct = findViewById(R.id.btnSaveProduct)

        val sneaker = intent.getSerializableExtra("EXTRA_SNEAKER") as? Sneaker
        if (sneaker != null) {
            // Edit mode
            tvTitle.text = "Sửa Sản Phẩm"
            productId = sneaker.id
            currentImageUrl = sneaker.imageUrl
            etProductName.setText(sneaker.name)
            etProductBrand.setText(sneaker.brand)
            etProductCategory.setText(sneaker.category)
            etProductPrice.setText(sneaker.price.toString())
            etProductStock.setText(sneaker.stock.toString())
            etProductDescription.setText(sneaker.description)
            cbIsPopular.isChecked = sneaker.popular

            Glide.with(this).load(sneaker.imageUrl).placeholder(R.drawable.ic_launcher_background).into(ivProductImage)
        } else {
            // Add mode
            tvTitle.text = "Thêm Sản Phẩm Mới"
            productId = UUID.randomUUID().toString() // Generate new ID
        }

        btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            imagePickerLauncher.launch(intent)
        }

        btnSaveProduct.setOnClickListener {
            saveProduct()
        }
    }

    private fun saveProduct() {
        val name = etProductName.text.toString().trim()
        val brand = etProductBrand.text.toString().trim()
        val category = etProductCategory.text.toString().trim()
        val priceStr = etProductPrice.text.toString().trim()
        val stockStr = etProductStock.text.toString().trim()
        val description = etProductDescription.text.toString().trim()

        if (name.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên và giá sản phẩm!", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceStr.toDoubleOrNull() ?: 0.0
        val stock = stockStr.toIntOrNull() ?: 0

        btnSaveProduct.isEnabled = false
        btnSaveProduct.text = "Đang lưu..."

        if (imageUri != null) {
            // Cần upload ảnh trước
            val storageRef = storage.reference.child("products/${UUID.randomUUID()}.jpg")
            storageRef.putFile(imageUri!!)
                .addOnSuccessListener {
                    storageRef.downloadUrl.addOnSuccessListener { uri ->
                        saveToFirestore(name, brand, category, price, stock, description, cbIsPopular.isChecked, uri.toString())
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Lỗi tải ảnh: ${it.message}", Toast.LENGTH_SHORT).show()
                    btnSaveProduct.isEnabled = true
                    btnSaveProduct.text = "LƯU SẢN PHẨM"
                }
        } else {
            // Không có ảnh mới
            saveToFirestore(name, brand, category, price, stock, description, cbIsPopular.isChecked, currentImageUrl)
        }
    }

    private fun saveToFirestore(
        name: String, brand: String, category: String,
        price: Double, stock: Int, description: String,
        popular: Boolean, imageUrl: String
    ) {
        val sneaker = Sneaker(
            id = productId ?: UUID.randomUUID().toString(),
            name = name,
            brand = brand,
            category = category,
            price = price,
            stock = stock,
            description = description,
            popular = popular,
            imageUrl = imageUrl
        )

        firestore.collection("products").document(sneaker.id).set(sneaker)
            .addOnSuccessListener {
                Toast.makeText(this, "Lưu sản phẩm thành công!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Lỗi lưu sản phẩm: ${it.message}", Toast.LENGTH_SHORT).show()
                btnSaveProduct.isEnabled = true
                btnSaveProduct.text = "LƯU SẢN PHẨM"
            }
    }
}
