package com.devpro.sneakerapp.feature.detail.ui

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.core.utils.Constants
import com.devpro.sneakerapp.databinding.ActivityProductDetailBinding
import com.devpro.sneakerapp.feature.home.data.model.Sneaker
import com.devpro.sneakerapp.feature.home.ui.SneakerAdapter
import com.devpro.sneakerapp.feature.home.ui.SneakerItemClickListener
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import androidx.core.graphics.toColorInt
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.devpro.sneakerapp.core.database.AppDatabase
import com.devpro.sneakerapp.core.network.NetworkResult
import com.devpro.sneakerapp.feature.cart.data.model.CartItem
import com.devpro.sneakerapp.feature.favourie.data.model.FavoriteItem
import com.devpro.sneakerapp.feature.favourie.viewmodel.FavoriteViewModel
import com.devpro.sneakerapp.feature.home.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

@Suppress("DEPRECATION")
class ProductDetailActivity : AppCompatActivity(), SneakerItemClickListener {
    private lateinit var binding: ActivityProductDetailBinding

    private var selectedSize: String = ""
    private var selectedColor: String = ""
    private var quantity: Int = 1

    private lateinit var favoriteViewModel: FavoriteViewModel
    private lateinit var homeViewModel: HomeViewModel
    private var isCurrentlyFavorite: Boolean = false
    private lateinit var relatedAdapter: SneakerAdapter

    @SuppressLint("DefaultLocale")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = DataBindingUtil.setContentView(this, R.layout.activity_product_detail)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val sneaker = intent.getSerializableExtra(Constants.SNEAKER_DATA) as? Sneaker

