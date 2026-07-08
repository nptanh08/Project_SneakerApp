package com.devpro.sneakerapp.feature.detail.ui

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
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
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import androidx.core.graphics.toColorInt
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.devpro.sneakerapp.core.database.AppDatabase
import com.devpro.sneakerapp.feature.cart.data.model.CartItem
import com.devpro.sneakerapp.feature.favourie.data.model.FavoriteItem
import com.devpro.sneakerapp.feature.favourie.viewmodel.FavoriteViewModel
import kotlinx.coroutines.launch

@Suppress("DEPRECATION")
class ProductDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProductDetailBinding

    private var selectedSize: String = ""
    private var selectedColor: String = ""

    private lateinit var favoriteViewModel: FavoriteViewModel
    private var isCurrentlyFavorite: Boolean = false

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

            setSize(sneaker)
            setColor(sneaker)


        }

    }

    private fun setListener(sneaker: Sneaker) {
        binding.btnFavoriteDetail.setOnClickListener {
            if (isCurrentlyFavorite) {
                favoriteViewModel.removeFavorite(sneaker.id)
                Toast.makeText(this, "Đã bỏ Yêu thích", Toast.LENGTH_SHORT).show()
            } else {
                val fv = FavoriteItem(
                    favoriteId = sneaker.id,
                    sneaker = sneaker
                )
                favoriteViewModel.addFavorite(fv)
            }
            Toast.makeText(this, "Đã thêm vào danh sách yêu thích!", Toast.LENGTH_SHORT).show()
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
                    quantity = 1
                )
                database.cartDao().insertOrUpdate(item)
                Toast.makeText(
                    this@ProductDetailActivity,
                    "Đã thêm vào giỏ hàng!",
                    Toast.LENGTH_SHORT
                ).show()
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
                        boGoc.setStroke(0, Color.TRANSPARENT)
                    }
                    shape.setStroke(
                        (resources.displayMetrics.density * 2).toInt(),
                        "#FF5E3A".toColorInt()
                    )
                }
            }
            colorViews.add(imageView)
            binding.llColors.addView(imageView)
        }
    }

}
