package com.simats.app_ai

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.simats.app_ai.models.LoginRequest
import com.simats.app_ai.remote.RetrofitClient
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private var selectedRole: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val emailEditText: EditText = findViewById(R.id.email_edit_text)
        val passwordEditText: EditText = findViewById(R.id.password_edit_text)
        val studentButton: Button = findViewById(R.id.student_button)
        val facultyButton: Button = findViewById(R.id.faculty_button)
        val signInButton: Button = findViewById(R.id.sign_in_button)
        val moreOptions: ImageButton = findViewById(R.id.more_options)

        val roleButtons = listOf(studentButton, facultyButton)

        moreOptions.setOnClickListener {
            val popup = PopupMenu(this, it)
            popup.menu.add("Admin Login")
            popup.setOnMenuItemClickListener { item ->
                if (item.title == "Admin Login") {
                    showAdminLoginDialog()
                }
                true
            }
            popup.show()
        }

        studentButton.setOnClickListener {
            selectedRole = "student"
            updateRoleButtons(studentButton, roleButtons)
            enableSignIn(signInButton)
        }

        facultyButton.setOnClickListener {
            selectedRole = "faculty"
            updateRoleButtons(facultyButton, roleButtons)
            enableSignIn(signInButton)
        }

        signInButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter credentials", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedRole == null) {
                Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginUser(email, password, selectedRole!!)
        }
    }

    private fun enableSignIn(signInButton: Button) {
        signInButton.isEnabled = true
        signInButton.setTextColor(resources.getColor(android.R.color.white, null))
    }

    private fun loginUser(email: String, password: String, role: String) {
        lifecycleScope.launch {
            try {
                val loginRequest = LoginRequest(email, password)
                Log.d("Login", "Attempting $role login for: $email")
                
                val response = when (role) {
                    "student" -> RetrofitClient.apiService.studentLogin(loginRequest)
                    "faculty" -> RetrofitClient.apiService.facultyLogin(loginRequest)
                    "admin" -> RetrofitClient.apiService.adminLogin(loginRequest)
                    "staff" -> RetrofitClient.apiService.facultyLogin(loginRequest) // Assuming staff uses faculty login for now
                    else -> null
                }
                
                if (response != null && response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()!!
                    Log.d("Login", "Login successful. Role returned: ${loginResponse.role}")
                    
                    val token = "Bearer ${loginResponse.token}"
                    UserRepository.authToken = token
                    
                    fetchProfileAndNavigate(token, loginResponse.role)
                } else {
                    val errorBody = response?.errorBody()?.string()
                    Log.e("Login", "Login failed ($role): $errorBody")
                    
                    val errorMsg = if (!errorBody.isNullOrEmpty()) {
                        if (errorBody.trim().startsWith("<!doctype html", ignoreCase = true)) {
                            "Server Error (500): Check backend logs"
                        } else {
                            try {
                                JSONObject(errorBody).optString("message", "Invalid credentials")
                            } catch (e: Exception) { "Invalid credentials" }
                        }
                    } else {
                        "Invalid credentials"
                    }
                    
                    Toast.makeText(this@MainActivity, errorMsg, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Log.e("Login", "Exception during login: ${e.message}", e)
                Toast.makeText(this@MainActivity, "Connection Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun fetchProfileAndNavigate(token: String, role: String) {
        lifecycleScope.launch {
            try {
                Log.d("Login", "Fetching profile for role: $role")
                val profileResponse = RetrofitClient.apiService.getProfile(token)
                
                if (profileResponse.isSuccessful && profileResponse.body() != null) {
                    val profile = profileResponse.body()!!
                    Log.d("Login", "Profile fetched: ${profile.fullName}")
                    
                    UserRepository.currentUser = User(
                        name = profile.fullName,
                        email = profile.email,
                        details = profile.department ?: role.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
                        type = when (role) {
                            "student" -> UserType.STUDENT
                            "faculty" -> UserType.FACULTY
                            "staff" -> UserType.FACULTY
                            else -> UserType.FACULTY // Default for admin
                        },
                        rollNumber = profile.rollNumber ?: ""
                    )

                    val intent = when (role) {
                        "student" -> Intent(this@MainActivity, DashboardActivity::class.java)
                        "faculty" -> Intent(this@MainActivity, FacultyDashboardActivity::class.java)
                        "admin" -> Intent(this@MainActivity, AdminDashboardActivity::class.java)
                        "staff" -> Intent(this@MainActivity, FacultyDashboardActivity::class.java)
                        else -> Intent(this@MainActivity, MainActivity::class.java)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    val errorBody = profileResponse.errorBody()?.string()
                    val code = profileResponse.code()
                    Log.e("Login", "Profile fetch failed. Code: $code")
                    
                    val message = if (!errorBody.isNullOrEmpty() && errorBody.trim().startsWith("<!doctype html", ignoreCase = true)) {
                        "Server Database Error: Column 'faculty_id' missing"
                    } else if (!errorBody.isNullOrEmpty()) {
                        try {
                            JSONObject(errorBody).optString("message", "Profile error")
                        } catch (e: Exception) { "Profile error" }
                    } else {
                        "Profile error"
                    }
                    
                    Toast.makeText(this@MainActivity, "$message (Code: $code)", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e("Login", "Profile fetch exception: ${e.message}", e)
                Toast.makeText(this@MainActivity, "Profile Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showAdminLoginDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_admin_login, null)
        val dialogBuilder = AlertDialog.Builder(this, R.style.CustomDialog)
            .setView(dialogView)
            .setCancelable(true)

        val alertDialog = dialogBuilder.create()
        alertDialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        val etEmail = dialogView.findViewById<EditText>(R.id.et_admin_email)
        val etPassword = dialogView.findViewById<EditText>(R.id.et_admin_password)
        val btnSignIn = dialogView.findViewById<Button>(R.id.btn_admin_sign_in)
        val btnClose = dialogView.findViewById<ImageButton>(R.id.btn_close)

        btnSignIn.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                loginUser(email, password, "admin")
                alertDialog.dismiss()
            } else {
                Toast.makeText(this, "Please enter Admin Email and Password", Toast.LENGTH_SHORT).show()
            }
        }

        btnClose.setOnClickListener { alertDialog.dismiss() }

        alertDialog.show()

        val layoutParams = WindowManager.LayoutParams()
        layoutParams.copyFrom(alertDialog.window?.attributes)
        val displayMetrics = resources.displayMetrics
        layoutParams.width = (displayMetrics.widthPixels * 0.9).toInt()
        layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT
        alertDialog.window?.attributes = layoutParams
    }

    private fun updateRoleButtons(selected: Button, allButtons: List<Button>) {
        allButtons.forEach { button ->
            if (button == selected) {
                button.setBackgroundResource(R.drawable.button_background)
                button.setTextColor(resources.getColor(android.R.color.white, null))
            } else {
                button.setBackgroundResource(R.drawable.role_button_background)
                button.setTextColor(resources.getColor(android.R.color.darker_gray, null))
            }
        }
    }
}
