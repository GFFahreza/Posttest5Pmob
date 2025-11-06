package com.pmob.baseproj5

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide

class DetailActivity : AppCompatActivity() {

    private lateinit var ivSelectedImage: ImageView
    private lateinit var etUsername: EditText
    private lateinit var etCaption: EditText
    private lateinit var btnAddImage: Button
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageButton

    private var selectedImageUri: Uri? = null
    private val PICK_IMAGE_REQUEST = 1
    private val CAMERA_REQUEST = 2
    private val PERMISSION_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        // Initialize views
        ivSelectedImage = findViewById(R.id.ivSelectedImage)
        etUsername = findViewById(R.id.etUsername)
        etCaption = findViewById(R.id.etCaption)
        btnAddImage = findViewById(R.id.btnAddImage)
        btnSave = findViewById(R.id.btnSave)
        btnBack = findViewById(R.id.btnBack)

        // Setup click listeners
        btnBack.setOnClickListener {
            finish()
        }

        btnAddImage.setOnClickListener {
            checkPermissionsAndPickImage()
        }

        btnSave.setOnClickListener {
            savePost()
        }
    }

    private fun checkPermissionsAndPickImage() {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.READ_MEDIA_IMAGES
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    showImagePickerDialog()
                } else {
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.READ_MEDIA_IMAGES),
                        PERMISSION_REQUEST_CODE
                    )
                }
            }
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.M -> {
                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    ) == PackageManager.PERMISSION_GRANTED
                ) {
                    showImagePickerDialog()
                } else {
                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                        PERMISSION_REQUEST_CODE
                    )
                }
            }
            else -> {
                showImagePickerDialog()
            }
        }
    }

    private fun showImagePickerDialog() {
        val options = arrayOf("Choose from Gallery", "Take Photo", "Cancel")
        val builder = android.app.AlertDialog.Builder(this)
        builder.setTitle("Add Photo")
        builder.setItems(options) { dialog, which ->
            when (which) {
                0 -> openGallery()
                1 -> openCamera()
                2 -> dialog.dismiss()
            }
        }
        builder.show()
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        startActivityForResult(intent, PICK_IMAGE_REQUEST)
    }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            startActivityForResult(intent, CAMERA_REQUEST)
        } else {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                PERMISSION_REQUEST_CODE
            )
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK) {
            when (requestCode) {
                PICK_IMAGE_REQUEST -> {
                    selectedImageUri = data?.data
                    Log.d("DetailActivity", "Selected image URI: $selectedImageUri")

                    // Display image using Glide
                    Glide.with(this)
                        .load(selectedImageUri)
                        .centerCrop()
                        .into(ivSelectedImage)
                }
                CAMERA_REQUEST -> {
                    val photo = data?.extras?.get("data") as? Bitmap
                    ivSelectedImage.setImageBitmap(photo)
                    // Note: For camera, we're using bitmap directly
                    // If you want URI, need to save bitmap to file first
                }
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showImagePickerDialog()
            } else {
                Toast.makeText(
                    this,
                    "Permission denied. Please enable permission in Settings.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun savePost() {
        val username = etUsername.text.toString().trim()
        val caption = etCaption.text.toString().trim()

        // Validation
        if (username.isEmpty()) {
            etUsername.error = "Username is required"
            etUsername.requestFocus()
            return
        }

        if (caption.isEmpty()) {
            etCaption.error = "Caption is required"
            etCaption.requestFocus()
            return
        }

        if (selectedImageUri == null) {
            Toast.makeText(this, "Please select an image", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d("DetailActivity", "Saving post with URI: $selectedImageUri")

        // Create new post with real image URI
        val newPost = Post(
            id = MainActivity.postList.size + 1,
            username = username,
            userAvatar = R.drawable.ic_avatar_placeholder,
            postImage = 0, // Not using resource
            caption = caption,
            timestamp = "Baru saja",
            likeCount = 0,
            isLiked = false,
            imageUri = selectedImageUri // ⭐ Save real URI
        )

        // Add to the beginning of the list (newest first)
        MainActivity.postList.add(0, newPost)

        Log.d("DetailActivity", "Post added to list. Total posts: ${MainActivity.postList.size}")

        // Show success message
        Toast.makeText(this, "Post created successfully!", Toast.LENGTH_SHORT).show()

        // Close activity and return to MainActivity
        finish()
    }
}