package com.example.hallisanthe

import android.os.Bundle
import android.util.Base64
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.hallisanthe.databinding.ActivityProductDetailBinding

class ProductDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProductDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProductDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Enable back button in toolbar
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val name = intent.getStringExtra("name") ?: ""
        val price = intent.getDoubleExtra("price", 0.0)
        val category = intent.getStringExtra("category") ?: ""
        val sellerName = intent.getStringExtra("sellerName") ?: ""
        val imageUrl = intent.getStringExtra("imageUrl") ?: ""

        supportActionBar?.title = name

        // Setting text with emojis as per your Screen 5
        binding.tvDetailName.text = name
        binding.tvDetailCategory.text = "🏷️ $category"
        binding.tvDetailPrice.text = "₹${price.toInt()}"
        binding.tvDetailSeller.text = "👤 $sellerName"

        // Handle Base64 Image
        if (imageUrl.isNotEmpty()) {
            try {
                val imageBytes = Base64.decode(imageUrl, Base64.DEFAULT)
                val bitmap = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                binding.imgProductDetail.setImageBitmap(bitmap)
            } catch (e: Exception) {
                binding.imgProductDetail.setImageResource(R.drawable.ic_launcher_background)
            }
        }

        // Screen 6: Contact Seller Popup
        binding.btnContact.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Message Sent! 🎉")
                .setMessage("Your inquiry has been sent to $sellerName!\nThey will contact you at the market. 🙏")
                .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
                .show()
        }

        // Screen 7: Check Availability Toast
        binding.btnCheckStock.setOnClickListener {
            Toast.makeText(
                this, "✅ Item available at next market!", Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
