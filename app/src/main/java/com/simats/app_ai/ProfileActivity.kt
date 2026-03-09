package com.simats.app_ai

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch

class ProfileActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var etEmail: EditText
    private lateinit var etDepartment: EditText
    private lateinit var etId: EditText
    private lateinit var etDesignation: EditText
    private lateinit var etQualification: EditText
    private lateinit var etExperience: EditText
    
    private lateinit var tvIdLabel: TextView
    private lateinit var layoutFacultyFields: LinearLayout
    
    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileType: TextView
    private lateinit var ivProfileImage: ImageView

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            ivProfileImage.setImageURI(it)
            Toast.makeText(this, "Profile photo updated locally", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Views
        etName = findViewById(R.id.et_profile_name)
        etEmail = findViewById(R.id.et_profile_email)
        etDepartment = findViewById(R.id.et_profile_department)
        etId = findViewById(R.id.et_profile_id)
        tvIdLabel = findViewById(R.id.tv_id_label)
        etDesignation = findViewById(R.id.et_profile_designation)
        etQualification = findViewById(R.id.et_profile_qualification)
        etExperience = findViewById(R.id.et_profile_experience)
        
        layoutFacultyFields = findViewById(R.id.layout_faculty_fields)
        
        tvProfileName = findViewById(R.id.tv_profile_name)
        tvProfileType = findViewById(R.id.tv_profile_type)
        ivProfileImage = findViewById(R.id.profile_image)

        fetchAndLoadProfile()

        findViewById<ImageView>(R.id.back_button).setOnClickListener {
            finish()
        }

        findViewById<View>(R.id.profile_image_container).setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        findViewById<TextView>(R.id.change_password_view).setOnClickListener {
            showChangePasswordDialog()
        }

        findViewById<Button>(R.id.save_changes_button).setOnClickListener {
            Toast.makeText(this, "Profile changes saved locally. Server update pending API implementation.", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.logout_button).setOnClickListener {
            UserRepository.clearData()
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun fetchAndLoadProfile() {
        val token = UserRepository.authToken ?: return
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getProfile(token)
                if (response.isSuccessful && response.body() != null) {
                    val profile = response.body()!!
                    
                    etName.setText(profile.fullName)
                    etEmail.setText(profile.email)
                    etDepartment.setText(profile.department ?: profile.role)
                    tvProfileName.text = profile.fullName
                    
                    if (profile.role == "student") {
                        tvProfileType.text = "Student"
                        tvIdLabel.text = "Roll Number"
                        etId.hint = "Enter Roll Number"
                        etId.setText(profile.rollNumber)
                        layoutFacultyFields.visibility = View.GONE
                    } else if (profile.role == "faculty") {
                        tvProfileType.text = "Faculty Member"
                        tvIdLabel.text = "Faculty ID"
                        etId.hint = "Enter Faculty ID"
                        // Using the new facultyId field from backend
                        etId.setText(profile.facultyId ?: "")
                        
                        layoutFacultyFields.visibility = View.VISIBLE
                        etDesignation.setText(profile.designation)
                        etQualification.setText(profile.qualification)
                        etExperience.setText(profile.experienceYears?.toString() ?: "")
                    } else {
                        tvProfileType.text = "Administrator"
                        findViewById<View>(R.id.layout_id_field).visibility = View.GONE
                        layoutFacultyFields.visibility = View.GONE
                    }
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProfileActivity, "Error loading profile", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showChangePasswordDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_change_password, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val etCurrentPassword = dialogView.findViewById<EditText>(R.id.current_password)
        val etNewPassword = dialogView.findViewById<EditText>(R.id.new_password)
        val etConfirmPassword = dialogView.findViewById<EditText>(R.id.confirm_password)
        val btnChange = dialogView.findViewById<Button>(R.id.change_password_button)
        val ivClose = dialogView.findViewById<ImageView>(R.id.close_dialog)

        ivClose.setOnClickListener { dialog.dismiss() }

        btnChange.setOnClickListener {
            val current = etCurrentPassword.text.toString()
            val new = etNewPassword.text.toString()
            val confirm = etConfirmPassword.text.toString()
            
            if (current.isEmpty() || new.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            
            if (new != confirm) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            changePasswordOnBackend(current, new, dialog)
        }

        dialog.show()
    }

    private fun changePasswordOnBackend(current: String, new: String, dialog: AlertDialog) {
        val token = UserRepository.authToken ?: return
        val passwordData = mapOf(
            "current_password" to current,
            "new_password" to new
        )
        
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.changePassword(token, passwordData)
                if (response.isSuccessful) {
                    Toast.makeText(this@ProfileActivity, "Password updated successfully", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                } else {
                    val error = response.errorBody()?.string() ?: "Error updating password"
                    Toast.makeText(this@ProfileActivity, error, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ProfileActivity, "Connection Error", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
