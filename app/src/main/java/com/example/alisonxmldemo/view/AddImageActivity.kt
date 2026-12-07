package com.example.alisonxmldemo.view

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.alisonxmldemo.databinding.ActivityAddImageBinding
import com.example.alisonxmldemo.util.ConvertImage

class AddImageActivity : AppCompatActivity() {

    private val binding by lazy { ActivityAddImageBinding.inflate(layoutInflater) }
    private var imageId = -1
    private var selectedImageString = ""

    companion object {
        const val EXTRA_IMAGE_ID = "EXTRA_IMAGE_ID"
        const val EXTRA_IMAGE_TITLE = "EXTRA_IMAGE_TITLE"
        const val EXTRA_IMAGE_DESCRIPTION = "EXTRA_IMAGE_DESCRIPTION"
        const val EXTRA_IMAGE_STRING = "EXTRA_IMAGE_STRING"
    }

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            try {
                val bitmap: Bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(contentResolver, it)
                    ImageDecoder.decodeBitmap(source)
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(contentResolver, it)
                }
                binding.imageViewAddImage.setImageBitmap(bitmap)
                selectedImageString = ConvertImage.convertToString(bitmap)
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        if (intent.hasExtra(EXTRA_IMAGE_ID)) {
            title = "Edit Image"
            imageId = intent.getIntExtra(EXTRA_IMAGE_ID, -1)
            binding.editTextTitle.setText(intent.getStringExtra(EXTRA_IMAGE_TITLE))
            binding.editTextDescription.setText(intent.getStringExtra(EXTRA_IMAGE_DESCRIPTION))
            selectedImageString = intent.getStringExtra(EXTRA_IMAGE_STRING) ?: ""
            val bitmap = ConvertImage.convertToBitmap(selectedImageString)
            if (bitmap != null) {
                binding.imageViewAddImage.setImageBitmap(bitmap)
            }
            binding.buttonSave.text = "Update"
        } else {
            title = "Add Image"
        }

        binding.imageViewAddImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        binding.buttonCancel.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        binding.buttonSave.setOnClickListener {
            saveImage()
        }
    }

    private fun saveImage() {
        val titleText = binding.editTextTitle.text.toString().trim()
        val descriptionText = binding.editTextDescription.text.toString().trim()

        if (selectedImageString.isEmpty()) {
            Toast.makeText(this, "Please select an image first", Toast.LENGTH_SHORT).show()
            return
        }

        if (titleText.isEmpty() || descriptionText.isEmpty()) {
            Toast.makeText(this, "Please enter title and description", Toast.LENGTH_SHORT).show()
            return
        }

        val data = Intent().apply {
            putExtra(EXTRA_IMAGE_TITLE, titleText)
            putExtra(EXTRA_IMAGE_DESCRIPTION, descriptionText)
            putExtra(EXTRA_IMAGE_STRING, selectedImageString)
            if (imageId != -1) {
                putExtra(EXTRA_IMAGE_ID, imageId)
            }
        }

        setResult(RESULT_OK, data)
        finish()
    }
}
