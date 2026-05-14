package com.example.hallisanthe.adapter

import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.hallisanthe.R
import com.example.hallisanthe.databinding.ItemProductBinding
import com.example.hallisanthe.model.Product

class ProductAdapter(
    private var products: List<Product>,
    private val onClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    inner class ProductViewHolder(val binding: ItemProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val binding = ItemProductBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ProductViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = products[position]
        with(holder.binding) {
            tvProductName.text = product.name
            tvPrice.text = "₹${product.price.toInt()}"
            tvCategory.text = "🏷️ ${product.category}"

            // Efficiently load Base64 image using Glide
            if (product.imageUrl.isNotEmpty()) {
                try {
                    val imageBytes = Base64.decode(product.imageUrl, Base64.DEFAULT)
                    Glide.with(imgProduct.context)
                        .asBitmap()
                        .load(imageBytes)
                        .placeholder(R.drawable.ic_launcher_background)
                        .into(imgProduct)
                } catch (e: Exception) {
                    imgProduct.setImageResource(R.drawable.ic_launcher_background)
                }
            } else {
                imgProduct.setImageResource(R.drawable.ic_launcher_background)
            }

            root.setOnClickListener { onClick(product) }
        }
    }

    override fun getItemCount() = products.size

    fun updateList(newList: List<Product>) {
        products = newList
        notifyDataSetChanged()
    }
}
