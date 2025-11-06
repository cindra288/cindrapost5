package com.example.cindrapost5

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.cindrapost5.databinding.ActivityEditPostBinding

class EditPostActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditPostBinding
    private var selectedImageUri: Uri? = null
    private var position: Int = -1

    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedImageUri = uri
                Glide.with(this).load(uri).into(binding.imgEditPreview)
            } else {
                Toast.makeText(this, "Gagal memilih gambar", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditPostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        position = intent.getIntExtra("position", -1)
        val caption = intent.getStringExtra("caption") ?: ""
        val imageUri = intent.getStringExtra("imageUri") ?: ""

        if (imageUri.isNotEmpty()) {
            selectedImageUri = Uri.parse(imageUri)
            Glide.with(this).load(selectedImageUri).into(binding.imgEditPreview)
        } else {
            selectedImageUri = null
        }

        binding.editCaption.setText(caption)

        binding.btnChangeImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.btnSaveEdit.setOnClickListener {
            val resultIntent = intent
            resultIntent.putExtra("newCaption", binding.editCaption.text.toString())
            resultIntent.putExtra("newImageUri", selectedImageUri.toString())
            resultIntent.putExtra("position", position)

            setResult(Activity.RESULT_OK, resultIntent)
            finish()
        }
    }
}
