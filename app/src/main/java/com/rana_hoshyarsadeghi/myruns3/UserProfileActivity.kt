package com.rana_hoshyarsadeghi.myruns3

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

class UserProfileActivity : AppCompatActivity() {

    private lateinit var imageView: ImageView
    private lateinit var nameField: EditText
    private lateinit var emailField: EditText
    private lateinit var phoneField: EditText
    private lateinit var classField: EditText
    private lateinit var majorField: EditText
    private lateinit var radioGender: RadioGroup

    private var photoUri: Uri? = null

    private val cameraPermission = Manifest.permission.CAMERA

    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success && photoUri != null) {
                imageView.setImageURI(photoUri)
                saveProfileImage(photoUri!!)
            }
        }
    private val pickImageLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                imageView.setImageURI(uri)
                saveProfileImage(uri)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user_profile)
        supportActionBar?.title = "User Profile"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        imageView = findViewById(R.id.profile_image)
        nameField = findViewById(R.id.edit_name)
        emailField = findViewById(R.id.edit_email)
        phoneField = findViewById(R.id.edit_phone)
        classField = findViewById(R.id.edit_class)
        majorField = findViewById(R.id.edit_major)
        radioGender = findViewById(R.id.radio_gender)

        val buttonChange = findViewById<Button>(R.id.button_change)
        val buttonSave = findViewById<Button>(R.id.button_save)
        val buttonCancel = findViewById<Button>(R.id.button_cancel)

        loadProfileData()

        buttonChange.setOnClickListener {
            showImagePickerDialog()
        }

        buttonSave.setOnClickListener {
            saveProfileData()
            Toast.makeText(this, "Profile saved", Toast.LENGTH_SHORT).show()
            finish() // go back
        }

        buttonCancel.setOnClickListener {
            finish()
        }
    }

    private fun saveProfileData() {
        val sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString("name", nameField.text.toString())
            putString("email", emailField.text.toString())
            putString("phone", phoneField.text.toString())
            putString("class", classField.text.toString())
            putString("major", majorField.text.toString())

            val genderId = radioGender.checkedRadioButtonId
            if (genderId != -1) {
                val genderText = findViewById<RadioButton>(genderId).text.toString()
                putString("gender", genderText)
            }

            if (photoUri != null) putString("photoUri", photoUri.toString())
            apply()
        }
    }

    private fun loadProfileData() {
        val sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
        nameField.setText(sharedPref.getString("name", ""))
        emailField.setText(sharedPref.getString("email", ""))
        phoneField.setText(sharedPref.getString("phone", ""))
        classField.setText(sharedPref.getString("class", ""))
        majorField.setText(sharedPref.getString("major", ""))

        val gender = sharedPref.getString("gender", "")
        if (gender == "Male") findViewById<RadioButton>(R.id.radio_male).isChecked = true
        if (gender == "Female") findViewById<RadioButton>(R.id.radio_female).isChecked = true

        val uriString = sharedPref.getString("photoUri", null)
        if (!uriString.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(uriString)
                imageView.setImageURI(uri)
                photoUri = uri
            } catch (_: Exception) {
            }
        }
    }

    private fun showImagePickerDialog() {
        val options = arrayOf("Open Camera", "Select From Gallery")

        AlertDialog.Builder(this)
            .setTitle("Pick Profile Picture")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openCamera()
                    1 -> pickImageLauncher.launch("image/*")
                }
            }.show()
    }

    private fun openCamera() {
        if (ContextCompat.checkSelfPermission(this, cameraPermission)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(cameraPermission), 1001)
        } else {
            try {
                val imageFile = createImageFile()
                photoUri = FileProvider.getUriForFile(
                    this,
                    "${applicationContext.packageName}.fileprovider",
                    imageFile
                )
                photoUri?.let { safeUri ->
                    takePictureLauncher.launch(safeUri)
                } ?: run {
                    Toast.makeText(this, "Could not create image file", Toast.LENGTH_SHORT).show()
                }

            } catch (e: IOException) {
                Toast.makeText(this, "Failed to open camera", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1001 && grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            openCamera()
        } else {
            Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }
    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val storageDir = getExternalFilesDir(null)
        return File.createTempFile("JPEG_${timeStamp}_", ".jpg", storageDir)
    }

    private fun saveProfileImage(uri: Uri) {
        val sharedPref = getSharedPreferences("UserProfile", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString("photoUri", uri.toString())
            apply()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

}








