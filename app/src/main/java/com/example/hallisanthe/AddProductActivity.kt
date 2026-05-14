package com.example.hallisanthe

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import com.example.hallisanthe.databinding.ActivityAddProductBinding
import com.example.hallisanthe.model.Product
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.*

class AddProductActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddProductBinding
    private val db = FirebaseFirestore.getInstance()
    private var base64Image: String? = null

    // Register image picker (Screen 2)
    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            // Using Glide fixes the "nothing is there" preview issue
            Glide.with(this).load(it).into(binding.imgPreview)
            processImageInBackground(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "Add Product"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.btnUploadPhoto.setOnClickListener {
            pickImage.launch("image/*")
        }

        binding.btnSubmit.setOnClickListener {
            submitProduct()
        }
    }

    private fun processImageInBackground(uri: Uri) {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnSubmit.isEnabled = false
        binding.btnUploadPhoto.isEnabled = false

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val inputStream = contentResolver.openInputStream(uri)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                if (bitmap != null) {
                    // Resize to keep Firestore document size small and performance high
                    val maxWidth = 500
                    val ratio = maxWidth.toFloat() / bitmap.width
                    val resized = Bitmap.createScaledBitmap(bitmap, maxWidth, (bitmap.height * ratio).toInt(), true)

                    val baos = ByteArrayOutputStream()
                    resized.compress(Bitmap.CompressFormat.JPEG, 70, baos)
                    val imageBytes = baos.toByteArray()
                    
                    // Use NO_WRAP for cleaner database storage
                    base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)

                    withContext(Dispatchers.Main) {
                        binding.progressBar.visibility = View.GONE
                        binding.btnSubmit.isEnabled = true
                        binding.btnUploadPhoto.isEnabled = true
                        Toast.makeText(this@AddProductActivity, "Photo ready! ✅", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSubmit.isEnabled = true
                    binding.btnUploadPhoto.isEnabled = true
                    Toast.makeText(this@AddProductActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun submitProduct() {
        val name = binding.etProductName.text.toString().trim()
        val priceStr = binding.etPrice.text.toString().trim()
        val category = binding.etCategory.text.toString().trim()
        val sellerName = binding.etSellerName.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()

        if (name.isEmpty() || priceStr.isEmpty() || category.isEmpty() || sellerName.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show()
            return
        }

        if (base64Image == null) {
            Toast.makeText(this, "Please select and wait for photo to process", Toast.LENGTH_SHORT).show()
            return
        }

        binding.progressBar.visibility = View.VISIBLE
        binding.btnSubmit.isEnabled = false

        val product = Product(
            name = name,
            price = priceStr.toDoubleOrNull() ?: 0.0,
            category = category,
            sellerName = sellerName,
            sellerPhone = phone,
            imageUrl = base64Image!!,
            timestamp = System.currentTimeMillis()
        )

        db.collection("products")
            .add(product)
            .addOnSuccessListener {
                // Screen 3: "Product added! 🎉" toast and return
                Toast.makeText(this, "Product added! 🎉", Toast.LENGTH_LONG).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_LONG).show()
                binding.progressBar.visibility = View.GONE
                binding.btnSubmit.isEnabled = true
            }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
