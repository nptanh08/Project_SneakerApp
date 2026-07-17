package com.devpro.sneakerapp.feature.admin.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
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
    private lateinit var etProductSizes: EditText
    private lateinit var etProductColors: EditText
    private lateinit var etProductDescription: EditText
    private lateinit var cbIsPopular: CheckBox
    private lateinit var btnSaveProduct: Button
    private lateinit var llUploadPlaceholder: View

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
                llUploadPlaceholder.visibility = View.GONE
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_product)

        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowTitleEnabled(false)
        toolbar.setNavigationOnClickListener { finish() }

        tvTitle = findViewById(R.id.tvTitle)
        ivProductImage = findViewById(R.id.ivProductImage)
        btnSelectImage = findViewById(R.id.btnSelectImage)
        etProductName = findViewById(R.id.etProductName)
        etProductBrand = findViewById(R.id.etProductBrand)
        etProductCategory = findViewById(R.id.etProductCategory)
        etProductPrice = findViewById(R.id.etProductPrice)
        etProductStock = findViewById(R.id.etProductStock)
        etProductSizes = findViewById(R.id.etProductSizes)
        etProductColors = findViewById(R.id.etProductColors)
        etProductDescription = findViewById(R.id.etProductDescription)
        cbIsPopular = findViewById(R.id.cbIsPopular)
        btnSaveProduct = findViewById(R.id.btnSaveProduct)
        llUploadPlaceholder = findViewById(R.id.llUploadPlaceholder)

        val sneaker = intent.getSerializableExtra("EXTRA_SNEAKER") as? Sneaker
        if (sneaker != null) {
            tvTitle.text = "Sửa Sản Phẩm"
            productId = sneaker.id
            currentImageUrl = sneaker.imageUrl
            etProductName.setText(sneaker.name)
            etProductBrand.setText(sneaker.brand)
            etProductCategory.setText(sneaker.category)
            etProductPrice.setText(sneaker.price.toString())
            etProductStock.setText(sneaker.stock.toString())
            etProductSizes.setText(sneaker.sizes)
            etProductColors.setText(sneaker.colors)
            etProductDescription.setText(sneaker.description)
            cbIsPopular.isChecked = sneaker.popular

            Glide.with(this).load(sneaker.imageUrl).placeholder(R.drawable.ic_launcher_background).into(ivProductImage)
            if (sneaker.imageUrl.isNotEmpty()) {
                llUploadPlaceholder.visibility = View.GONE
            }
        } else {
            tvTitle.text = "Thêm Sản Phẩm Mới"
            productId = UUID.randomUUID().toString()
        }

        btnSelectImage.setOnClickListener {
            val options = arrayOf("Chọn ảnh từ Thư viện", "Nhập Link Ảnh / Tên File (Drawable)")
            android.app.AlertDialog.Builder(this)
                .setTitle("Chọn ảnh sản phẩm")
                .setItems(options) { _, which ->
                    if (which == 0) {
                        val intent = Intent(Intent.ACTION_GET_CONTENT)
                        intent.type = "image/*"
                        imagePickerLauncher.launch(intent)
                    } else {
                        val input = EditText(this)
                        input.hint = "Ví dụ: https://... hoặc tên drawable"
                        android.app.AlertDialog.Builder(this)
                            .setTitle("Nhập Link / Tên File")
                            .setView(input)
                            .setPositiveButton("OK") { _, _ ->
                                val url = input.text.toString().trim()
                                if (url.isNotEmpty()) {
                                    imageUri = null
                                    val resourceId = resources.getIdentifier(url, "drawable", packageName)
                                    if (resourceId != 0) {
                                        currentImageUrl = "android.resource://${packageName}/drawable/$url"
                                        Glide.with(this).load(resourceId).into(ivProductImage)
                                    } else {
                                        currentImageUrl = url
                                        Glide.with(this).load(url).into(ivProductImage)
                                    }
                                    llUploadPlaceholder.visibility = View.GONE
                                }
                            }
                            .setNegativeButton("Hủy", null)
                            .show()
                    }
                }
                .show()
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
        val sizesStr = etProductSizes.text.toString().trim()
        val colorsStr = etProductColors.text.toString().trim()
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
            val stream = contentResolver.openInputStream(imageUri!!)
            if (stream == null) {
                Toast.makeText(this, "Không thể đọc được ảnh từ điện thoại!", Toast.LENGTH_SHORT).show()
                btnSaveProduct.isEnabled = true
                btnSaveProduct.text = "LƯU SẢN PHẨM"
                return
            }

            //  upload ảnh
            val storageRef = storage.reference.child("products/${UUID.randomUUID()}.jpg")
            storageRef.putStream(stream)
                .addOnSuccessListener {
                    storageRef.downloadUrl.addOnSuccessListener { uri ->
                        saveToFirestore(name, brand, category, price, stock, sizesStr, colorsStr, description, cbIsPopular.isChecked, uri.toString())
                    }.addOnFailureListener {
                        Toast.makeText(this, "Lỗi lấy link ảnh: ${it.message}", Toast.LENGTH_SHORT).show()
                        btnSaveProduct.isEnabled = true
                        btnSaveProduct.text = "LƯU SẢN PHẨM"
                    }
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Lỗi tải ảnh: ${it.message}", Toast.LENGTH_SHORT).show()
                    btnSaveProduct.isEnabled = true
                    btnSaveProduct.text = "LƯU SẢN PHẨM"
                }
        } else {
            // Không có ảnh mới
            saveToFirestore(name, brand, category, price, stock, sizesStr, colorsStr, description, cbIsPopular.isChecked, currentImageUrl)
        }
    }

    private fun saveToFirestore(
        name: String, brand: String, category: String,
        price: Double, stock: Int, sizes: String, colors: String, description: String,
        popular: Boolean, imageUrl: String
    ) {
        val sneaker = Sneaker(
            id = productId ?: UUID.randomUUID().toString(),
            name = name,
            brand = brand,
            category = category,
            price = price,
            stock = stock,
            sizes = sizes,
            colors = colors,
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
