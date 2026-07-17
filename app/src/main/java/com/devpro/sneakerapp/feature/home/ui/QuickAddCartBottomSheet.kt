package com.devpro.sneakerapp.feature.home.ui

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.graphics.toColorInt
import com.bumptech.glide.Glide
import com.devpro.sneakerapp.R
import com.devpro.sneakerapp.feature.home.data.model.Sneaker
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton

class QuickAddCartBottomSheet(
    private val sneaker: Sneaker,
    private val onAddToCart: (Sneaker, String, String, Int) -> Unit
) : BottomSheetDialogFragment() {

    private var selectedSize: String = ""
    private var selectedColor: String = ""
    private var quantity: Int = 1

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_quick_add, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val ivProductImage = view.findViewById<ImageView>(R.id.ivProductImage)
        val tvProductName = view.findViewById<TextView>(R.id.tvProductName)
        val tvProductPrice = view.findViewById<TextView>(R.id.tvProductPrice)
        val llSizes = view.findViewById<LinearLayout>(R.id.llSizes)
        val llColors = view.findViewById<LinearLayout>(R.id.llColors)
        val btnAddToCart = view.findViewById<MaterialButton>(R.id.btnAddToCart)

        tvProductName.text = sneaker.name
        tvProductPrice.text = String.format("%,.0fđ", sneaker.price).replace(',', '.')
        Glide.with(this).load(sneaker.imageUrl).into(ivProductImage)

        // Setup Sizes
        val listSize = sneaker.sizes.split(",").filter { it.isNotBlank() }
        val sizeViews = mutableListOf<TextView>()
        listSize.forEach { its ->
            val textSize = TextView(requireContext()).apply {
                text = its.trim()
                gravity = Gravity.CENTER
                setTextColor(resources.getColor(R.color.white, null))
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
                        sv.setTextColor(resources.getColor(R.color.white, null))
                        sv.setTypeface(null, Typeface.NORMAL)
                    }
                    setBackgroundResource(R.drawable.bg_circle_solid)
                    setTextColor(Color.BLACK)
                    setTypeface(null, Typeface.BOLD)
                }
            }
            sizeViews.add(textSize)
            llSizes.addView(textSize)
        }

        // Setup Colors
        val listColor = sneaker.colors.split(",").filter { it.isNotBlank() }
        val colorViews = mutableListOf<ImageView>()
        listColor.forEach { color ->
            val imageView = ImageView(requireContext()).apply {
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
                        boGoc.setStroke(1, Color.LTGRAY) // Default viền nhẹ
                    }
                    val strokeColor = if (getNameColor == "#FF5E3A") Color.BLACK else "#FF5E3A".toColorInt()
                    shape.setStroke(
                        (resources.displayMetrics.density * 3).toInt(),
                        strokeColor
                    )
                }
            }
            colorViews.add(imageView)
            llColors.addView(imageView)
        }

        // Setup Quantity
        val tvQuantity = view.findViewById<TextView>(R.id.tvQuantity)
        view.findViewById<View>(R.id.btnMinus).setOnClickListener {
            if (quantity > 1) {
                quantity--
                tvQuantity.text = quantity.toString()
            }
        }
        view.findViewById<View>(R.id.btnPlus).setOnClickListener {
            if (quantity < sneaker.stock) {
                quantity++
                tvQuantity.text = quantity.toString()
            } else {
                Toast.makeText(requireContext(), "Số lượng trong kho không đủ!", Toast.LENGTH_SHORT).show()
            }
        }

        btnAddToCart.setOnClickListener {
            if (selectedSize.isEmpty() || selectedColor.isEmpty()) {
                Toast.makeText(requireContext(), "Vui lòng chọn Size và Màu sắc!", Toast.LENGTH_SHORT).show()
            } else {
                onAddToCart(sneaker, selectedSize, selectedColor, quantity)
                dismiss()
            }
        }
    }
}