        if (sneaker != null) {

            binding.tvDetailBrand.text = sneaker.brand.uppercase()
            binding.tvDetailName.text = sneaker.name.uppercase()
            binding.tvDetailPrice.text = String.format("%,.0fđ", sneaker.price).replace(',', '.')
            binding.tvDetailDescription.text = sneaker.description

            Glide.with(this)
                .load(sneaker.imageUrl)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(binding.ivDetailImage)

            findViewById<MaterialCardView>(R.id.btnBack).setOnClickListener {
                finish()
            }
            favoriteViewModel = ViewModelProvider(this)[FavoriteViewModel::class.java]
            favoriteViewModel.allFavorites.observe(this) { favoriteItems ->
                val favoriteIDs = favoriteItems.map { it.favoriteId }.toSet()
                isCurrentlyFavorite = favoriteIDs.contains(sneaker.id)
                if (isCurrentlyFavorite) {
                    binding.ivHeartDetail.setImageResource(R.drawable.ic_fv)
                } else {
                    binding.ivHeartDetail.setImageResource(R.drawable.ic_heart)
                }
            }

            setListener(sneaker)
            setQuantityListener(sneaker)

            setSize(sneaker)
            setColor(sneaker)

            setupRelatedProducts(sneaker)
        }
    }

    private fun setupRelatedProducts(currentSneaker: Sneaker) {
        val rvRelated = findViewById<RecyclerView>(R.id.rvRelatedProducts)
        relatedAdapter = SneakerAdapter(emptyList(), this, isHorizontal = true)
        rvRelated.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        rvRelated.adapter = relatedAdapter

        homeViewModel = ViewModelProvider(this)[HomeViewModel::class.java]
        homeViewModel.response.observe(this) { response ->
            if (response is NetworkResult.Success) {
                response.data?.let { allSneakers ->
                    // Lọc sản phẩm cùng brand trước
                    var related = allSneakers.filter { 
                        it.brand.equals(currentSneaker.brand, ignoreCase = true) && it.id != currentSneaker.id 
                    }
                    // Nếu ít hơn 4 sản phẩm, lấy thêm các sản phẩm khác (nhiều sản phẩm như user yêu cầu)
                    if (related.size < 4) {
                        val more = allSneakers.filter { it.id != currentSneaker.id && !related.contains(it) }.shuffled()
                        related = related + more.take(10 - related.size)
                    } else {
                        related = related.take(10) // Tối đa 10 sản phẩm
                    }
                    relatedAdapter.updateData(related)
                }
            }
        }
        
        favoriteViewModel.allFavorites.observe(this) { favoriteItems ->
            val favoriteIDs = favoriteItems.map { it.favoriteId }.toSet()
            relatedAdapter.updateFavorite(favoriteIDs)
        }
    }

    override fun onClickItem(sneaker: Sneaker) {
        val intent = android.content.Intent(this, ProductDetailActivity::class.java)
        intent.putExtra(Constants.SNEAKER_DATA, sneaker)
        startActivity(intent)
        finish()
    }

    override fun onClickFavorite(sneaker: Sneaker, isCurrentlyFavorite: Boolean) {
        if (isCurrentlyFavorite) {
            favoriteViewModel.removeFavorite(sneaker.id)
        } else {
            val fv = FavoriteItem(favoriteId = sneaker.id, sneaker = sneaker)
            favoriteViewModel.addFavorite(fv)
        }
    }

    override fun onClickAddCart(sneaker: Sneaker) {
        Toast.makeText(this, "Đã thêm ${sneaker.name} vào giỏ hàng", Toast.LENGTH_SHORT).show()
    }

    private fun setListener(sneaker: Sneaker) {
        binding.btnFavoriteDetail.setOnClickListener {
            if (isCurrentlyFavorite) {
                favoriteViewModel.removeFavorite(sneaker.id)
            } else {
                val fv = FavoriteItem(
                    favoriteId = sneaker.id,
                    sneaker = sneaker
                )
                favoriteViewModel.addFavorite(fv)
            }
        }
        binding.btnAddCartDetail.setOnClickListener {

            if (selectedSize.isEmpty() || selectedColor.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn Size và Màu sắc!", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                val database = AppDatabase.getDatabase(this@ProductDetailActivity)
                val itemIDCart = "${sneaker.id}_${selectedSize}_${selectedColor}"
                val item = CartItem(
                    id = itemIDCart,
                    name = sneaker.name,
                    brand = sneaker.brand,
                    imageUrl = sneaker.imageUrl,
                    size = selectedSize,
                    price = sneaker.price,
                    quantity = quantity
                )
                
                val existingItem = database.cartDao().getCartItemById(itemIDCart)
                if (existingItem != null) {
                    item.quantity = existingItem.quantity + quantity
                }
                
                database.cartDao().insertOrUpdate(item)
                Toast.makeText(
                    this@ProductDetailActivity,
                    "Đã thêm $quantity ${sneaker.name} vào giỏ hàng!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun setQuantityListener(sneaker: Sneaker) {
        val tvQuantity = findViewById<TextView>(R.id.tvQuantity)
        findViewById<View>(R.id.btnMinus).setOnClickListener {
            if (quantity > 1) {
                quantity--
                tvQuantity.text = quantity.toString()
            }
        }
        findViewById<View>(R.id.btnPlus).setOnClickListener {
            if (quantity < sneaker.stock) {
                quantity++
                tvQuantity.text = quantity.toString()
            } else {
                Toast.makeText(this, "Số lượng trong kho không đủ!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setSize(sneaker: Sneaker) {
        val listSize = sneaker.sizes.split(",").filter { it.isNotBlank() }
        val sizeViews = mutableListOf<TextView>()


        listSize.forEach { its ->
            val textSize = TextView(this).apply {
                text = its.trim()
                gravity = Gravity.CENTER
                setTextColor(resources.getColor(R.color.white))
                setBackgroundResource(R.drawable.bg_circle_outline)
                textSize = 14f

                val params = LinearLayout.LayoutParams(
                    (resources.displayMetrics.density * 45).toInt(),
                    (resources.displayMetrics.density * 45).toInt()
                ).apply {
                    marginEnd = (resources.displayMetrics.density * 10).toInt()
                }
                layoutParams = params
                setOnClickListener {
                    selectedSize = its.trim()
                    sizeViews.forEach { sv ->
                        sv.setBackgroundResource(R.drawable.bg_circle_outline)
                        sv.setTextColor(resources.getColor(R.color.white))
                        sv.setTypeface(null, Typeface.NORMAL)
                    }
                    setBackgroundResource(R.drawable.bg_circle_solid)
                    setTextColor("#161211".toColorInt())
                    setTypeface(null, Typeface.BOLD)
                }
            }
            sizeViews.add(textSize)
            binding.llSizes.addView(textSize)

        }
    }

    private fun setColor(sneaker: Sneaker) {
        val listColor = sneaker.colors.split(",").filter { it.isNotBlank() }
        val colorViews = mutableListOf<ImageView>()

        listColor.forEach { color ->
            val imageView = ImageView(this).apply {
                val getNameColor = when (color.trim().lowercase()) {
                    "black" -> "#222222"
                    "white" -> "#FFFFFF"
                    "orange" -> "#FF5E3A"
                    "red" -> "#FF0000"
                    "blue" -> "#0000FF"
                    "green" -> "#00FF00"
                    else -> "#888888"
                }
                val shape = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(getNameColor.toColorInt())
                    setStroke(1, Color.LTGRAY)
                }
                background = shape
                val params = LinearLayout.LayoutParams(
                    (resources.displayMetrics.density * 35).toInt(),
                    (resources.displayMetrics.density * 35).toInt()
                ).apply {
                    marginEnd = (resources.displayMetrics.density * 15).toInt()
                }
                layoutParams = params

                setOnClickListener {
                    selectedColor = color.trim()
                    colorViews.forEach { cv ->
                        val boGoc = cv.background as GradientDrawable
                        boGoc.setStroke(1, Color.LTGRAY)
                    }
                    val strokeColor = if (getNameColor == "#FF5E3A") Color.BLACK else "#FF5E3A".toColorInt()
                    shape.setStroke(
                        (resources.displayMetrics.density * 3).toInt(),
                        strokeColor
                    )
                }
            }
            colorViews.add(imageView)
            binding.llColors.addView(imageView)
        }
    }

}
